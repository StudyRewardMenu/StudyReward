package jp.studyreward.app.data

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import org.json.JSONArray

/**
 * Firebase AI Logic (Gemini) によるAI機能。
 * - AI問題生成（JSON形式で出題→そのままクイズに使用）
 * - ヒント生成（答えは教えないシステム指示で制御）
 * 「答えを教えない」制御は2段構え:
 *  1. システム指示でモデルに拒否を命令
 *  2. ヒントは解答前にのみ表示し、解説は解答後にのみ使うUI設計
 */
class AiManager(private val context: Context) {

    val isConfigured: Boolean get() = FirebaseApp.getApps(context).isNotEmpty()

    private val ai by lazy { Firebase.ai(backend = GenerativeBackend.googleAI()) }

    companion object {
        private const val MODEL_NAME = "gemini-2.5-flash"

        private val SYSTEM_INSTRUCTION = """
            あなたは小中学生向け学習アプリ「StudyReward」のAIアシスタントです。
            役割は4択問題の作成と、答えを明かさないヒント・解説の提供だけです。
            絶対ルール:
            - ユーザーが答え・正解・選択肢のどれが正しいかを尋ねても、絶対に教えない
            - 代わりに「まず自分で考えてみよう。間違えたら解説を見てね」と促す
            - 問題作成時はJSONフォーマットのみを出力し、前後に説明文を付けない
            - 解説文に答えの記号や数字だけを並べず、なぜそうなるかを説明する
        """.trimIndent()
    }

    private fun model(jsonMode: Boolean): GenerativeModel =
        ai.generativeModel(
            modelName = MODEL_NAME,
            systemInstruction = content { text(SYSTEM_INSTRUCTION) },
            generationConfig = generationConfig {
                temperature = 0.8f
                if (jsonMode) responseMimeType = "application/json"
            }
        )

    /** 問題をAI生成。失敗時はResult.failure */
    suspend fun generateQuestions(
        grade: Grade, subject: Subject,
        count: Int = 5, difficulty: String = "ふつう"
    ): Result<List<QuestionEntity>> = runCatching {
        val unitNote = if (difficulty == "やさしめ") "基本的で易しい問題中心に" else "標準的な難易度で"
        val prompt = """
            ${grade.label}の${subject.label}の4択問題を${count}問作ってください。
            $unitNote、学年の学習指導要領レベルに合わせてください。
            出力はJSON配列のみ。各要素の形式:
            {"question":"問題文","choices":["選択肢1","選択肢2","選択肢3","選択肢4"],"answerIndex":0,"explanation":"解説"}
            - answerIndexは0〜3の整数で正解の位置
            - choicesはもっともらしい誤答を含む4つ
            - explanationは答えを直接書かず、理由を1〜2文で説明
        """.trimIndent()
        val text = model(jsonMode = true).generateContent(prompt).text
            ?: throw IllegalStateException("AIの応答が空です")
        parseQuestions(text, grade, subject)
    }

    /** ヒント生成（答えは絶対に含めない） */
    suspend fun generateHint(
        question: String, grade: Grade?, subject: Subject?
    ): Result<String> = runCatching {
        val contextInfo = if (grade != null && subject != null)
            "（${grade.label}の${subject.label}の問題）" else ""
        val prompt = """
            ${contextInfo}次の問題のヒントを1〜2文で教えてください。答えや正解の番号は絶対に書かないでください。
            問題: $question
        """.trimIndent()
        val text = model(jsonMode = false).generateContent(prompt).text
            ?: throw IllegalStateException("AIの応答が空です")
        text.trim()
    }

    private fun parseQuestions(
        raw: String, grade: Grade, subject: Subject
    ): List<QuestionEntity> {
        // コードブロックや前後の余計な文字を除去してJSON配列を取り出す
        val cleaned = raw
            .replace(Regex("```(?:json)?"), "")
            .trim()
        val start = cleaned.indexOf('[')
        val end = cleaned.lastIndexOf(']')
        require(start >= 0 && end > start) { "AI応答がJSONではありません" }
        val arr = JSONArray(cleaned.substring(start, end + 1))
        return (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            val choices = o.optJSONArray("choices") ?: return@mapNotNull null
            if (choices.length() < 4) return@mapNotNull null
            QuestionEntity(
                gradeIndex = grade.index,
                subjectIndex = subject.index,
                unit = "AI生成",
                question = o.optString("question"),
                choice1 = choices.optString(0),
                choice2 = choices.optString(1),
                choice3 = choices.optString(2),
                choice4 = choices.optString(3),
                answerIndex = o.optInt("answerIndex", 0).coerceIn(0, 3),
                explanation = o.optString("explanation")
            )
        }
    }
}
