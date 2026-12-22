package jp.studyreward.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import jp.studyreward.app.data.AppDatabase
import jp.studyreward.app.data.QuizRepository
import jp.studyreward.app.data.SettingsRepository
import jp.studyreward.app.data.SubjectStat
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class StatsViewModel(app: Application) : AndroidViewModel(app) {

    private val settings = SettingsRepository(app)
    private val repo = QuizRepository(app, AppDatabase.get(app), settings)

    val streak: StateFlow<Int> = settings.streak
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val subjectStats: StateFlow<List<SubjectStat>> = repo.subjectStats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val earnedTotalSeconds: StateFlow<Int> = repo.earnedTotalSeconds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
}
