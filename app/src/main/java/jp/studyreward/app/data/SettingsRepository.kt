package jp.studyreward.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.time.LocalDate

private val Context.dataStore by preferencesDataStore(name = "study_reward_prefs")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val REMAINING = intPreferencesKey("remaining_seconds")
        val STREAK = intPreferencesKey("streak")
        val LAST_STUDY_DATE = longPreferencesKey("last_study_date")
        val BLOCKED_APPS = stringSetPreferencesKey("blocked_apps")
        val MONITOR_ENABLED = booleanPreferencesKey("monitor_enabled")

        // 使用時間設定
        val REWARD_SECONDS = intPreferencesKey("reward_seconds")
        val PERFECT_BONUS = intPreferencesKey("perfect_bonus_seconds")
        val INITIAL_SECONDS = intPreferencesKey("initial_seconds")
        val DAILY_LIMIT = intPreferencesKey("daily_limit_seconds") // 0 = 無制限

        // 日次消費量（制限アプリに使った時間）
        val CONSUMED_TODAY = intPreferencesKey("consumed_today_seconds")
        val CONSUMED_DATE = longPreferencesKey("consumed_date")

        // 保護者PIN
        val PIN_HASH = stringPreferencesKey("parent_pin_hash")

        // Firebase連携
        val LAST_ANNOUNCEMENT_ID = stringPreferencesKey("last_announcement_id")

        // QRペアリング
        val PAIR_ID = stringPreferencesKey("pair_id")
        val PAIR_SECRET = stringPreferencesKey("pair_secret")
        val LINKED_PARENT_UID = stringPreferencesKey("linked_parent_uid")
    }

    val remainingSeconds: Flow<Int> = context.dataStore.data.map {
        it[Keys.REMAINING] ?: (it[Keys.INITIAL_SECONDS] ?: DEFAULT_SECONDS)
    }
    val streak: Flow<Int> = context.dataStore.data.map { it[Keys.STREAK] ?: 0 }
    val blockedApps: Flow<Set<String>> = context.dataStore.data.map { it[Keys.BLOCKED_APPS] ?: emptySet() }
    val monitorEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.MONITOR_ENABLED] ?: true }

    val rewardSecondsFlow: Flow<Int> = context.dataStore.data.map { it[Keys.REWARD_SECONDS] ?: DEFAULT_REWARD_SECONDS }
    val perfectBonusFlow: Flow<Int> = context.dataStore.data.map { it[Keys.PERFECT_BONUS] ?: DEFAULT_PERFECT_BONUS }
    val initialSecondsFlow: Flow<Int> = context.dataStore.data.map { it[Keys.INITIAL_SECONDS] ?: DEFAULT_SECONDS }
    val dailyLimitFlow: Flow<Int> = context.dataStore.data.map { it[Keys.DAILY_LIMIT] ?: 0 }

    suspend fun addRemainingSeconds(delta: Int) {
        context.dataStore.edit { prefs ->
            val base = prefs[Keys.REMAINING] ?: (prefs[Keys.INITIAL_SECONDS] ?: DEFAULT_SECONDS)
            prefs[Keys.REMAINING] = base + delta
        }
    }

    suspend fun setRemainingSeconds(seconds: Int) {
        context.dataStore.edit { it[Keys.REMAINING] = seconds.coerceAtLeast(0) }
    }

    suspend fun currentRemainingSeconds(): Int = remainingSeconds.first()

    /** 制限アプリ使用の1秒消費。日次上限に達した場合は capped=true を返す。 */
    suspend fun consumeBlockedAppSecond(): Pair<Int, Boolean> {
        var result = 0 to false
        context.dataStore.edit { prefs ->
            val today = LocalDate.now().toEpochDay()
            val limit = prefs[Keys.DAILY_LIMIT] ?: 0
            var consumed = if ((prefs[Keys.CONSUMED_DATE] ?: 0L) == today) {
                prefs[Keys.CONSUMED_TODAY] ?: 0
            } else 0

            if (limit > 0 && consumed >= limit) {
                result = (prefs[Keys.REMAINING] ?: (prefs[Keys.INITIAL_SECONDS] ?: DEFAULT_SECONDS)) to true
            } else {
                consumed++
                prefs[Keys.CONSUMED_TODAY] = consumed
                prefs[Keys.CONSUMED_DATE] = today
                val rem = (prefs[Keys.REMAINING] ?: (prefs[Keys.INITIAL_SECONDS] ?: DEFAULT_SECONDS)) - 1
                prefs[Keys.REMAINING] = rem.coerceAtLeast(0)
                result = rem.coerceAtLeast(0) to false
            }
        }
        return result
    }

    suspend fun consumedTodaySeconds(): Int {
        val today = LocalDate.now().toEpochDay()
        return context.dataStore.data.map {
            if ((it[Keys.CONSUMED_DATE] ?: 0L) == today) it[Keys.CONSUMED_TODAY] ?: 0 else 0
        }.first()
    }

    /** クイズ完了時に呼ぶ。連続日数を更新する。 */
    suspend fun recordStudyDay() {
        val today = LocalDate.now().toEpochDay()
        context.dataStore.edit { prefs ->
            val last = prefs[Keys.LAST_STUDY_DATE] ?: 0L
            val streak = prefs[Keys.STREAK] ?: 0
            prefs[Keys.STREAK] = when {
                last == today -> streak
                last == today - 1 -> streak + 1
                else -> 1
            }
            prefs[Keys.LAST_STUDY_DATE] = today
        }
    }

    suspend fun setBlockedApps(packages: Set<String>) {
        context.dataStore.edit { it[Keys.BLOCKED_APPS] = packages }
    }

    suspend fun setMonitorEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MONITOR_ENABLED] = enabled }
    }

    // ---- 使用時間設定 ----

    suspend fun setRewardConfig(rewardSeconds: Int, perfectBonusSeconds: Int) {
        context.dataStore.edit {
            it[Keys.REWARD_SECONDS] = rewardSeconds.coerceIn(0, 3600)
            it[Keys.PERFECT_BONUS] = perfectBonusSeconds.coerceIn(0, 3600)
        }
    }

    suspend fun setInitialSeconds(seconds: Int) {
        context.dataStore.edit { it[Keys.INITIAL_SECONDS] = seconds.coerceIn(0, 86400) }
    }

    suspend fun setDailyLimitSeconds(seconds: Int) {
        context.dataStore.edit { it[Keys.DAILY_LIMIT] = seconds.coerceIn(0, 86400) }
    }

    /** 残り時間を初期値にリセットする */
    suspend fun resetRemainingToInitial() {
        val initial = context.dataStore.data.map {
            it[Keys.INITIAL_SECONDS] ?: DEFAULT_SECONDS
        }.first()
        context.dataStore.edit { it[Keys.REMAINING] = initial }
    }

    // ---- 保護者PIN ----

    suspend fun hasPin(): Boolean =
        context.dataStore.data.map { it[Keys.PIN_HASH] != null }.first()

    suspend fun setPin(pin: String) {
        context.dataStore.edit { it[Keys.PIN_HASH] = hashPin(pin) }
    }

    suspend fun verifyPin(pin: String): Boolean {
        val stored = context.dataStore.data.map { it[Keys.PIN_HASH] }.first()
        return stored != null && stored == hashPin(pin)
    }

    suspend fun clearPin() {
        context.dataStore.edit { it.remove(Keys.PIN_HASH) }
    }

    // ---- Firebase連携 ----

    /** Web管理サイトからの設定をDataStoreに反映（nullの項目は変更しない） */
    suspend fun applyRemoteSettings(
        rewardSeconds: Int?, perfectBonusSeconds: Int?,
        initialSeconds: Int?, dailyLimitSeconds: Int?,
        monitorEnabled: Boolean?
    ) {
        context.dataStore.edit { prefs ->
            rewardSeconds?.let { prefs[Keys.REWARD_SECONDS] = it.coerceIn(0, 3600) }
            perfectBonusSeconds?.let { prefs[Keys.PERFECT_BONUS] = it.coerceIn(0, 3600) }
            initialSeconds?.let { prefs[Keys.INITIAL_SECONDS] = it.coerceIn(0, 86400) }
            dailyLimitSeconds?.let { prefs[Keys.DAILY_LIMIT] = it.coerceIn(0, 86400) }
            monitorEnabled?.let { prefs[Keys.MONITOR_ENABLED] = it }
        }
    }

    suspend fun isNewAnnouncement(id: String): Boolean {
        val last = context.dataStore.data.map { it[Keys.LAST_ANNOUNCEMENT_ID] }.first()
        return last != id
    }

    suspend fun markAnnouncementRead(id: String) {
        context.dataStore.edit { it[Keys.LAST_ANNOUNCEMENT_ID] = id }
    }

    // ---- QRペアリング ----

    /** ペアリングIDとシークレットを取得（無ければ生成して保存） */
    suspend fun getOrCreatePairing(): Pair<String, String> {
        val existing = context.dataStore.data.map {
            it[Keys.PAIR_ID] to it[Keys.PAIR_SECRET]
        }.first()
        if (existing.first != null && existing.second != null) {
            return existing.first!! to existing.second!!
        }
        val id = java.util.UUID.randomUUID().toString()
        val secret = (1..8).map { "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".random() }.joinToString("")
        context.dataStore.edit {
            it[Keys.PAIR_ID] = id
            it[Keys.PAIR_SECRET] = secret
        }
        return id to secret
    }

    suspend fun linkedParentUid(): String? =
        context.dataStore.data.map { it[Keys.LINKED_PARENT_UID] }.first()

    suspend fun setLinkedParentUid(uid: String) {
        context.dataStore.edit { it[Keys.LINKED_PARENT_UID] = uid }
    }

    private fun hashPin(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest("studyreward-parent:$pin".toByteArray())
        return hash.joinToString("") { "%02x".format(it) }
    }

    companion object {
        const val DEFAULT_SECONDS = 600 // 初期残り時間 10分
        const val DEFAULT_REWARD_SECONDS = 60 // 1問正解 +1分
        const val DEFAULT_PERFECT_BONUS = 180 // 全問正解 +3分
    }
}
