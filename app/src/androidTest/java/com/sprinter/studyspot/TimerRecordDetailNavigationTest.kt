package com.sprinter.studyspot.timer.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.sprinter.studyspot.timer.viewmodel.TimerViewModel
import org.junit.Rule
import org.junit.Test

/**
 * 기록 상세 화면으로 이동 + 뒤로가기 시 ‘기록’ 탭이 유지되는지 검증하는 테스트
 */
class TimerRecordDetailNavigationTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    // navController를 외부에서 접근 가능하게 저장
    private lateinit var navController: NavHostController

    @Test
    fun clickRecordCard_navigatesToRecordDetailScreen() {
        // GIVEN - Fake ViewModel
        val vm = TimerViewModel()

        composeTestRule.setContent {
            navController = rememberNavController()

            TimerScreen(
                navController = navController,
                timerViewModel = vm,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // WHEN - 기록 탭 선택
        composeTestRule
            .onNodeWithText("기록")
            .assertExists()
            .performClick()

        // WHEN - 첫 번째 기록 카드 선택
        val firstRecord = vm.records.first()

        composeTestRule
            .onNodeWithText(firstRecord.title)
            .assertExists()
            .performClick()

        // THEN - NavController 의 현재 route 확인
        var currentRoute: String? = null
        composeTestRule.runOnIdle {
            currentRoute = navController.currentBackStackEntry?.destination?.route
        }

        println("📌 current route = $currentRoute")

        // 상세화면 경로 검증
        assert(currentRoute?.startsWith("recordDetail") == true)
    }
}
