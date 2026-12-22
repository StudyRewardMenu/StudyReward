package jp.studyreward.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF7E57C2),
    secondary = Color(0xFFFF8A65),
    tertiary = Color(0xFF26A69A),
    background = Color(0xFFFFF8E1),
    surface = Color.White
)

@Composable
fun StudyRewardTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) LightColors else LightColors,
        content = content
    )
}
