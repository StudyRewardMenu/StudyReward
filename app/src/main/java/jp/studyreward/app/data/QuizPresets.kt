package jp.studyreward.app.data

object QuizPresets {
    val ALL: List<QuestionEntity> =
        japanesePresets() + mathPresets() + sciencePresets() + socialPresets() + englishPresets()

    const val QUESTIONS_PER_QUIZ = 5
    const val SECONDS_PER_CORRECT = 60
    const val PERFECT_BONUS_SECONDS = 180

    /** LearnScreenの単元選択で「AI生成」を表すセンチネル値（-1=全単元と区別） */
    const val AI_QUIZ_UNIT_INDEX = -2
}
