package jp.studyreward.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class Grade(val index: Int, val label: String) {
    G1(0, "小学1年"), G2(1, "小学2年"), G3(2, "小学3年"),
    G4(3, "小学4年"), G5(4, "小学5年"), G6(5, "小学6年"),
    J1(6, "中学1年"), J2(7, "中学2年"), J3(8, "中学3年");

    companion object {
        fun of(index: Int) = entries[index]
    }
}

enum class Subject(val index: Int, val label: String) {
    JAPANESE(0, "国語"), MATH(1, "算数・数学"), SCIENCE(2, "理科"),
    SOCIAL(3, "社会"), ENGLISH(4, "英語");

    companion object {
        fun of(index: Int) = entries[index]
    }
}

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gradeIndex: Int,
    val subjectIndex: Int,
    val unit: String = "",
    val question: String,
    val choice1: String,
    val choice2: String,
    val choice3: String,
    val choice4: String,
    val answerIndex: Int, // 0..3
    val explanation: String
)

@Entity(tableName = "attempts")
data class AttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gradeIndex: Int,
    val subjectIndex: Int,
    val total: Int,
    val correct: Int,
    val earnedSeconds: Int,
    val timestamp: Long = System.currentTimeMillis()
)

data class SubjectStat(
    val subjectIndex: Int,
    val attempts: Int,
    val correct: Int,
    val total: Int
) {
    val accuracy: Float get() = if (total == 0) 0f else correct.toFloat() / total
}
