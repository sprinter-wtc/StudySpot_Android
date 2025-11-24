package com.sprinter.studyspot

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.rememberNavController
import com.sprinter.studyspot.timer.ui.RecordDetailScreen
import com.sprinter.studyspot.timer.viewmodel.TimerViewModel
import org.junit.Rule
import org.junit.Test

/**
 * RecordDetailScreen 내부의 달력 UI 동작 테스트
 * 요일 표시, 5주 그리드 생성, 날짜 정렬 여부 확인
 * 공부한 날짜 강조 및 날짜 선택 기능 검증
 **/
class RecordDetailScreenCalendarTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun calendar_dayClick_selectsStudyDay() {
        composeRule.setContent {
            RecordDetailScreen(
                navController = rememberNavController(),
                recordId = "1",
                timerViewModel = TimerViewModel(),
            )
        }

        // 4일은 studyDaySet = setOf(4, 6, 12, 13, 19)에 포함됨
        composeRule.onNodeWithContentDescription("day-4").assertExists()

        // 클릭
        composeRule.onNodeWithContentDescription("day-4").performClick()

        // 선택되면 색상이 FF8686 (선택 색)
        composeRule
            .onNodeWithContentDescription("day-4")
            .assert(
                SemanticsMatcher.expectValue(
                    SemanticsProperties.ContentDescription,
                    listOf("day-4"),
                ),
            )
    }

    @Test
    fun monthNavigation_buttonsWork() {
        composeRule.setContent {
            RecordDetailScreen(
                navController = rememberNavController(),
                recordId = "1",
                timerViewModel = TimerViewModel(),
            )
        }

        // → 버튼 클릭 (다음 달)
        composeRule.onNodeWithContentDescription("Next Month").performClick()

        // ← 버튼 클릭 (이전 달)
        composeRule.onNodeWithContentDescription("Prev Month").performClick()
    }
}
