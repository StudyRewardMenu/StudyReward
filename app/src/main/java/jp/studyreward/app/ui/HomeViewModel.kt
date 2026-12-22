package jp.studyreward.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import jp.studyreward.app.data.QuizRepository
import jp.studyreward.app.data.SettingsRepository
import jp.studyreward.app.monitor.MonitorService
import jp.studyreward.app.monitor.Permissions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PermissionStatus(
    val usageStats: Boolean = false,
    val overlay: Boolean = false,
    val notification: Boolean = false
) {
    val allGranted: Boolean get() = usageStats && overlay && notification
}

class HomeViewModel(app: Application) : AndroidViewModel(app) {

    private val settings = SettingsRepository(app)
    private val repo = QuizRepository(app, jp.studyreward.app.data.AppDatabase.get(app), settings)
    private val firebase = (app as jp.studyreward.app.StudyRewardApp).firebaseManager

    val userEmail: StateFlow<String?> = firebase.userEmail
    val announcement: StateFlow<jp.studyreward.app.data.RemoteAnnouncement?> = firebase.announcement
    val pairing: StateFlow<jp.studyreward.app.data.PairingInfo?> = firebase.pairing
    val firebaseConfigured: Boolean get() = firebase.isConfigured

    fun signInWithGoogle(activity: android.app.Activity, onResult: (Result<String>) -> Unit) {
        viewModelScope.launch {
            onResult(firebase.signInWithGoogle(activity))
        }
    }

    fun signOut() = firebase.signOut()

    fun markAnnouncementRead(id: String) {
        viewModelScope.launch { firebase.markAnnouncementRead(id) }
    }

    val remainingSeconds: StateFlow<Int> = settings.remainingSeconds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsRepository.DEFAULT_SECONDS)

    val streak: StateFlow<Int> = settings.streak
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val blockedCount: StateFlow<Int> = settings.blockedApps
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _permissions = MutableStateFlow(PermissionStatus())
    val permissions: StateFlow<PermissionStatus> = _permissions

    init {
        refreshPermissions()
        viewModelScope.launch { repo.ensureSeeded() }
    }

    fun refreshPermissions() {
        val ctx = getApplication<Application>()
        _permissions.value = PermissionStatus(
            usageStats = Permissions.hasUsageStats(ctx),
            overlay = Permissions.hasOverlay(ctx),
            notification = Permissions.hasNotificationPermission(ctx)
        )
    }

    fun startMonitor() = MonitorService.start(getApplication())
    fun stopMonitor() = MonitorService.stop(getApplication())
}
