package com.sprinter.studyspot.timer.ui

import android.R.attr.firstDayOfWeek
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.sprinter.studyspot.R
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun RecordDetailScreen(
    navController: NavController,
    recordId: String
) {
    val isPreview = LocalInspectionMode.current
    val monthState = remember { if (isPreview) null else mutableStateOf(YearMonth.now()) }
    val monthTitle = monthState?.value?.monthValue?.let { "${it}월" } ?: "11월"

    val runtimeStudyDates = listOf(
        LocalDate.of(2025, 11, 4),
        LocalDate.of(2025, 11, 6),
        LocalDate.of(2025, 11, 12),
        LocalDate.of(2025, 11, 13),
        LocalDate.of(2025, 11, 19)
    )

// ✅ 달력 계산 (recomposition 시 불필요 연산 방지)
    val isPreviewMode = LocalInspectionMode.current

    val ym = remember(monthState?.value) {
        monthState?.value ?: YearMonth.now()
    }

    val daysInMonth = remember(ym) { ym.lengthOfMonth() }

    val firstDayOfWeek = remember(ym) {
        (ym.atDay(1).dayOfWeek.value + 6) % 7 // 월요일=0, 일요일=6
    }

    val studyDaySet = remember(ym) {
        if (isPreviewMode) setOf(4, 6, 12, 13, 19)
        else runtimeStudyDates
            .filter { it.year == ym.year && it.monthValue == ym.monthValue }
            .map { it.dayOfMonth }
            .toSet()
    }

    val gridCells = remember(ym, firstDayOfWeek) {
        buildList<Int?> {
            repeat(firstDayOfWeek) { add(null) }
            for (d in 1..daysInMonth) add(d)
            while (size < 35) add(null)
        }
    }

    var selectedDay by remember {
        mutableStateOf(if (isPreview) 12 else null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // ⬅️ 뒤로가기 버튼
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = { if (!isPreview) navController.popBackStack() },
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_left_arrow),
                    contentDescription = "Back",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(21.dp))

        // 🔹 상단 이름 섹션
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_left_triangle),
                contentDescription = "Prev Month",
                tint = Color.Unspecified,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(38.dp))
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE57373))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = "자바스크립트", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(12.dp))
            Icon(
                painter = painterResource(id = R.drawable.ic_trashcan),
                contentDescription = "Delete",
                tint = Color.Unspecified,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(38.dp))
            Icon(
                painter = painterResource(id = R.drawable.ic_right_triangle),
                contentDescription = "Next Month",
                tint = Color.Unspecified,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(21.dp))

        // ✅ 달력 영역
        Box(
            modifier = Modifier
                .width(363.dp)
                .height(402.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFFF3F3F3))
                .align(Alignment.CenterHorizontally)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(66.dp))

                // 🔹 월 변경 헤더
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        monthState?.let { it.value = it.value.minusMonths(1) }
                    }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_left_triangle),
                            contentDescription = "Prev Month",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(38.dp))
                    Text(text = monthTitle, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(38.dp))

                    IconButton(onClick = {
                        monthState?.let { it.value = it.value.plusMonths(1) }
                    }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_right_triangle),
                            contentDescription = "Next Month",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 🔹 요일 헤더
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 49.dp),
                    horizontalArrangement = Arrangement.spacedBy(30.dp)
                ) {
                    listOf("월", "화", "수", "목", "금", "토", "일").forEach {
                        Text(
                            text = it,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 🔹 달력 (5행)
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 6.dp, bottom = 4.dp)
                ) {
                    gridCells.chunked(7).forEach { week ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            week.forEach { dayOrNull ->
                                val isStudy = dayOrNull != null && studyDaySet.contains(dayOrNull)
                                val isSelected = selectedDay == dayOrNull
                                val color = when {
                                    dayOrNull == null -> Color(0xFFE0E0E0)
                                    isSelected -> Color(0xFFFF8686)
                                    isStudy -> Color(0xFFB3E5C2)
                                    else -> Color(0xFFE0E0E0)
                                }

                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(color)
                                        .clickable(enabled = isStudy) {
                                            selectedDay = dayOrNull
                                        }
                                )
                            }
                        }
                    }
                }
            }
        }

        // ✅ 선택된 날짜의 타이머 정보
        selectedDay?.let {
            Spacer(modifier = Modifier.height(20.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                // 🔹 "총 집중 시간"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 49.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text("총 집중 시간", fontSize = 15.sp, color = Color.Gray)
                }

                // 🔹 색상 + 타이머명 + 총 시간
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(33.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE57373))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("자바스크립트", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Text(
                        "00:20:00",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Normal,
                        modifier = Modifier.padding(end = 18.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Divider(thickness = 1.dp, color = Color(0xFFDDDDDD))
                Spacer(modifier = Modifier.height(8.dp))

                // 🔹 헤더 (정렬 간격 반영 + 고정 폭)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 46.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "시작",
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Gray,
                        fontSize = 15.sp,
                        modifier = Modifier.width(90.dp)
                    )
                    Text(
                        "종료",
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Gray,
                        fontSize = 15.sp,
                        modifier = Modifier.width(90.dp)
                    )
                    Text(
                        "집중 시간",
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Gray,
                        fontSize = 15.sp,
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

// 🔹 데이터 행 (고정 폭 + 수평 정렬)
                val focusList = listOf(
                    Triple("13:00:00 ~", "13:10:00", "00:10:00"),
                    Triple("14:00:00 ~", "14:10:00", "00:10:00")
                )

                focusList.forEach { (start, end, duration) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 46.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = start,
                            fontSize = 16.sp,
                            modifier = Modifier.width(90.dp)
                        )
                        Text(
                            text = end,
                            fontSize = 16.sp,
                            modifier = Modifier.width(90.dp)
                        )
                        Text(
                            text = duration,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun PreviewRecordDetailScreen() {
    val navController = rememberNavController()
    RecordDetailScreen(navController = navController, recordId = "1")
}
