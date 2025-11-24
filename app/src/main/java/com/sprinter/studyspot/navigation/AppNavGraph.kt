package com.sprinter.studyspot.navigation

import android.content.Context
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.sprinter.studyspot.auth.ui.LoginScreen
import com.sprinter.studyspot.auth.viewmodel.LoginViewModel
import com.sprinter.studyspot.timer.ui.*
import com.sprinter.studyspot.timer.ui.component.BottomNavBar
import com.sprinter.studyspot.timer.viewmodel.TimerViewModel
import com.sprinter.studyspot.webview.WebViewScreen
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

@Composable
fun AppNavGraph(
    navController: NavHostController
) {
    val context: Context = LocalContext.current

    // 화면에 따라 BottomNavBar 표시 여부 결정
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ""

    val showBottomBar =
        !currentRoute.startsWith("login") &&       // 🔥 로그인에서는 바텀바 숨김
                !currentRoute.startsWith("timerSetting") &&
                !currentRoute.startsWith("timerRunning") &&
                !currentRoute.startsWith("recordDetail")

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(navController = navController, currentRoute = currentRoute)
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = "login",     // 🔥 첫 화면은 로그인
            modifier = Modifier.padding(innerPadding)
        ) {
            // =======================================
            // 🔥 Login Screen (첫 화면)
            // =======================================
            composable("login") {
                val loginViewModel: LoginViewModel = viewModel()

                LoginScreen(
                    context = context,
                    viewModel = loginViewModel,
                    onLoginSuccess = {
                        // 로그인 성공 → TimerScreen으로 이동
                        navController.navigate("timer") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                )
            }

            // =======================================
            // 🔥 Timer 메인 화면
            // =======================================
            composable(
                route = "timer?title={title}&color={color}&hour={hour}&minute={minute}&second={second}",
                arguments = listOf(
                    navArgument("title") { type = NavType.StringType; defaultValue = "기본 타이머" },
                    navArgument("color") { type = NavType.StringType; defaultValue = "0" },
                    navArgument("hour") { type = NavType.IntType; defaultValue = 0 },
                    navArgument("minute") { type = NavType.IntType; defaultValue = 0 },
                    navArgument("second") { type = NavType.IntType; defaultValue = 0 },
                )
            ) { backStackEntry ->

                val timerViewModel: TimerViewModel = viewModel()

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
                    context = context      // 🔥 DataStore 필요
                )
            }

            // =======================================
            // 🔥 타이머 설정 화면
            // =======================================
            composable(
                route = "timerSetting?id={id}&title={title}&color={color}&hour={hour}&minute={minute}&second={second}",
                arguments = listOf(
                    navArgument("id") { type = NavType.StringType; defaultValue = "" },
                    navArgument("title") { type = NavType.StringType; defaultValue = "자바스크립트" },
                    navArgument("color") { type = NavType.StringType; defaultValue = "0" },
                    navArgument("hour") { type = NavType.IntType; defaultValue = 0 },
                    navArgument("minute") { type = NavType.IntType; defaultValue = 0 },
                    navArgument("second") { type = NavType.IntType; defaultValue = 0 },
                )
            ) { backStackEntry ->

                val timerViewModel: TimerViewModel = viewModel()

                val id = backStackEntry.arguments?.getString("id") ?: ""
                val title = backStackEntry.arguments?.getString("title") ?: "자바스크립트"
                val colorValue = backStackEntry.arguments?.getString("color") ?: "0"
                val hour = backStackEntry.arguments?.getInt("hour") ?: 0
                val minute = backStackEntry.arguments?.getInt("minute") ?: 0
                val second = backStackEntry.arguments?.getInt("second") ?: 0

                TimerSettingScreen(
                    navController = navController,
                    timerViewModel = timerViewModel,
                    initialTitle = title,
                    initialHour = hour,
                    initialMinute = minute,
                    initialSecond = second,
                    initialColor = null,  // 필요 시 수정
                    timerId = id.ifEmpty { null }
                )
            }

            // =======================================
            // 🔥 타이머 실행 화면
            // =======================================
            composable(
                route = "timerRunning?title={title}&color={color}&total={total}",
                arguments = listOf(
                    navArgument("title") { type = NavType.StringType },
                    navArgument("color") { type = NavType.StringType },
                    navArgument("total") { type = NavType.LongType }
                )
            ) { backStackEntry ->

                val rawTitle = backStackEntry.arguments?.getString("title") ?: "기본 타이머"
                val title = URLDecoder.decode(rawTitle, StandardCharsets.UTF_8.toString())

                val colorValue = backStackEntry.arguments?.getString("color") ?: "0"
                val total = backStackEntry.arguments?.getLong("total") ?: 0L

                val color = try {
                    if (colorValue == "0") Color(0xFFD9D9D9) else Color(colorValue.toULong())
                } catch (e: Exception) {
                    Color(0xFFD9D9D9)
                }

                TimerRunningScreen(
                    navController = navController,
                    title = title,
                    color = color,
                    totalSeconds = total
                )
            }

            // =======================================
            // 🔥 기록 상세 화면
            // =======================================
            composable(
                route = "recordDetail/{recordId}?title={title}&color={color}",
                arguments = listOf(
                    navArgument("recordId") { type = NavType.StringType },
                    navArgument("title") { type = NavType.StringType; defaultValue = "" },
                    navArgument("color") { type = NavType.StringType; defaultValue = "0" }
                )
            ) { backStackEntry ->

                val timerViewModel: TimerViewModel = viewModel()

                val recordId = backStackEntry.arguments?.getString("recordId") ?: ""
                val rawTitle = backStackEntry.arguments?.getString("title") ?: ""
                val title = URLDecoder.decode(rawTitle, StandardCharsets.UTF_8.toString())

                val rawColor = backStackEntry.arguments?.getString("color") ?: "0"
                val color = try {
                    if (rawColor == "0") Color(0xFFD9D9D9) else Color(rawColor.toULong())
                } catch (e: Exception) {
                    Color(0xFFD9D9D9)
                }

                RecordDetailScreen(
                    navController = navController,
                    recordId = recordId,
                    title = title,
                    color = color,
                    timerViewModel = timerViewModel
                )
            }

            // =======================================
            // 🔥 Webview 탭들
            // =======================================
            composable("home") {
                WebViewScreen(navController = navController, url = "https://studyspot.kr/")
            }

            composable("search") {
                WebViewScreen(navController = navController, url = "https://test.studyspot.kr/ai-search")
            }
        }
    }
}
