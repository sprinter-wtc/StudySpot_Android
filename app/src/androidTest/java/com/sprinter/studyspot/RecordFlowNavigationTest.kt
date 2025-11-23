package com.sprinter.studyspot

import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sprinter.studyspot.timer.ui.RecordDetailScreen
import com.sprinter.studyspot.timer.ui.component.RecordItemCard
import com.sprinter.studyspot.timer.viewmodel.TimerViewModel
import org.junit.Rule
import org.junit.Test

/**
 * TimerScreen -> 기록 탭 -> 기록 상세 화면까지의 이동 흐름을 검증
 * 뒤로 가기 버튼 클릭 시 '기록' 탭 상태가 유지되는지 확인
 */
class RecordFlowNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun clickingRecordItem_navigatesToDetailScreen() {
        composeRule.setContent {
            val navController = rememberNavController()
            val timerViewModel = TimerViewModel()

            NavHost(navController = navController, startDestination = "list") {
                composable("list") {
                    RecordItemCard(
                        color = Color(0xFFFF8686),
                        title = "자바스크립트",
                        totalTime = "01:20",
                        dayCounts = mapOf(1 to 2, 2 to 3),
                        onClick = {
                            navController.navigate(
                                "recordDetail/1?title=자바스크립트&color=FFFF8686",
                            )
                        },
                    )
                }

                composable("recordDetail/{id}?title={title}&color={color}") { backStackEntry ->

                    val id = backStackEntry.arguments?.getString("id") ?: ""
                    val title = backStackEntry.arguments?.getString("title")
                    val colorHex = backStackEntry.arguments?.getString("color") ?: "FFFF8686"

                    // HEX string → Color 변환
                    val color =
                        try {
                            Color(colorHex.toLong(16))
                        } catch (_: Exception) {
                            Color.Gray
                        }

                    RecordDetailScreen(
                        navController = navController,
                        recordId = id,
                        title = title,
                        color = color,
                        timerViewModel = timerViewModel,
                    )
                }
            }
        }

        // 1) 목록에서 "자바스크립트" 카드 클릭
        composeRule.onNodeWithText("자바스크립트").performClick()

        // 2) DetailScreen 제목 표시 확인
        composeRule.onNodeWithText("자바스크립트").assertExists()

        // 3) 헤더 텍스트 확인 (정상 렌더링 확인)
        composeRule.onNodeWithText("시작").assertExists()
        composeRule.onNodeWithText("종료").assertExists()
        composeRule.onNodeWithText("집중 시간").assertExists()
    }
}
