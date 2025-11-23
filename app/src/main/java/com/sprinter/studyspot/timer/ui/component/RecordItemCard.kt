package com.sprinter.studyspot.timer.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RecordItemCard(
    color: Color = Color(0xFF8BC34A), // 타이머 색상 (왼쪽 원)
    title: String,
    totalTime: String,
    dayCounts: Map<Int, Int>, // 요일별 학습 횟수
    onClick: (() -> Unit)? = null,
) {
    // 최대 횟수 대비 비율 계산
    val maxCount = (dayCounts.values.maxOrNull() ?: 1).coerceAtLeast(1)

    // ✅ 잔디 색상 팔레트 (GitHub 느낌)
    val grassPalette =
        listOf(
            Color(0xFFE8F5E9), // 연한 녹색
            Color(0xFFC8E6C9),
            Color(0xFF81C784),
            Color(0xFF388E3C), // 진한 녹색
        )

    // ✅ 반응형 기기 크기 계산
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val screenHeight = configuration.screenHeightDp.dp

    // 화면 비율 기반으로 크기 조정
    val cardPadding = (screenWidth.value * 0.04f).dp.coerceIn(12.dp, 24.dp)
    val boxHeight = (screenHeight.value * 0.085f).dp.coerceAtLeast(60.dp)
    val boxPadding = (screenWidth.value * 0.04f).dp.coerceIn(12.dp, 24.dp)

    Surface(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
                .testTag("record_card")
                .clickable(enabled = onClick != null) { onClick?.invoke() },
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF5F5F5),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(cardPadding),
        ) {
            // ✅ 왼쪽: 타이틀 + 요일
            Column(
                modifier = Modifier.align(Alignment.CenterStart),
            ) {
                // 상단 타이틀
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // 🔹 타이머별 고유 색상 원
                    Box(
                        modifier =
                            Modifier
                                .size(26.dp)
                                .background(color = color, shape = RoundedCornerShape(50)),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 하단: 요일별 "잔디" 표시 (녹색 팔레트 기반)
                val days = listOf("월", "화", "수", "목", "금", "토", "일")

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    days.forEachIndexed { index, day ->
                        val count = dayCounts[index + 1] ?: 0
                        val ratio = count.toFloat() / maxCount.toFloat()
                        val colorIndex =
                            when {
                                ratio == 0f -> -1
                                ratio < 0.25f -> 0
                                ratio < 0.5f -> 1
                                ratio < 0.75f -> 2
                                else -> 3
                            }

                        val grassColor =
                            if (colorIndex == -1) Color(0xFFE0E0E0) else grassPalette[colorIndex]

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier =
                                    Modifier
                                        .size(26.dp)
                                        .background(
                                            color = grassColor,
                                            shape = RoundedCornerShape(8.dp),
                                        ),
                                contentAlignment = Alignment.Center,
                            ) {}
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = day,
                                fontSize = 12.sp,
                                color = if (count > 0) Color.Black else Color.Gray,
                            )
                        }
                    }
                }
            }

            // ✅ 오른쪽: 중앙 정렬된 타이머 박스 (반응형)
            Box(
                modifier =
                    Modifier
                        .align(Alignment.CenterEnd)
                        .height(boxHeight)
                        .background(Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
                        .padding(horizontal = boxPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = totalTime,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RecordItemCardPreview() {
    MaterialTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            RecordItemCard(
                color = Color(0xFFFFFFFF), // 타이머 색상
                title = "전체 시간",
                totalTime = "00:45",
                dayCounts = mapOf(2 to 1, 3 to 3, 4 to 5),
            )
            Spacer(modifier = Modifier.height(9.dp))
            RecordItemCard(
                color = Color(0xFFFF8686),
                title = "자바스크립트",
                totalTime = "00:45",
                dayCounts = mapOf(1 to 2, 2 to 5, 3 to 6),
            )
            Spacer(modifier = Modifier.height(9.dp))
            RecordItemCard(
                color = Color(0xFFFFDB86),
                title = "파이썬",
                totalTime = "00:45",
                dayCounts = mapOf(1 to 1, 3 to 1, 4 to 1),
            )
        }
    }
}
