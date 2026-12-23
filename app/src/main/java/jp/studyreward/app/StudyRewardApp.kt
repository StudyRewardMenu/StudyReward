package jp.studyreward.app

import android.app.Application
import jp.studyreward.app.data.AiManager
import jp.studyreward.app.data.AppDatabase
import jp.studyreward.app.data.FirebaseManager
import jp.studyreward.app.data.QuizRepository
import jp.studyreward.app.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class StudyRewardApp : Application() {

    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    lateinit var firebaseManager: FirebaseManager
        private set
    lateinit var aiManager: AiManager
        private set

    override fun onCreate() {
        super.onCreate()
        val settings = SettingsRepository(this)
        val repo = QuizRepository(this, AppDatabase.get(this), settings)
        firebaseManager = FirebaseManager(this).also {
            it.attachSettingsRepository(settings)
            it.restoreSession()
        }
        aiManager = AiManager(this)
        appScope.launch { repo.ensureSeeded() }
    }
}
