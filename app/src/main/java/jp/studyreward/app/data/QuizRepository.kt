package jp.studyreward.app.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class QuizRepository(
    private val context: Context,
    private val db: AppDatabase,
    private val settings: SettingsRepository
) {
    val grades = Grade.entries
    val subjects = Subject.entries

    suspend fun ensureSeeded() {
        if (db.questionDao().count() == 0) {
            db.questionDao().insertAll(QuizPresets.ALL)
        }
    }

    suspend fun unitsFor(grade: Grade, subject: Subject): List<String> =
        db.questionDao().unitsFor(grade.index, subject.index)

    suspend fun questionsFor(grade: Grade, subject: Subject, unit: String = ""): List<QuestionEntity> =
        db.questionDao().forCategory(grade.index, subject.index, unit).shuffled()
            .take(QuizPresets.QUESTIONS_PER_QUIZ)

    suspend fun recordAttempt(grade: Grade, subject: Subject, total: Int, correct: Int, earnedSeconds: Int) {
        db.attemptDao().insert(
            AttemptEntity(
                gradeIndex = grade.index, subjectIndex = subject.index,
                total = total, correct = correct, earnedSeconds = earnedSeconds
            )
        )
        settings.addRemainingSeconds(earnedSeconds)
        settings.recordStudyDay()
    }

    fun allAttempts(): Flow<List<AttemptEntity>> = db.attemptDao().all()

    fun subjectStats(): Flow<List<SubjectStat>> =
        db.attemptDao().subjectStats().map { rows ->
            rows.map { SubjectStat(it.subjectIndex, it.attempts, it.correct, it.total) }
        }

    fun earnedTotalSeconds(): Flow<Int> =
        db.attemptDao().all().map { list -> list.sumOf { it.earnedSeconds } }
}
