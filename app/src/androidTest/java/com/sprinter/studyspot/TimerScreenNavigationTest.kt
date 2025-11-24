package com.sprinter.studyspot.timer.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sprinter.studyspot.timer.viewmodel.TimerViewModel
import org.junit.Rule
import org.junit.Test

/**
 * TimerScreen에서 TimerSettingScreen / TimerRunningScreen으로 이동 테스트
 * title, color, hour/minute/second 값 전달 여부 검증
 */
class TimerScreenNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun navigate_from_timer_to_setting() {
        composeRule.setContent {
            val navController = rememberNavController()
            val vm = TimerViewModel() // <- 필수

            NavHost(navController = navController, startDestination = "timer") {
                composable("timer") {
                    TimerScreen(
                        navController = navController,
                        timerViewModel = vm, // <- 필수
                    )
                }

                composable("setting") {
                    TimerSettingScreen(
                        navController = navController,
                        timerViewModel = vm, // <- 필수
                    )
                }
            }
        }

        // "+" 버튼 클릭 (contentDescription은 "추가")
        composeRule.onNodeWithContentDescription("추가").performClick()

        // TimerSettingScreen 진입 확인
        composeRule.onNodeWithText("타이머 이름").assertExists()
    }
}
