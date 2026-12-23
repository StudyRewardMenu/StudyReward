package jp.studyreward.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import jp.studyreward.app.data.Grade
import jp.studyreward.app.data.QuestionEntity
import jp.studyreward.app.data.Subject
import kotlinx.coroutines.delay

// ============ 学年・教科・単元選択 ============

@Composable
fun LearnScreen(
    onBack: () -> Unit,
    onStartQuiz: (Grade, Subject, Int) -> Unit, // unitIndex: -1=全単元
    vm: LearnViewModel = viewModel(factory = LearnViewModel.factory(
        androidx.compose.ui.platform.LocalContext.current.applicationContext as android.app.Application
    ))
) {
    var selectedGrade by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<Grade?>(null) }
    var selectedSubject by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<Subject?>(null) }
    var selectedUnit by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<Int>(-1) }
    val units by vm.units.collectAsState()

    androidx.compose.runtime.LaunchedEffect(selectedGrade, selectedSubject) {
        if (selectedGrade != null && selectedSubject != null) {
            vm.loadUnits(selectedGrade!!, selectedSubject!!)
            selectedUnit = -1
        }
    }

    Column(
        Modifier.fillMaxSize().background(Cream).verticalScroll(rememberScrollState()).padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "戻る") }
            Text("学年を選んでね", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        Text("1. 学年を選択", fontWeight = FontWeight.Bold, color = PopPurple)
        Spacer(Modifier.height(8.dp))
        Grade.entries.chunked(3).forEach { rowGrades ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowGrades.forEach { g ->
                    GradeChip(g, selectedGrade == g, Modifier.weight(1f)) {
                        selectedGrade = g; selectedSubject = null; selectedUnit = -1
                    }
                }
                repeat(3 - rowGrades.size) { Spacer(Modifier.weight(1f)) }
            }
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text("2. 教科を選択", fontWeight = FontWeight.Bold, color = PopPurple)
        Spacer(Modifier.height(8.dp))
        val subjectColors = listOf(PopTeal, PopOrange, PopPink, PopBlue, PopPurple)
        Subject.entries.forEachIndexed { i, s ->
            val enabled = selectedGrade != null
            Button(
                onClick = { if (enabled) selectedSubject = s },
                enabled = enabled,
                modifier = Modifier.fillMaxWidth().height(52.dp).padding(vertical = 4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedSubject == s) subjectColors[i] else subjectColors[i].copy(alpha = 0.55f)
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(s.label, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
        if (selectedGrade == null) {
            Spacer(Modifier.height(8.dp))
            Text("先に学年を選んでね", color = Color(0xFF8D6E63), fontSize = 13.sp)
        }
        if (selectedSubject != null) {
            Spacer(Modifier.height(16.dp))
            Text("3. 単元を選択", fontWeight = FontWeight.Bold, color = PopPurple)
            Spacer(Modifier.height(8.dp))
            val unitOptions = listOf(
                -1 to "すべて（ランダム）",
                jp.studyreward.app.data.QuizPresets.AI_QUIZ_UNIT_INDEX to "AI生成"
            ) + units.mapIndexed { i, u -> i to u }
            unitOptions.chunked(2).forEach { rowUnits ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowUnits.forEach { (idx, label) ->
                        val selected = selectedUnit == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) PopTeal else Color.White)
                                .border(2.dp, if (selected) PopTeal else Color(0xFFE0D7C3), RoundedCornerShape(12.dp))
                                .clickable { selectedUnit = idx }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                label, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                                color = if (selected) Color.White else Color(0xFF5D4037),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    repeat(2 - rowUnits.size) { Spacer(Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(8.dp))
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    selectedGrade?.let { g -> selectedSubject?.let { s -> onStartQuiz(g, s, selectedUnit) } }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PopOrange),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("クイズ開始！", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun GradeChip(g: Grade, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) PopPurple else Color.White)
            .border(2.dp, if (selected) PopPurple else Color(0xFFE0D7C3), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            g.label.replace("小学", "小").replace("中学", "中"),
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else Color(0xFF5D4037),
            fontSize = 14.sp
        )
    }
}

// ============ クイズ ============

@Composable
fun QuizScreen(
    grade: Grade,
    subject: Subject,
    unitIndex: Int = -1,
    onExit: () -> Unit,
    vm: QuizViewModel = viewModel(factory = QuizViewModel.factory(
        androidx.compose.ui.platform.LocalContext.current.applicationContext as android.app.Application,
        grade, subject, unitIndex
    ))
) {
    val state by vm.state.collectAsState()
    val hint by vm.hint.collectAsState()
    val aiAvailable = (androidx.compose.ui.platform.LocalContext.current
        .applicationContext as? jp.studyreward.app.StudyRewardApp)?.aiManager?.isConfigured == true

    Column(
        Modifier.fillMaxSize().background(Cream).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onExit) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "やめる") }
            Text(
                "${grade.label} ${subject.label}" +
                    if (state.unitName.isNotEmpty()) " ・${state.unitName}" else "",
                fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PopPurple
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "${state.index + 1} / ${state.total}問",
            color = Color(0xFF8D6E63), fontSize = 14.sp
        )
        Spacer(Modifier.height(16.dp))

        when {
            state.loading -> CircularProgressIndicator(color = PopPurple)
            state.error != null -> QuizError(state.error!!, onExit)
            state.finished -> ResultContent(state, onExit)
            state.current != null -> QuizContent(state, vm, hint, aiAvailable)
            else -> Text("問題がありません", color = Color.Red)
        }
    }

    if (hint != null && hint != "考え中…") {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { vm.dismissHint() },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { vm.dismissHint() }) {
                    Text("とじる")
                }
            },
            title = { Text("ヒント", fontWeight = FontWeight.Bold) },
            text = { Text(hint ?: "") }
        )
    } else if (hint == "考え中…") {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { },
            confirmButton = {},
            title = { Text("ヒント") },
            text = { Text("AIが考えています…") }
        )
    }
}

