package jp.studyreward.app.ui

import android.app.Application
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import jp.studyreward.app.data.SettingsRepository
import kotlinx.coroutines.launch

private enum class PinMode(val title: String) {
    VERIFY_EXISTING("保護者PINを入力"),
    SET_NEW_1("保護者PINを設定（4桁）"),
    SET_NEW_2("もう一度PINを入力"),
    CHANGE_VERIFY("現在のPINを入力"),
    CHANGE_NEW_1("新しいPINを入力（4桁）"),
    CHANGE_NEW_2("新しいPINをもう一度入力")
}

/**
 * 保護者メニュー入口。
 * PIN未設定なら初回PIN設定、設定済みならPIN入力→メニュー表示。
 */
@Composable
fun ParentScreen(
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenApps: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as Application
    val settings = remember { SettingsRepository(app) }
    val scope = rememberCoroutineScope()

    var unlocked by remember { mutableStateOf(false) }
    var hasPin by remember { mutableStateOf<Boolean?>(null) }
    var mode by remember { mutableStateOf(PinMode.VERIFY_EXISTING) }
    var pinInput by remember { mutableStateOf("") }
    var pendingNewPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { hasPin = settings.hasPin() }

    fun resetPinState(m: PinMode) {
        mode = m; pinInput = ""; pendingNewPin = ""; error = null
    }

    fun onPinComplete() {
        scope.launch {
            when (mode) {
                PinMode.VERIFY_EXISTING -> {
                    if (settings.verifyPin(pinInput)) unlocked = true
                    else { error = "PINが違います"; pinInput = "" }
                }
                PinMode.SET_NEW_1 -> {
                    pendingNewPin = pinInput
                    resetPinState(PinMode.SET_NEW_2)
                }
                PinMode.SET_NEW_2 -> {
                    if (pinInput == pendingNewPin) {
                        settings.setPin(pinInput)
                        hasPin = true; unlocked = true
                    } else {
                        error = "PINが一致しません"
                        resetPinState(PinMode.SET_NEW_1)
                    }
                }
                PinMode.CHANGE_VERIFY -> {
                    if (settings.verifyPin(pinInput)) resetPinState(PinMode.CHANGE_NEW_1)
                    else { error = "PINが違います"; pinInput = "" }
                }
                PinMode.CHANGE_NEW_1 -> {
                    pendingNewPin = pinInput
                    resetPinState(PinMode.CHANGE_NEW_2)
                }
                PinMode.CHANGE_NEW_2 -> {
                    if (pinInput == pendingNewPin) {
                        settings.setPin(pinInput)
                        unlocked = true
                    } else {
                        error = "PINが一致しません"
                        resetPinState(PinMode.CHANGE_NEW_1)
                    }
                }
            }
        }
    }

    // PIN未設定なら最初から新規設定モード
    LaunchedEffect(hasPin) {
        if (hasPin == false && !unlocked && mode == PinMode.VERIFY_EXISTING) {
            resetPinState(PinMode.SET_NEW_1)
        }
    }

    Column(
        Modifier.fillMaxSize().background(Cream).verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "戻る") }
            Text("保護者メニュー", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(24.dp))

        if (unlocked) {
            ParentMenuItem("使用時間設定", "リワード・上限・初期時間", Icons.Filled.Settings, PopPurple, onOpenSettings)
            Spacer(Modifier.height(12.dp))
            ParentMenuItem("制限アプリ選択", "ブロックするアプリを管理", Icons.Filled.Block, PopPink, onOpenApps)
            Spacer(Modifier.height(12.dp))
            ParentMenuItem("PIN変更", "保護者PINを変更する", Icons.Filled.Lock, PopTeal) {
                resetPinState(PinMode.CHANGE_VERIFY)
                unlocked = false
            }
            Spacer(Modifier.height(30.dp))
        } else {
            // ---- PIN入力 ----
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.Lock, null, tint = PopPurple, modifier = Modifier.size(40.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(mode.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        repeat(4) { i ->
                            Box(
                                Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(if (i < pinInput.length) PopPurple else Color(0xFFE0D7C3))
                            )
                        }
                    }
                    error?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(it, color = Color(0xFFC62828), fontSize = 13.sp)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "", "0", "⌫")
            keys.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { k ->
                        if (k.isEmpty()) Spacer(Modifier.size(72.dp))
                        else PinKey(k) {
                            when (k) {
                                "⌫" -> pinInput = pinInput.dropLast(1)
                                else -> if (pinInput.length < 4) pinInput += k
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            if (pinInput.length == 4) {
                Button(
                    onClick = { onPinComplete() },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PopPurple),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("OK", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun PinKey(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(Color.White)
            .border(1.dp, Color(0xFFE0D7C3), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = PopPurple)
    }
}

@Composable
private fun ParentMenuItem(title: String, subtitle: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(color),
                contentAlignment = Alignment.Center
            ) { Icon(icon, null, tint = Color.White) }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(subtitle, fontSize = 13.sp, color = Color(0xFF8D6E63))
            }
        }
    }
}
