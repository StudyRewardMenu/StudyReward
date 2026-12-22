package jp.studyreward.app.ui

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

val PopOrange = Color(0xFFFF8A65)
val PopPurple = Color(0xFF7E57C2)
val PopTeal = Color(0xFF26A69A)
val PopPink = Color(0xFFEC407A)
val PopBlue = Color(0xFF42A5F5)
val Cream = Color(0xFFFFF8E1)

fun formatSeconds(total: Int): String {
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}

@Composable
fun HomeScreen(
    onLearn: () -> Unit,
    onStats: () -> Unit,
    onParent: () -> Unit,
    onSetup: () -> Unit,
    vm: HomeViewModel = viewModel()
) {
    val remaining by vm.remainingSeconds.collectAsState()
    val streak by vm.streak.collectAsState()
    val blockedCount by vm.blockedCount.collectAsState()
    val perms by vm.permissions.collectAsState()
    val userEmail by vm.userEmail.collectAsState()
    val announcement by vm.announcement.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    val activity = context as? android.app.Activity

    androidx.compose.runtime.LaunchedEffect(perms.allGranted) {
        if (perms.allGranted) vm.startMonitor()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))
        Text("StudyReward", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = PopPurple)
        Text("勉強してスマホ時間をゲット！", fontSize = 16.sp, color = Color(0xFF795548))
        Spacer(Modifier.height(20.dp))

        if (!perms.allGranted) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("初期設定が必要です", fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                    Text("権限を設定すると制限機能が使えます", fontSize = 13.sp)
                    TextButton(onClick = onSetup) { Text("設定画面へ →") }
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        // 残り時間カード
        Card(
            colors = CardDefaults.cardColors(containerColor = PopOrange),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("残りスマホ使用可能時間", color = Color.White, fontSize = 16.sp)
                Text(
                    formatSeconds(remaining),
                    color = Color.White,
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, null, tint = Color(0xFFFFF59D), modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("連続学習 ${streak}日", color = Color.White, fontSize = 16.sp)
                }
            }
        }
        Spacer(Modifier.height(20.dp))

        // Google連携カード
        if (vm.firebaseConfigured) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("保護者ポータル連携", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(
                            userEmail ?: "未連携（成績・設定をWebで管理）",
                            fontSize = 12.sp,
                            color = Color(0xFF8D6E63)
                        )
                    }
                    if (userEmail == null) {
                        Button(
                            onClick = {
                                activity?.let { act ->
                                    vm.signInWithGoogle(act) { result ->
                                        result.onFailure {
                                            android.widget.Toast.makeText(
                                                context, it.message ?: "ログイン失敗", android.widget.Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PopBlue),
                            shape = RoundedCornerShape(10.dp)
                        ) { Text("連携", fontSize = 14.sp) }
                    } else {
                        TextButton(onClick = { vm.signOut() }) { Text("解除", fontSize = 13.sp) }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        MenuButton("学習する！", Icons.Filled.MenuBook, PopTeal, onLearn)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SmallMenuButton("成績", Icons.Filled.BarChart, PopBlue, Modifier.weight(1f), onStats)
            SmallMenuButton("保護者", Icons.Filled.Settings, PopPurple, Modifier.weight(1f), onParent)
        }
        Spacer(Modifier.height(12.dp))
        SmallMenuButton("権限設定", Icons.Filled.Settings, Color(0xFF8D6E63), Modifier.fillMaxWidth(), onSetup)

        Spacer(Modifier.height(24.dp))
        Text(
            "制限中アプリ: ${blockedCount}個",
            fontSize = 14.sp, color = Color(0xFF8D6E63)
        )
        Spacer(Modifier.height(40.dp))
    }

    // Web管理サイトからのお知らせ
    announcement?.let { ann ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { vm.markAnnouncementRead(ann.id) },
            title = { Text(ann.title, fontWeight = FontWeight.Bold) },
            text = { Text(ann.body) },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { vm.markAnnouncementRead(ann.id) }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
private fun MenuButton(label: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(64.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = RoundedCornerShape(16.dp)
    ) {
        Icon(icon, null, tint = Color.White)
        Spacer(Modifier.width(12.dp))
        Text(label, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
private fun SmallMenuButton(label: String, icon: ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = RoundedCornerShape(14.dp)
    ) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}