@Composable
private fun QuizError(message: String, onExit: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(top = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("エラー", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
        Spacer(Modifier.height(12.dp))
        Text(message, textAlign = TextAlign.Center, color = Color(0xFF5D4037))
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onExit,
            colors = ButtonDefaults.buttonColors(containerColor = PopPurple),
            shape = RoundedCornerShape(14.dp)
        ) { Text("もどる") }
    }
}

@Composable
private fun QuizContent(state: QuizUiState, vm: QuizViewModel, hint: String?, aiAvailable: Boolean) {
    val q = state.current!!
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            q.question,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(20.dp)
        )
    }
    Spacer(Modifier.height(16.dp))

    val choices = listOf(q.choice1, q.choice2, q.choice3, q.choice4)
    choices.forEachIndexed { i, choice ->
        val bg = when {
            !state.revealed -> Color.White
            i == q.answerIndex -> Color(0xFF81C784)
            i == state.selected && i != q.answerIndex -> Color(0xFFE57373)
            else -> Color(0xFFF5F5F5)
        }
        Card(
            colors = CardDefaults.cardColors(containerColor = bg),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 5.dp)
                .clickable(enabled = !state.revealed) { vm.select(i) }
        ) {
            Row(
                Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                state.revealed && i == q.answerIndex -> Color(0xFF2E7D32)
                                state.revealed && i == state.selected -> Color(0xFFC62828)
                                else -> PopPurple
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        ('A' + i).toString(),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
                Spacer(Modifier.size(12.dp))
                Text(choice, fontSize = 17.sp)
            }
        }
    }

    // AIヒントボタン（解答前のみ。答えは教えない設計）
    if (!state.revealed && aiAvailable) {
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = { vm.requestHint() },
            enabled = hint != "考え中…",
            modifier = Modifier.fillMaxWidth().height(44.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PopTeal.copy(alpha = 0.85f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("ヒントを見る", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }

    if (state.revealed) {
        Spacer(Modifier.height(12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9C4))) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    if (state.selected == q.answerIndex) "せいかい！+1分" else "ざんねん…こたえは「${choices[q.answerIndex]}」",
                    fontWeight = FontWeight.Bold,
                    color = if (state.selected == q.answerIndex) Color(0xFF2E7D32) else Color(0xFFC62828)
                )
                if (q.explanation.isNotEmpty()) {
                    Text(q.explanation, fontSize = 13.sp, color = Color(0xFF5D4037))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { vm.next() },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PopOrange),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(if (state.isLast) "けっかを見る" else "次の問題", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
    Spacer(Modifier.height(20.dp))
}

@Composable
private fun ResultContent(state: QuizUiState, onExit: () -> Unit) {
    var displayEarned by androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(0) }
    androidx.compose.runtime.LaunchedEffect(state.earnedSeconds) {
        // 獲得時間アニメーション: 0→獲得秒数までカウントアップ
        val target = state.earnedSeconds
        val steps = 30
        for (i in 1..steps) {
            displayEarned = target * i / steps
            delay(30)
        }
        displayEarned = target
    }

    val perfect = state.correctCount == state.total && state.total > 0
    Column(
        Modifier.fillMaxWidth().padding(top = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("おつかれさま！", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = PopPurple)
        Spacer(Modifier.height(20.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("せいかい数", fontSize = 14.sp, color = Color(0xFF8D6E63))
                Text(
                    "${state.correctCount} / ${state.total}",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = PopOrange
                )
                if (perfect) {
                    Text("全問正解ボーナス！", color = PopPink, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Card(colors = CardDefaults.cardColors(containerColor = PopTeal)) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("スマホ時間ゲット", color = Color.White, fontSize = 16.sp)
                Text(
                    "+${formatSeconds(displayEarned)}",
                    color = Color.White,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(30.dp))
        Button(
            onClick = onExit,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PopPurple),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("ホームに戻る", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}
