// navigation/AppNavGraph.kt
package com.sprinter.studyspot.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.sprinter.studyspot.timer.ui.TimerScreen
import com.sprinter.studyspot.timer.ui.TimerSettingScreen

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "timer"
    ) {
        // 타이머 메인 화면
        composable(
            route = "timer?title={title}&color={color}&hour={hour}&minute={minute}&second={second}",
            arguments = listOf(
                navArgument("title") { type = NavType.StringType; defaultValue = "기본 타이머" },
                navArgument("color") { type = NavType.StringType; defaultValue = "0" },
                navArgument("hour") { type = NavType.IntType; defaultValue = 0 },
                navArgument("minute") { type = NavType.IntType; defaultValue = 0 },
                navArgument("second") { type = NavType.IntType; defaultValue = 0 }
            )
        ) { backStackEntry ->
            val title = backStackEntry.arguments?.getString("title") ?: "기본 타이머"
            val colorValue = backStackEntry.arguments?.getString("color") ?: "0"
            val hour = backStackEntry.arguments?.getInt("hour") ?: 0
            val minute = backStackEntry.arguments?.getInt("minute") ?: 0
            val second = backStackEntry.arguments?.getInt("second") ?: 0

            TimerScreen(
                navController = navController,
                colorValue = colorValue,
                title = title,
                hour = hour,
                minute = minute,
                second = second
            )
        }

        // 타이머 설정 화면
        composable(
            route = "timerSetting?title={title}&color={color}&hour={hour}&minute={minute}&second={second}",
            arguments = listOf(
                navArgument("title") { type = NavType.StringType; defaultValue = "자바스크립트" },
                navArgument("color") { type = NavType.StringType; defaultValue = "0" },
                navArgument("hour") { type = NavType.IntType; defaultValue = 0 },
                navArgument("minute") { type = NavType.IntType; defaultValue = 0 },
                navArgument("second") { type = NavType.IntType; defaultValue = 0 }
            )
        ) { backStackEntry ->
            val title = backStackEntry.arguments?.getString("title") ?: "자바스크립트"
            val colorValue = backStackEntry.arguments?.getString("color") ?: "0"
            val hour = backStackEntry.arguments?.getInt("hour") ?: 0
            val minute = backStackEntry.arguments?.getInt("minute") ?: 0
            val second = backStackEntry.arguments?.getInt("second") ?: 0

            val initialColor = if (colorValue == "0" || colorValue.isBlank()) {
                null
            } else {
                try { Color(colorValue.toULong()) } catch (e: Exception) { null }
            }

            TimerSettingScreen(
                navController = navController,
                initialTitle = title,
                initialHour = hour,
                initialMinute = minute,
                initialSecond = second,
                initialColor = initialColor
            )
        }
    }
}