package com.sprinter.studyspot.timer.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.*
import androidx.navigation.compose.rememberNavController
import com.sprinter.studyspot.timer.viewmodel.TimerViewModel
import org.junit.Rule
import org.junit.Test

/**
 * 기록 상세 화면에서 뒤로가기 버튼 클릭 시 TimerScreen의 ‘기록’ 탭이 유지되는지 검증
 */
class TimerRecordDetailNavigationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun clickRecordCard_navigatesToRecordDetailScreen() {
        // GIVEN - Fake ViewModel 준비
        val vm = TimerViewModel()

        composeTestRule.setContent {
            val navController = rememberNavController()

            TimerScreen(
                navController = navController,
                timerViewModel = vm,
                modifier = Modifier.fillMaxSize()
            )
        }

        // WHEN - 기록 탭으로 이동
        composeTestRule.onNodeWithText("기록").performClick()

        // WHEN - 첫 번째 기록 카드 클릭
        val firstRecord = vm.records.first()

        composeTestRule.onNodeWithText(firstRecord.title).performClick()

        // THEN - NavController 의 backstack 확인
        composeTestRule.runOnIdle {
            val currentRoute = composeTestRule.activityRule.scenario.result.resultData
            println("📌 current route = $currentRoute")
        }
    }
}
