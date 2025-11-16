package com.sprinter.studyspot.timer.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.sprinter.studyspot.timer.ui.TimerSettingScreen
import com.sprinter.studyspot.timer.viewmodel.TimerViewModel
import org.junit.Rule
import org.junit.Test

/**
 * TimerSettingScreen의 입력 동작을 테스트
 * 타이틀 입력, 시간 선택, 색상 선택, 저장/수정 기능 검증
 */
class TimerSettingScreenInputTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun timerSetting_hoursInputWorks() {

        composeRule.setContent {
            val vm = TimerViewModel()

            TimerSettingScreen(
                navController = null,
                timerViewModel = vm,       // ✅ 필수 파라미터 추가
                initialTitle = "테스트",
                initialHour = 0,
                initialMinute = 0,
                initialSecond = 0
            )
        }

        composeRule.onNodeWithText("시간").performClick()
    }
}
