package jp.studyreward.app.data

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import jp.studyreward.app.BuildConfig
import java.util.UUID

data class RemoteAnnouncement(
    val id: String,
    val title: String,
    val body: String,
    val createdAt: Long
)

data class PairingInfo(
    val id: String,
    val secret: String,
    val linked: Boolean
) {
    /** QRコードに埋め込むURL */
    val qrPayload: String
        get() = "https://studyrewardmenu.github.io/StudyReward/?pair=$id:$secret"
}

/**
 * Firebase連携。
 * - 子機: 匿名認証 + QRペアリング（保護者がWebサイトでGoogleログインして連携）
 * - 学習データは users/{匿名uid}/ に保存され、連携後は保護者がWebから閲覧・設定変更可能
 * - Web管理サイトからの設定・お知らせをFirestoreリスナーで受信
 */
class FirebaseManager(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val auth: FirebaseAuth? =
        if (isFirebaseReady) FirebaseAuth.getInstance() else null
    private val db: FirebaseFirestore? =
        if (isFirebaseReady) FirebaseFirestore.getInstance() else null

    private val _userEmail = MutableStateFlow<String?>(null)
    val userEmail: StateFlow<String?> = _userEmail

    private val _announcement = MutableStateFlow<RemoteAnnouncement?>(null)
    val announcement: StateFlow<RemoteAnnouncement?> = _announcement

    private val _pairing = MutableStateFlow<PairingInfo?>(null)
    val pairing: StateFlow<PairingInfo?> = _pairing

    private var settingsListener: ListenerRegistration? = null
    private var announcementListener: ListenerRegistration? = null
    private var pairingListener: ListenerRegistration? = null
    private var settingsRepo: SettingsRepository? = null

    /** google-services.json があればFirebase機能が有効 */
    val isConfigured: Boolean get() = isFirebaseReady

    private val webClientId: String get() = BuildConfig.FIREBASE_WEB_CLIENT_ID

    private val isFirebaseReady: Boolean
        get() = FirebaseApp.getApps(context).isNotEmpty()

    val currentUser: FirebaseUser? get() = auth?.currentUser

    fun restoreSession() {
        scope.launch {
            ensureSignedIn()
            auth?.currentUser?.let { user ->
                _userEmail.value = user.email // 匿名ならnull
                startObservers(user.uid)
                setupPairing(user.uid)
            }
        }
    }

    /** 匿名認証でサインイン（QR連携用。Googleログインは不要） */
    private suspend fun ensureSignedIn() {
        val a = auth ?: return
        if (a.currentUser == null) {
            try { a.signInAnonymously().await() } catch (_: Exception) {}
        }
    }

    // ---------- QRペアリング ----------

    private suspend fun setupPairing(childUid: String) {
        val repo = settingsRepo ?: return
        val firestore = db ?: return
        val (pairId, secret) = repo.getOrCreatePairing()
        val alreadyLinked = repo.linkedParentUid() != null

        // ペアリングドキュメントを作成/更新（pendingでなければlinked維持）
        firestore.collection("pairings").document(pairId).set(
            hashMapOf(
                "childUid" to childUid,
                "secret" to secret,
                "status" to if (alreadyLinked) "linked" else "pending",
                "updatedAt" to FieldValue.serverTimestamp()
            ), com.google.firebase.firestore.SetOptions.merge()
        ).await()

        _pairing.value = PairingInfo(pairId, secret, alreadyLinked)

        pairingListener?.remove()
        pairingListener = firestore.collection("pairings").document(pairId)
            .addSnapshotListener { snap, _ ->
                val parentUid = snap?.getString("parentUid")
                val status = snap?.getString("status")
                if (!parentUid.isNullOrEmpty() && status == "linked") {
                    scope.launch {
                        // 子機側で親UIDを記録（親が子データを読めるようにするリンク）
                        firestore.collection("users").document(childUid)
                            .collection("meta").document("link")
                            .set(hashMapOf("parentUid" to parentUid)).await()
                        repo.setLinkedParentUid(parentUid)
                        _pairing.value = PairingInfo(pairId, secret, true)
                    }
                }
            }
    }

    // ---------- Googleログイン（端末上での任意連携） ----------

    suspend fun signInWithGoogle(activity: Activity): Result<String> {
        if (!isConfigured || webClientId.isBlank()) {
            return Result.failure(IllegalStateException("Firebase未設定"))
        }
        return try {
            val credentialManager = CredentialManager.create(activity)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(false)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val result = credentialManager.getCredential(activity, request)
            val googleCred = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val authResult = auth!!.signInWithCredential(firebaseCred).await()
            val user = authResult.user ?: return Result.failure(Exception("ログイン失敗"))
            _userEmail.value = user.email
            startObservers(user.uid)
            Result.success(user.email ?: "ログインしました")
        } catch (e: NoCredentialException) {
            Result.failure(Exception("Googleアカウントが見つかりません"))
        } catch (e: GetCredentialException) {
            Result.failure(Exception("ログインに失敗しました: ${e.message}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun signOut() {
        settingsListener?.remove()
        announcementListener?.remove()
        settingsListener = null
        announcementListener = null
        _announcement.value = null
        auth?.signOut()
        _userEmail.value = null
    }

    fun attachSettingsRepository(repo: SettingsRepository) {
        settingsRepo = repo
    }

    private fun startObservers(uid: String) {
        val firestore = db ?: return
        val repo = settingsRepo ?: return

        settingsListener?.remove()
        settingsListener = firestore.collection("users").document(uid)
            .collection("settings").document("main")
            .addSnapshotListener { snap, _ ->
                val data = snap?.data ?: return@addSnapshotListener
                scope.launch {
                    repo.applyRemoteSettings(
                        rewardSeconds = (data["rewardSeconds"] as? Number)?.toInt(),
                        perfectBonusSeconds = (data["perfectBonusSeconds"] as? Number)?.toInt(),
                        initialSeconds = (data["initialSeconds"] as? Number)?.toInt(),
                        dailyLimitSeconds = (data["dailyLimitSeconds"] as? Number)?.toInt(),
                        monitorEnabled = data["monitorEnabled"] as? Boolean
                    )
                }
            }

        announcementListener?.remove()
        announcementListener = firestore.collection("users").document(uid)
            .collection("announcements")
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(1)
            .addSnapshotListener { snap, _ ->
                val doc = snap?.documents?.firstOrNull() ?: return@addSnapshotListener
                val createdAt = (doc.get("createdAt") as? Number)?.toLong()
                    ?: (doc.getTimestamp("createdAt")?.toDate()?.time ?: 0L)
                val remote = RemoteAnnouncement(
                    id = doc.id,
                    title = doc.getString("title") ?: "",
                    body = doc.getString("body") ?: "",
                    createdAt = createdAt
                )
                scope.launch {
                    if (repo.isNewAnnouncement(remote.id)) {
                        _announcement.value = remote
                    }
                }
            }
    }

    /** クイズ結果をFirestoreに送信（オフライン時はキューイングされる） */
    suspend fun logAttempt(
        gradeLabel: String, subjectLabel: String,
        total: Int, correct: Int, earnedSeconds: Int
    ) {
        val uid = auth?.currentUser?.uid ?: return
        val firestore = db ?: return
        val data = hashMapOf(
            "grade" to gradeLabel,
            "subject" to subjectLabel,
            "total" to total,
            "correct" to correct,
            "earnedSeconds" to earnedSeconds,
            "timestamp" to FieldValue.serverTimestamp()
        )
        firestore.collection("users").document(uid)
            .collection("attempts").document(UUID.randomUUID().toString())
            .set(data).await()
    }

    /** お知らせを既読にする */
    suspend fun markAnnouncementRead(id: String) {
        settingsRepo?.markAnnouncementRead(id)
        _announcement.value = null
    }
}
