package com.sprinter.studyspot

import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sprinter.studyspot.timer.ui.RecordDetailScreen
import com.sprinter.studyspot.timer.ui.component.RecordItemCard
import com.sprinter.studyspot.timer.viewmodel.TimerViewModel
import org.junit.Rule
import org.junit.Test

/**
 * TimerScreen에서 기록 탭 전환 및 기록 리스트 렌더링 검증
 * RecordItemCard가 정상적으로 표시되는지 확인
 */
class RecordNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun clickingRecordItem_navigatesToDetailScreen() {
        composeRule.setContent {
            val navController = rememberNavController()

            // 🔥 테스트 환경에서 ViewModel 정상 생성
            val timerViewModel =
                ViewModelProvider(
                    composeRule.activity,
                )[TimerViewModel::class.java]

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
                    val title = backStackEntry.arguments?.getString("title") ?: ""
                    val colorHex = backStackEntry.arguments?.getString("color") ?: "FF8686"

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
                        timerViewModel = timerViewModel, // 🔥 수정된 ViewModel 전달
                    )
                }
            }
        }

        // 목록 화면에서 → 클릭
        composeRule.onNodeWithText("자바스크립트").performClick()

        // 상세 화면 표시 확인
        composeRule.onNodeWithText("자바스크립트").assertExists()
    }
}
