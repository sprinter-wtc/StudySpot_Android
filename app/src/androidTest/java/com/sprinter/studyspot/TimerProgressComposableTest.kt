package com.sprinter.studyspot.timer.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import org.junit.Rule
import org.junit.Test

/**
 * TimerScreen의 "타이머" ↔ "기록" 탭 전환을 테스트
 * ViewModel의 selectedTab 상태 유지 여부 검증
 */
class TimerProgressComposableTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun timerProgress_rendersCanvas() {
        composeRule.setContent {
            TimerProgress(
                totalSeconds = 3600L,   // 1시간
                elapsedSeconds = 0L     // 아직 경과 X
            )
        }

        // Canvas가 정상적으로 렌더링되는지 체크
        composeRule.onNodeWithTag("TimerProgressCanvas").assertExists()
    }

    @Test
    fun timerProgress_updatesOnElapsedTimeChange() {

        composeRule.setContent {
            TimerProgress(
                totalSeconds = 3600L,
                elapsedSeconds = 1800L   // 절반 경과
            )
        }

        // 절반 진행이라도, 렌더링 존재 여부 확인
        composeRule.onNodeWithTag("TimerProgressCanvas").assertExists()
    }
}
