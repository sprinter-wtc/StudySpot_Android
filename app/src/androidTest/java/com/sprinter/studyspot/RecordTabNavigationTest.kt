package com.sprinter.studyspot.record.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.rememberNavController
import com.sprinter.studyspot.timer.ui.TimerScreen
import com.sprinter.studyspot.timer.viewmodel.TimerViewModel
import org.junit.Rule
import org.junit.Test

class RecordTabNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun 기록탭_클릭시_기록화면으로_전환된다() {
        composeRule.setContent {
            val navController = rememberNavController()
            val viewModel = TimerViewModel()

            TimerScreen(
                navController = navController,
                timerViewModel = viewModel,
            )
        }

        // 기록 탭 클릭
        composeRule
            .onNodeWithText("기록")
            .assertExists()
            .performClick()

        // "총 집중 시간"이 기록 화면에 존재하는지 확인
        composeRule
            .onNodeWithText("총 집중 시간")
            .assertExists()
    }

    @Test
    fun 기록탭_클릭하면_기록카드들이_표시된다() {
        composeRule.setContent {
            val navController = rememberNavController()
            val viewModel = TimerViewModel()

            // 더미 기록 추가
            viewModel.addRecordForTest(
                title = "테스트 기록",
                color = androidx.compose.ui.graphics.Color.Red,
                totalTime = "00:20:00",
                dayCounts = mapOf(1 to 1),
            )

            TimerScreen(
                navController = navController,
                timerViewModel = viewModel,
            )
        }

        // 기록 탭 클릭
        composeRule
            .onNodeWithText("기록")
            .performClick()

        val nodes =
            composeRule
                .onAllNodes(hasTestTag("record_card"))
                .fetchSemanticsNodes()

        assert(nodes.isNotEmpty())
    }
}
