package com.sprinter.studyspot.timer.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation.compose.rememberNavController
import com.sprinter.studyspot.timer.viewmodel.TimerViewModel
import org.junit.Rule
import org.junit.Test

/**
 * TimerRunningScreen의 기본 UI 요소 테스트
 * 남은 시간 표시, 일시정지/재생 버튼, 종료 버튼 UI 확인
 */
class TimerRunningScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun 타이머실행화면_UI가_정상_렌더링된다() {
        composeRule.setContent {
            val navController = rememberNavController()
            val viewModel = TimerViewModel()

            TimerRunningScreen(
                navController = navController,
                color = Color(0xFFFF8686),
                title = "공부",
                totalSeconds = 600, // 10분
            )
        }

        // 남은 시간 텍스트 확인
        composeRule.onNodeWithText("남은시간").assertExists()

        // 재생/일시정지 버튼 존재 확인
        composeRule
            .onNode(
                hasContentDescription("pause_button")
                    .or(hasContentDescription("play_button")),
            ).assertExists()

        // 종료 버튼 존재 확인
        composeRule
            .onNode(hasContentDescription("stop_button"))
            .assertExists()
    }
}
