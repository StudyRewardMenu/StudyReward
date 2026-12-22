package jp.studyreward.app.ui

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import jp.studyreward.app.data.SettingsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** 使用時間設定画面（保護者メニュー配下） */
@Composable
fun ParentSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as Application
    val settings = remember { SettingsRepository(app) }
    val scope = rememberCoroutineScope()

    var rewardMin by remember { mutableIntStateOf(1) }
    var bonusMin by remember { mutableIntStateOf(3) }
    var initialMin by remember { mutableIntStateOf(10) }
    var dailyLimitMin by remember { mutableIntStateOf(0) } // 0=無制限
    var monitorOn by remember { mutableStateOf(true) }
    var consumedToday by remember { mutableIntStateOf(0) }
    var savedMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        rewardMin = settings.rewardSecondsFlow.first() / 60
        bonusMin = settings.perfectBonusFlow.first() / 60
        initialMin = settings.initialSecondsFlow.first() / 60
        dailyLimitMin = settings.dailyLimitFlow.first() / 60
        monitorOn = settings.monitorEnabled.first()
        consumedToday = settings.consumedTodaySeconds()
    }

    fun save() {
        scope.launch {
            settings.setRewardConfig(rewardMin * 60, bonusMin * 60)
            settings.setInitialSeconds(initialMin * 60)
            settings.setDailyLimitSeconds(dailyLimitMin * 60)
            settings.setMonitorEnabled(monitorOn)
            savedMessage = "保存しました"
        }
    }

    Column(
        Modifier.fillMaxSize().background(Cream).verticalScroll(rememberScrollState()).padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "戻る") }
            Text("使用時間設定", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        Text("保護者向けの設定です", fontSize = 13.sp, color = Color(0xFF8D6E63))
        Spacer(Modifier.height(16.dp))

        SettingNumberCard("1問正解あたりの獲得時間", "分", rewardMin) { rewardMin = it }
        SettingNumberCard("全問正解ボーナス", "分", bonusMin) { bonusMin = it }
        SettingNumberCard("初期残り時間（リセット時）", "分", initialMin) { initialMin = it }
        SettingNumberCard("1日の使用上限（0=無制限）", "分/日", dailyLimitMin) { dailyLimitMin = it }

        Spacer(Modifier.height(8.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("制限モニター", fontWeight = FontWeight.Bold)
                    Text("OFFにすると時間制限が働きません", fontSize = 12.sp, color = Color(0xFF8D6E63))
                }
                Switch(checked = monitorOn, onCheckedChange = { monitorOn = it })
            }
        }

        Spacer(Modifier.height(8.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9C4))) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("本日の制限アプリ使用時間", fontWeight = FontWeight.Bold)
                    Text(formatSeconds(consumedToday), fontSize = 22.sp, color = PopOrange)
                }
                TextButton(onClick = {
                    scope.launch {
                        consumedToday = settings.consumedTodaySeconds()
                    }
                }) { Text("更新") }
            }
        }

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = { save() },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PopPurple),
            shape = RoundedCornerShape(16.dp)
        ) { Text("保存する", fontSize = 18.sp, fontWeight = FontWeight.Bold) }

        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                scope.launch {
                    settings.resetRemainingToInitial()
                    savedMessage = "残り時間を初期値に戻しました"
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PopOrange),
            shape = RoundedCornerShape(14.dp)
        ) { Text("残り時間を初期値にリセット", fontSize = 15.sp, fontWeight = FontWeight.Bold) }

        savedMessage?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, color = Color(0xFF43A047), fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun SettingNumberCard(label: String, unit: String, value: Int, onChange: (Int) -> Unit) {
    var text by remember(value) { mutableStateOf(value.toString()) }
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, modifier = Modifier.weight(1f), fontSize = 15.sp)
            OutlinedTextField(
                value = text,
                onValueChange = {
                    text = it.filter { c -> c.isDigit() }.take(4)
                    text.toIntOrNull()?.let(onChange)
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.width(90.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(unit, color = Color(0xFF8D6E63))
        }
    }
}
