package jp.studyreward.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import jp.studyreward.app.data.AppDatabase
import jp.studyreward.app.data.Grade
import jp.studyreward.app.data.QuestionEntity
import jp.studyreward.app.data.QuizPresets
import jp.studyreward.app.data.QuizRepository
import jp.studyreward.app.data.SettingsRepository
import jp.studyreward.app.data.Subject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class QuizUiState(
    val loading: Boolean = true,
    val questions: List<QuestionEntity> = emptyList(),
    val index: Int = 0,
    val selected: Int? = null,
    val revealed: Boolean = false,
    val correctCount: Int = 0,
    val finished: Boolean = false,
    val earnedSeconds: Int = 0,
    val grade: Grade? = null,
    val subject: Subject? = null,
    val unitName: String = "",
    val error: String? = null
) {
    val current: QuestionEntity? get() = questions.getOrNull(index)
    val isLast: Boolean get() = index >= questions.size - 1
    val total: Int get() = questions.size
}

class QuizViewModel(
    app: Application,
    private val grade: Grade,
    private val subject: Subject,
    private val unitIndex: Int = -1 // -1=全単元からランダム
) : AndroidViewModel(app) {

    private val settings = SettingsRepository(app)
    private val repo = QuizRepository(app, AppDatabase.get(app), settings)

    private val _state = MutableStateFlow(QuizUiState())
    val state: StateFlow<QuizUiState> = _state

    private var rewardSeconds = SettingsRepository.DEFAULT_REWARD_SECONDS
    private var perfectBonus = SettingsRepository.DEFAULT_PERFECT_BONUS

    private val ai = (app as? jp.studyreward.app.StudyRewardApp)?.aiManager

    private val _hint = MutableStateFlow<String?>(null)
    val hint: StateFlow<String?> = _hint

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
            rewardSeconds = settings.rewardSecondsFlow.first()
            perfectBonus = settings.perfectBonusFlow.first()

            if (unitIndex == QuizPresets.AI_QUIZ_UNIT_INDEX) {
                loadAiQuestions()
                return@launch
            }

            val units = repo.unitsFor(grade, subject)
            val unit = if (unitIndex in units.indices) units[unitIndex] else ""
            val questions = repo.questionsFor(grade, subject, unit)
            _state.value = QuizUiState(
                loading = false, questions = questions,
                grade = grade, subject = subject, unitName = unit
            )
        }
    }

    /** AI生成モード: 直近の正答率で難易度を自動調整 */
    private suspend fun loadAiQuestions() {
        val manager = ai
        if (manager == null || !manager.isConfigured) {
            _state.value = QuizUiState(
                loading = false, grade = grade, subject = subject,
                error = "AI機能が使えません。Firebase AI Logicの設定を確認してください"
            )
            return
        }
        val difficulty = run {
            val attempts = repo.allAttempts().first()
            val c = attempts.sumOf { it.correct }
            val t = attempts.sumOf { it.total }
            if (t > 0 && c.toFloat() / t < 0.6f) "やさしめ" else "ふつう"
        }
        manager.generateQuestions(grade, subject, QuizPresets.QUESTIONS_PER_QUIZ, difficulty)
            .onSuccess { questions ->
                _state.value = QuizUiState(
                    loading = false, questions = questions,
                    grade = grade, subject = subject, unitName = "AI生成"
                )
            }
            .onFailure { e ->
                _state.value = QuizUiState(
                    loading = false, grade = grade, subject = subject,
                    error = "AI問題の生成に失敗しました: ${e.message ?: "不明なエラー"}"
                )
            }
    }

    /** AIヒント（答えは教えない設計。解答前のみ呼ぶ） */
    fun requestHint() {
        val q = _state.value.current ?: return
        if (_hint.value == "考え中…") return
        viewModelScope.launch {
            _hint.value = "考え中…"
            _hint.value = ai?.generateHint(q.question, grade, subject)
                ?.getOrNull() ?: "ヒントを取得できませんでした"
        }
    }

    fun dismissHint() { _hint.value = null }

    fun select(choice: Int) {
        val s = _state.value
        if (s.revealed || s.finished || s.current == null) return
        val correct = choice == s.current!!.answerIndex
        _state.value = s.copy(
            selected = choice, revealed = true,
            correctCount = s.correctCount + if (correct) 1 else 0
        )
    }

    fun next() {
        val s = _state.value
        if (!s.revealed || s.finished) return
        if (s.isLast) {
            val allCorrect = s.correctCount == s.total && s.total > 0
            val earned = s.correctCount * rewardSeconds +
                if (allCorrect) perfectBonus else 0
            _state.value = s.copy(finished = true, earnedSeconds = earned)
            val g = s.grade ?: return
            val sub = s.subject ?: return
            viewModelScope.launch {
                repo.recordAttempt(g, sub, s.total, s.correctCount, earned)
                (getApplication<Application>() as? jp.studyreward.app.StudyRewardApp)?.firebaseManager?.logAttempt(
                    gradeLabel = g.label, subjectLabel = sub.label,
                    total = s.total, correct = s.correctCount, earnedSeconds = earned
                )
            }
        } else {
            _state.value = s.copy(index = s.index + 1, selected = null, revealed = false)
        }
    }

    companion object {
        fun factory(
            app: Application, grade: Grade, subject: Subject, unitIndex: Int = -1
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    QuizViewModel(app, grade, subject, unitIndex) as T
            }
    }
}
