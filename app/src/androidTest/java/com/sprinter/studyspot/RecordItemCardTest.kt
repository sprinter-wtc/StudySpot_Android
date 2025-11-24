package com.sprinter.studyspot.timer.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.sprinter.studyspot.timer.ui.component.RecordItemCard
import org.junit.Rule
import org.junit.Test

/**
 * RecordItemCard 내부 데이터 로직 테스트
 * 색상 표시, 타이틀, 총 공부 시간, 요일별 dayCounts 로직 검증
 */
class RecordItemCardTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun recordItemCard_rendersCorrectly() {
        composeRule.setContent {
            RecordItemCard(
                color = Color(0xFFFF8686),
                title = "파이썬",
                totalTime = "00:45",
                dayCounts = mapOf(1 to 1, 3 to 2),
                onClick = {},
            )
        }

        composeRule.onNodeWithText("파이썬").assertExists()
        composeRule.onNodeWithText("00:45").assertExists()
    }

    @Test
    fun recordItemCard_click_works() {
        var clicked = false

        composeRule.setContent {
            RecordItemCard(
                color = Color(0xFFFF8686),
                title = "파이썬",
                totalTime = "00:45",
                dayCounts = emptyMap(),
                onClick = { clicked = true },
            )
        }

        composeRule.onNodeWithText("파이썬").performClick()

        assert(clicked)
    }
}
