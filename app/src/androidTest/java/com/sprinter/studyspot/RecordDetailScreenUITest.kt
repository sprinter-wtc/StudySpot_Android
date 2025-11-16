package com.sprinter.studyspot

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.rememberNavController
import com.sprinter.studyspot.timer.ui.RecordDetailScreen
import com.sprinter.studyspot.timer.viewmodel.TimerViewModel
import org.junit.Rule
import org.junit.Test

/**
 * RecordDetailScreen의 전체 UI 구성 요소가 정상 렌더링되는지 확인
 * 제목, 색상 배지, 달력 UI, 월 이동 버튼, 일별 기록 리스트 등의 UI 체크
 */
class RecordDetailScreenUITest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun recordDetailScreen_displaysTitleAndHeaders() {
        // 🔸 테스트용 ViewModel (records 더미 데이터 포함)
        val timerViewModel = TimerViewModel()

        composeRule.setContent {
            val navController = rememberNavController()

            RecordDetailScreen(
                navController = navController,
                recordId = "1",          // TimerViewModel의 records에서 id = "1" → "자바스크립트"
                title = null,            // title은 ViewModel 데이터 사용
                color = null,            // color도 ViewModel 데이터 사용
                timerViewModel = timerViewModel
            )
        }

        // 🔹 제목이 잘 보이는지
        composeRule.onNodeWithText("자바스크립트").assertExists()

        // 🔹 헤더 텍스트가 잘 렌더링되는지
        composeRule.onNodeWithText("시작").assertExists()
        composeRule.onNodeWithText("종료").assertExists()
        composeRule.onNodeWithText("집중 시간").assertExists()
    }

    @Test
    fun backButton_isClickable() {
        composeRule.setContent {
            val navController = rememberNavController()
            val timerViewModel = TimerViewModel()

            RecordDetailScreen(
                navController = navController,
                recordId = "1",
                title = null,
                color = null,
                timerViewModel = timerViewModel
            )
        }

        composeRule
            .onNodeWithContentDescription("Back")
            .assertExists()
            .performClick()
    }

}