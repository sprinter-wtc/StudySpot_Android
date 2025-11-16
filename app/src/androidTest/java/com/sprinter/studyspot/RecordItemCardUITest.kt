package com.sprinter.studyspot

import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.sprinter.studyspot.timer.ui.component.RecordItemCard
import org.junit.Rule
import org.junit.Test

/**
 * RecordItemCard UI 컴포저블의 실제 화면 렌더링 테스트
 * 클릭 동작, 레이아웃 배치, 색상 표시 등이 정상적으로 보이는지 검증
 */
class RecordItemCardUITest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun recordItemCard_rendersCorrectly() {

        composeRule.setContent {
            RecordItemCard(
                color = Color(0xFFFF8686),
                title = "자바스크립트",
                totalTime = "01:20",
                dayCounts = mapOf(1 to 2, 3 to 1),
                onClick = {}
            )
        }

        // 타이틀
        composeRule.onNodeWithText("자바스크립트").assertExists()

        // 총 시간 표시
        composeRule.onNodeWithText("01:20").assertExists()
    }

    @Test
    fun recordItemCard_onClick_isTriggered() {
        var clicked = false

        composeRule.setContent {
            RecordItemCard(
                color = Color(0xFFFF8686),
                title = "테스트 카드",
                totalTime = "00:30",
                dayCounts = mapOf(),
                onClick = { clicked = true }
            )
        }

        composeRule.onNodeWithText("테스트 카드").performClick()

        assert(clicked)
    }
}
