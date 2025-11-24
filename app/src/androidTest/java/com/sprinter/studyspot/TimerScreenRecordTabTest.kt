package com.sprinter.studyspot.timer.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.rememberNavController
import com.sprinter.studyspot.timer.viewmodel.TimerViewModel
import org.junit.Rule
import org.junit.Test

/**
 * TimerScreen에서 기록 탭 UI 렌더링을 테스트
 * RecordItemCard 목록이 정상적으로 표시되는지 확인
 */
class TimerScreenRecordTabTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun 기록탭_선택시_기록리스트가_표시된다() {
        composeRule.setContent {
            val viewModel = TimerViewModel()
            TimerScreen(
                navController = rememberNavController(),
                timerViewModel = viewModel,
            )
        }

        // when: 탭 바에서 "기록" 탭 클릭
        composeRule.onNodeWithText("기록").performClick()

        // then: Dummy 기록 데이터 중 하나의 제목이 화면에 표시되어야 한다.
        // 🔹 TimerViewModelTest 에서 getRecordById("1") 의 title 이 "자바스크립트" 였으니까 그걸 기준으로 검증
        composeRule
            .onNodeWithText("자바스크립트")
            .assertExists("기록 탭 선택 후 '자바스크립트' 기록 카드가 표시되지 않았습니다.")
    }
}
