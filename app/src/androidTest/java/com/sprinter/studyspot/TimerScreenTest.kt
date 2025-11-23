package com.sprinter.studyspot.timer.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.rememberNavController
import com.sprinter.studyspot.timer.viewmodel.TimerViewModel
import org.junit.Rule
import org.junit.Test

/**
 * TimerScreen 기본 UI 렌더링 테스트
 * 전체 시간, 원형 그래프, 탭 UI, 타이머 리스트 표시 확인
 */
class TimerScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun 기록탭_선택시_RecordItemCard_표시된다() {
        // 더미 ViewModel 준비
        val viewModel =
            TimerViewModel().apply {
                // 기록이 존재하도록 더미 데이터 추가
                addRecordForTest(
                    title = "자바스크립트",
                    color = Color(0xFFFF8686),
                    totalTime = "01:20",
                    dayCounts = mapOf(1 to 2, 3 to 4),
                )
            }

        composeTestRule.setContent {
            TimerScreen(
                navController = rememberNavController(),
                timerViewModel = viewModel,
            )
        }

        // 탭 바에서 "기록" 클릭
        composeTestRule
            .onNode(
                hasText("기록") and hasClickAction(),
            ).performClick()

        // RecordItemCard 표시 여부 확인
        composeTestRule
            .onNodeWithTag("record_card")
            .assertExists("RecordItemCard가 표시되지 않았습니다.")
    }
}
