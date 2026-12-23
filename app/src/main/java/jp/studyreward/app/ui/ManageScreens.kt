package jp.studyreward.app.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import jp.studyreward.app.data.Grade
import jp.studyreward.app.data.Subject
import jp.studyreward.app.monitor.Permissions
import kotlinx.coroutines.launch

// ============ ステータス画面 ============

@Composable
fun StatsScreen(
    onBack: () -> Unit,
    onStartAiQuiz: (Grade, Subject) -> Unit = { _, _ -> },
    vm: StatsViewModel = viewModel()
) {
    val streak by vm.streak.collectAsState()
    val stats by vm.subjectStats.collectAsState()
    val earned by vm.earnedTotalSeconds.collectAsState()
    val context = LocalContext.current
    val aiAvailable = (context.applicationContext as? jp.studyreward.app.StudyRewardApp)
        ?.aiManager?.isConfigured == true
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var aiMessage by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf<String?>(null)
    }

    Column(
        Modifier.fillMaxSize().background(Cream).verticalScroll(rememberScrollState()).padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "戻る") }
            Text("わたしの成績", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("連続学習", "${streak}日", PopOrange, Modifier.weight(1f))
            StatCard("累計ゲット", formatSeconds(earned), PopTeal, Modifier.weight(1f))
        }
        Spacer(Modifier.height(20.dp))
        Text("教科ごとの正答率", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PopPurple)
        Spacer(Modifier.height(8.dp))

        Subject.entries.forEach { subject ->
            val stat = stats.find { it.subjectIndex == subject.index }
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(subject.label, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text(
                            if (stat == null || stat.total == 0) "未挑戦"
                            else "%.0f%%".format(stat.accuracy * 100),
                            fontWeight = FontWeight.Bold,
                            color = PopOrange
                        )
                    }
                    if (stat != null && stat.total > 0) {
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { stat.accuracy },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = PopTeal,
                            trackColor = Color(0xFFE0D7C3)
                        )
                        Text(
                            "${stat.correct}/${stat.total}問正解（${stat.attempts}回）",
                            fontSize = 12.sp, color = Color(0xFF8D6E63)
                        )
                    }
                }
            }
        }

        // ===== AI苦手克服モード =====
        if (aiAvailable) {
            Spacer(Modifier.height(20.dp))
            Text("AIアシスト", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PopPurple)
            Spacer(Modifier.height(8.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "正答率がいちばん低い教科を分析して、AIが復習問題を作ります",
                        fontSize = 13.sp, color = Color(0xFF5D4037)
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            scope.launch {
                                val cat = vm.weakestCategory()
                                if (cat == null) {
                                    aiMessage = "まだ学習記録がありません。先にクイズに挑戦してね"
                                } else {
                                    aiMessage = null
                                    onStartAiQuiz(cat.first, cat.second)
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PopPink),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("AIで復習クイズ！", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    aiMessage?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(it, fontSize = 13.sp, color = Color(0xFFC62828))
                    }
                }
            }
        }
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun StatCard(label: String, value: String, color: Color, modifier: Modifier) {
    Card(colors = CardDefaults.cardColors(containerColor = color), modifier = modifier) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = Color.White, fontSize = 13.sp)
            Text(value, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// ============ 制限アプリ選択 ============

@Composable
fun AppsScreen(onBack: () -> Unit, vm: AppsViewModel = viewModel()) {
    val apps by vm.apps.collectAsState()
    val blocked by vm.blocked.collectAsState()
    val context = LocalContext.current

    Column(
        Modifier.fillMaxSize().background(Cream).padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "戻る") }
            Column {
                Text("制限するアプリ", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("チェックしたアプリは時間制限されます", fontSize = 13.sp, color = Color(0xFF8D6E63))
            }
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(apps, key = { it.packageName }) { app ->
                val checked = app.packageName in blocked
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (checked) Color(0xFFFFE0B2) else Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        app.icon?.let { drawable ->
                            androidx.compose.foundation.Image(
                                bitmap = drawable.toBitmap(96, 96).asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(app.label, fontWeight = FontWeight.Bold)
                            Text(app.packageName, fontSize = 11.sp, color = Color(0xFF8D6E63))
                        }
                        Checkbox(checked = checked, onCheckedChange = { vm.toggle(app.packageName, it) })
                    }
                }
            }
        }
    }
}

// ============ 権限セットアップ ============

@Composable
fun SetupScreen(onBack: () -> Unit, vm: HomeViewModel = viewModel()) {
    val context = LocalContext.current
    val perms by vm.permissions.collectAsState()

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { vm.refreshPermissions() }

    fun refresh() = vm.refreshPermissions()

    Column(
        Modifier.fillMaxSize().background(Cream).verticalScroll(rememberScrollState()).padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "戻る") }
            Text("初期設定", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "このアプリが正しく動くには3つの権限が必要です。順番に設定してください。",
            fontSize = 14.sp, color = Color(0xFF5D4037)
        )
        Spacer(Modifier.height(16.dp))

        PermissionCard(
            title = "1. 使用状況へのアクセス",
            description = "どのアプリが前面で使われているかを確認し、制限時間を管理します。",
            granted = perms.usageStats
        ) {
            context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        }
        PermissionCard(
            title = "2. 他のアプリの上に重ねて表示",
            description = "時間切れのときに全画面のロック画面を表示します。",
            granted = perms.overlay
        ) {
            context.startActivity(
                Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${context.packageName}")
                )
            )
        }
        PermissionCard(
            title = "3. 通知の許可",
            description = "バックグラウンドで監視を続けるための通知です。",
            granted = perms.notification
        ) {
            if (android.os.Build.VERSION.SDK_INT >= 33) {
                notifLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            } else {
                refresh()
            }
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { refresh() },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PopTeal),
            shape = RoundedCornerShape(14.dp)
        ) { Text("設定を再確認", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun PermissionCard(
    title: String,
    description: String,
    granted: Boolean,
    onAction: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (granted) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                    null,
                    tint = if (granted) Color(0xFF43A047) else Color(0xFFE53935),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.weight(1f))
                Text(
                    if (granted) "OK" else "未設定",
                    color = if (granted) Color(0xFF43A047) else Color(0xFFE53935),
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(description, fontSize = 13.sp, color = Color(0xFF5D4037))
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onAction,
                enabled = !granted,
                colors = ButtonDefaults.buttonColors(containerColor = PopOrange),
                shape = RoundedCornerShape(10.dp)
            ) { Text(if (granted) "設定済み" else "設定画面を開く") }
        }
    }
}
