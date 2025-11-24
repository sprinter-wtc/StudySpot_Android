package com.sprinter.studyspot.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.sprinter.studyspot.timer.ui.RecordDetailScreen // ✅ 추가
import com.sprinter.studyspot.timer.ui.TimerRunningScreen
import com.sprinter.studyspot.timer.ui.TimerScreen
import com.sprinter.studyspot.timer.ui.TimerSettingScreen
import com.sprinter.studyspot.timer.ui.component.BottomNavBar
import com.sprinter.studyspot.timer.viewmodel.TimerViewModel
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

@Composable
fun AppNavGraph(navController: NavHostController) {
    val timerViewModel: TimerViewModel = viewModel()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ""

    Scaffold(
        bottomBar = {
            if (!currentRoute.startsWith("timerSetting") &&
                !currentRoute.startsWith("timerRunning") &&
                !currentRoute.startsWith("recordDetail")
            ) {
                BottomNavBar(navController = navController, currentRoute = currentRoute)
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "timer",
            modifier =
                androidx.compose.ui.Modifier
                    .padding(innerPadding),
        ) {
            // ✅ 타이머 메인 화면
            composable(
                route = "timer?title={title}&color={color}&hour={hour}&minute={minute}&second={second}",
                arguments =
                    listOf(
                        navArgument("title") {
                            type = NavType.StringType
                            defaultValue = "기본 타이머"
                        },
                        navArgument("color") {
                            type = NavType.StringType
                            defaultValue = "0"
                        },
                        navArgument("hour") {
                            type = NavType.IntType
                            defaultValue = 0
                        },
                        navArgument("minute") {
                            type = NavType.IntType
                            defaultValue = 0
                        },
                        navArgument("second") {
                            type = NavType.IntType
                            defaultValue = 0
                        },
                    ),
            ) { backStackEntry ->
                val title = backStackEntry.arguments?.getString("title") ?: "기본 타이머"
                val colorValue = backStackEntry.arguments?.getString("color") ?: "0"
                val hour = backStackEntry.arguments?.getInt("hour") ?: 0
                val minute = backStackEntry.arguments?.getInt("minute") ?: 0
                val second = backStackEntry.arguments?.getInt("second") ?: 0

                TimerScreen(
                    navController = navController,
                    timerViewModel = timerViewModel,
                    colorValue = colorValue,
                    title = title,
                    hour = hour,
                    minute = minute,
                    second = second,
                )
            }

            // ✅ 타이머 설정 화면
            composable(
                route = "timerSetting?id={id}&title={title}&color={color}&hour={hour}&minute={minute}&second={second}",
                arguments =
                    listOf(
                        navArgument("id") {
                            type = NavType.StringType
                            defaultValue = ""
                        },
                        navArgument("title") {
                            type = NavType.StringType
                            defaultValue = "자바스크립트"
                        },
                        navArgument("color") {
                            type = NavType.StringType
                            defaultValue = "0"
                        },
                        navArgument("hour") {
                            type = NavType.IntType
                            defaultValue = 0
                        },
                        navArgument("minute") {
                            type = NavType.IntType
                            defaultValue = 0
                        },
                        navArgument("second") {
                            type = NavType.IntType
                            defaultValue = 0
                        },
                    ),
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id") ?: ""
                val title = backStackEntry.arguments?.getString("title") ?: "자바스크립트"
                val colorValue = backStackEntry.arguments?.getString("color") ?: "0"
                val hour = backStackEntry.arguments?.getInt("hour") ?: 0
                val minute = backStackEntry.arguments?.getInt("minute") ?: 0
                val second = backStackEntry.arguments?.getInt("second") ?: 0

                val initialColor =
                    if (colorValue == "0" || colorValue.isBlank()) {
                        null
                    } else {
                        try {
                            Color(colorValue.toULong())
                        } catch (e: Exception) {
                            null
                        }
                    }

                TimerSettingScreen(
                    navController = navController,
                    timerViewModel = timerViewModel,
                    initialTitle = title,
                    initialHour = hour,
                    initialMinute = minute,
                    initialSecond = second,
                    initialColor = initialColor,
                    timerId = if (id.isNotEmpty()) id else null,
                )
            }

            // ✅ 타이머 실행 화면
            composable(
                route = "timerRunning?title={title}&color={color}&total={total}",
                arguments =
                    listOf(
                        navArgument("title") {
                            type = NavType.StringType
                            defaultValue = ""
                        },
                        navArgument("color") {
                            type = NavType.StringType
                            defaultValue = "0"
                        },
                        navArgument("total") {
                            type = NavType.LongType
                            defaultValue = 0L
                        },
                    ),
            ) { backStackEntry ->
                val rawTitle = backStackEntry.arguments?.getString("title") ?: "기본 타이머"
                val title = URLDecoder.decode(rawTitle, StandardCharsets.UTF_8.toString())
                val colorValue = backStackEntry.arguments?.getString("color") ?: "0"
                val total = backStackEntry.arguments?.getLong("total") ?: 0L

                val color =
                    try {
                        if (colorValue == "0" || colorValue.isBlank()) {
                            Color(0xFFD9D9D9)
                        } else {
                            Color(colorValue.toULong())
                        }
                    } catch (e: Exception) {
                        Color(0xFFD9D9D9)
                    }

                TimerRunningScreen(
                    navController = navController,
                    title = title,
                    color = color,
                    totalSeconds = total,
                )
            }

// ✅ 기록 상세 화면
            composable(
                route = "recordDetail/{recordId}?title={title}&color={color}",
                arguments =
                    listOf(
                        navArgument("recordId") { type = NavType.StringType },
                        navArgument("title") {
                            type = NavType.StringType
                            defaultValue = ""
                        },
                        navArgument("color") {
                            type = NavType.StringType
                            defaultValue = "0"
                        }, // ← 수정됨
                    ),
            ) { backStackEntry ->

                val recordId = backStackEntry.arguments?.getString("recordId") ?: ""

                // title 디코딩
                val rawTitle = backStackEntry.arguments?.getString("title") ?: ""
                val title = URLDecoder.decode(rawTitle, StandardCharsets.UTF_8.toString())

                // color 변환 (문자열 → Color)
                val rawColor = backStackEntry.arguments?.getString("color") ?: "0"
                val color =
                    try {
                        if (rawColor == "0" || rawColor.isBlank()) {
                            Color(0xFFD9D9D9)
                        } else {
                            Color(rawColor.toULong())
                        }
                    } catch (e: Exception) {
                        Color(0xFFD9D9D9)
                    }

                RecordDetailScreen(
                    navController = navController,
                    recordId = recordId,
                    title = title,
                    color = color,
                    timerViewModel = timerViewModel,
                )
            }
        }
    }
}
