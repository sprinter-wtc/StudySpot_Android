package com.sprinter.studyspot.timer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.sprinter.studyspot.R
import kotlinx.coroutines.delay

@Composable
fun TimerRunningScreen(
    navController: NavController,
    color: Color,
    title: String,
    totalSeconds: Long,
) {
    // 🔹 상태 변수들
    var elapsed by remember { mutableStateOf(0L) } // 경과 시간
    var isRunning by remember { mutableStateOf(true) } // 타이머 동작 여부

    // 🔹 남은시간 / 집중시간 계산
    val remainingSeconds = (totalSeconds - elapsed).coerceAtLeast(0L)
    val focusSeconds = totalSeconds - remainingSeconds

    // ⏰ 시/분/초 포맷
    val timeText =
        String.format(
            "%02d:%02d:%02d",
            remainingSeconds / 3600,
            (remainingSeconds % 3600) / 60,
            remainingSeconds % 60,
        )
    val focusTimeText =
        String.format(
            "%02d:%02d:%02d",
            focusSeconds / 3600,
            (focusSeconds % 3600) / 60,
            focusSeconds % 60,
        )

    // ⏱ 타이머 동작 제어
    LaunchedEffect(isRunning) {
        while (isRunning && elapsed < totalSeconds) {
            delay(1000)
            elapsed++
        }
    }

    // 🔹 타이머가 끝난 상태 감지
    val isFinished = elapsed >= totalSeconds

    Surface(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Color.White),
        color = Color.White,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // 🔹 상단 바
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_left_arrow),
                    contentDescription = "뒤로가기",
                    modifier =
                        Modifier
                            .size(28.dp)
                            .clickable { navController.popBackStack() },
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 🔹 타이머명 + 색상 표시
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(16.dp)
                            .background(color = color, shape = RoundedCornerShape(50)),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 🔹 원형 타이머 색상
            val progressColor =
                when {
                    isFinished -> Color(0xFF6D6D6D) // 완료 시 회색 고정
                    isRunning -> color
                    else -> Color(0xFF6D6D6D)
                }

            Box(
                modifier =
                    Modifier
                        .size(220.dp)
                        .aspectRatio(1f)
                        .background(Color(0xFFEAEAEA), RoundedCornerShape(999.dp)),
                contentAlignment = Alignment.Center,
            ) {
                TimerProgress(
                    totalSeconds = totalSeconds,
                    elapsedSeconds = elapsed,
                    modifier = Modifier.fillMaxSize(),
                    progressColor = progressColor,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 🔹 상태별 멘트 변경
            val motivationText =
                when {
                    isFinished -> "🎉🎊축하합니다!🎊🎉\n목표를 완수했어요~!"
                    isRunning -> "👀 원하는 목표 만큼 공부해 보세요!\n화이팅~!"
                    else -> "👀 조금만 쉬었다 갈까요?\n준비가 다 되면 알려주세요!"
                }

            Text(
                motivationText,
                textAlign = TextAlign.Center,
                color = if (isFinished) Color(0xFF4CAF50) else Color.Gray, // 완료 시 초록색 느낌
                fontWeight = if (isFinished) FontWeight.Bold else FontWeight.Normal,
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 🔹 남은 시간 / 집중 시간
            Text("남은 시간", fontSize = 14.sp, color = Color.Gray)
            Text(timeText, fontSize = 40.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(16.dp))
            Text("집중 시간", fontSize = 14.sp, color = Color.Gray)
            Text(focusTimeText, fontSize = 24.sp, fontWeight = FontWeight.Medium)

            Spacer(modifier = Modifier.height(32.dp))

            // 🔹 버튼 2개
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(
                    onClick = {
                        if (isFinished) {
                            // ✅ 완료된 상태일 때 -> 타이머 목록 화면으로 이동
                            navController.navigate("timer") {
                                popUpTo("timer") { inclusive = true }
                            }
                        } else {
                            // ⏸ 일시정지 / ▶ 재시작 토글
                            isRunning = !isRunning
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF0F0F0)),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        when {
                            isFinished -> "✅ 완료됨"
                            isRunning -> "⏸ 일시 정지"
                            else -> "▶ 실행"
                        },
                        color = Color.Black,
                    )
                }

                Button(
                    onClick = {
                        // 🔄 초기화
                        elapsed = 0L
                        isRunning = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF0F0F0)),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text("🔄 초기화", color = Color.Black)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TimerRunningPreview() {
    TimerRunningScreen(
        navController = rememberNavController(),
        color = Color(0xFFFF8686),
        title = "자바스크립트",
        totalSeconds = 60 * 60L,
    )
}
