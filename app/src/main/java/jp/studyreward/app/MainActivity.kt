package jp.studyreward.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import jp.studyreward.app.data.Grade
import jp.studyreward.app.data.Subject
import jp.studyreward.app.ui.AppsScreen
import jp.studyreward.app.ui.HomeScreen
import jp.studyreward.app.ui.LearnScreen
import jp.studyreward.app.ui.ParentScreen
import jp.studyreward.app.ui.ParentSettingsScreen
import jp.studyreward.app.ui.QuizScreen
import jp.studyreward.app.ui.SetupScreen
import jp.studyreward.app.ui.StatsScreen
import jp.studyreward.app.ui.theme.StudyRewardTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StudyRewardTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AppNav()
                }
            }
        }
    }
}

@Composable
fun AppNav() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "home") {
        composable("home") {
            HomeScreen(
                onLearn = { nav.navigate("learn") },
                onStats = { nav.navigate("stats") },
                onParent = { nav.navigate("parent") },
                onSetup = { nav.navigate("setup") }
            )
        }
        composable("learn") {
            LearnScreen(
                onBack = { nav.popBackStack() },
                onStartQuiz = { g, s, u -> nav.navigate("quiz/${g.index}/${s.index}/$u") }
            )
        }
        composable(
            "quiz/{grade}/{subject}/{unitIndex}",
            arguments = listOf(
                navArgument("grade") { type = NavType.IntType },
                navArgument("subject") { type = NavType.IntType },
                navArgument("unitIndex") { type = NavType.IntType; defaultValue = -1 }
            )
        ) { entry ->
            val grade = Grade.of(entry.arguments?.getInt("grade") ?: 0)
            val subject = Subject.of(entry.arguments?.getInt("subject") ?: 0)
            val unitIndex = entry.arguments?.getInt("unitIndex") ?: -1
            QuizScreen(
                grade = grade,
                subject = subject,
                unitIndex = unitIndex,
                onExit = { nav.popBackStack("home", false) }
            )
        }
        composable("parent") {
            ParentScreen(
                onBack = { nav.popBackStack() },
                onOpenSettings = { nav.navigate("parent_settings") },
                onOpenApps = { nav.navigate("apps") }
            )
        }
        composable("parent_settings") {
            ParentSettingsScreen(onBack = { nav.popBackStack() })
        }
        composable("stats") {
            StatsScreen(
                onBack = { nav.popBackStack() },
                onStartAiQuiz = { g, s ->
                    nav.navigate("quiz/${g.index}/${s.index}/${jp.studyreward.app.data.QuizPresets.AI_QUIZ_UNIT_INDEX}")
                }
            )
        }
        composable("apps") {
            AppsScreen(onBack = { nav.popBackStack() })
        }
        composable("setup") {
            SetupScreen(onBack = { nav.popBackStack() })
        }
    }
}
