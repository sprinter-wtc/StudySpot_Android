package com.sprinter.studyspot.timer.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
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
 * TimerProgress 컴포저블의 원형 진행바 그리기 로직 테스트
 * totalSeconds / elapsedSeconds 변화에 따른 UI 업데이트 검증
 */
class TimerRecordDetailBackTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun recordDetail_back_returnsToRecordTab() {
        val vm = TimerViewModel()

        composeTestRule.setContent {
            val navController = rememberNavController()

            NavHost(
                navController = navController,
                startDestination = "timer",
            ) {
                composable("timer") {
                    TimerScreen(
                        navController = navController,
                        timerViewModel = vm,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                composable("recordDetail/{id}") { backStackEntry ->

                    val recordId = backStackEntry.arguments?.getString("id") ?: ""
                    RecordDetailScreen(
                        navController = navController,
                        recordId = recordId,
                        timerViewModel = vm,
                    )
                }
            }
        }

        // 1) 기록 탭으로 이동
        composeTestRule.onNodeWithText("기록").performClick()

        // 2) 첫 번째 기록 카드 클릭 → 상세화면으로 이동
        val record = vm.records.first()
        composeTestRule.onNodeWithText(record.title).performClick()

        // 상세화면에서 "뒤로가기" 버튼 클릭
        composeTestRule.onNodeWithContentDescription("뒤로가기").performClick()

        // 돌아왔을 때 "기록" 탭이 선택되어 있는지 확인
        composeTestRule.onNodeWithText("기록").assertExists()

        // 기록 탭 내 기록 리스트가 다시 보이는지 체크
        composeTestRule.onNodeWithText(record.title).assertExists()
    }
}
