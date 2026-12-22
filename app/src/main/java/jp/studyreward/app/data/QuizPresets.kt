package jp.studyreward.app.data

object QuizPresets {
    val ALL: List<QuestionEntity> =
        japanesePresets() + mathPresets() + sciencePresets() + socialPresets() + englishPresets()

    const val QUESTIONS_PER_QUIZ = 5
    const val SECONDS_PER_CORRECT = 60
    const val PERFECT_BONUS_SECONDS = 180
}
