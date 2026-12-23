package jp.studyreward.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import jp.studyreward.app.data.AppDatabase
import jp.studyreward.app.data.Grade
import jp.studyreward.app.data.QuizRepository
import jp.studyreward.app.data.SettingsRepository
import jp.studyreward.app.data.Subject
import jp.studyreward.app.data.SubjectStat
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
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

    /**
     * 苦手克服モード: 正答率が最も低い教科と、その教科での最新学年を返す。
     * 記録が無ければ null。
     */
    suspend fun weakestCategory(): Pair<Grade, Subject>? {
        val attempts = repo.allAttempts().first()
        if (attempts.isEmpty()) return null
        val bySubject = attempts.groupBy { it.subjectIndex }
        val worst = bySubject.mapValues { (_, list) ->
            val c = list.sumOf { it.correct }
            val t = list.sumOf { it.total }
            if (t == 0) 1f else c.toFloat() / t
        }.minByOrNull { it.value } ?: return null
        val latest = bySubject.getValue(worst.key).maxByOrNull { it.timestamp } ?: return null
        return Grade.of(latest.gradeIndex) to Subject.of(worst.key)
    }
}
