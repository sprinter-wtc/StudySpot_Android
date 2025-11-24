package com.sprinter.studyspot.timer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.sprinter.studyspot.R
import com.sprinter.studyspot.timer.viewmodel.TimerViewModel
import java.time.YearMonth

@Composable
fun RecordDetailScreen(
    navController: NavController,
    recordId: String,
    title: String? = null,
    color: Color? = null,
    timerViewModel: TimerViewModel,
) {
    val record = timerViewModel.getRecordById(recordId)
    val recordTitle = record?.title ?: title ?: "기록 상세"

    val recordColor: Color =
        when (val c = record?.color) {
            is Color -> c
            is Int -> Color(c)
            else -> color ?: Color(0xFFD9D9D9)
        }

    val monthState = remember { mutableStateOf(YearMonth.now()) }
    val monthTitle = "${monthState.value.monthValue}월"
    val ym = monthState.value
    val daysInMonth = ym.lengthOfMonth()
    val firstDay = (ym.atDay(1).dayOfWeek.value + 6) % 7

    val combinedDayCounts: Map<Int, Int> =
        if (recordId == "0") {
            timerViewModel.records
                .filter { it.id != "0" }
                .flatMap { it.dayCounts.entries }
                .groupBy { it.key }
                .mapValues { it.value.sumOf { pair -> pair.value } }
        } else {
            record?.dayCounts ?: emptyMap()
        }

    val studyDaySet = combinedDayCounts.keys

    val gridCells =
        remember(ym) {
            buildList<Int?> {
                repeat(firstDay) { add(null) }
                for (d in 1..daysInMonth) add(d)
                while (size < 35) add(null)
            }
        }

    var selectedDay by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(horizontal = 20.dp),
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_left_arrow),
                    contentDescription = null,
                    tint = Color.Unspecified,
                )
            }
        }

        Spacer(modifier = Modifier.height(21.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 🔙 이전 기록으로 이동
            IconButton(
                onClick = {
                    val prevId = timerViewModel.getPrevRecordId(recordId)
                    if (prevId != null) {
                        // title / color는 생략해도 ViewModel에서 다시 가져오니까 OK
                        navController.navigate("recordDetail/$prevId")
                    }
                },
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_left_triangle),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = Color.Unspecified,
                )
            }
            Spacer(modifier = Modifier.width(38.dp))

            Box(
                modifier =
                    Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(recordColor)
                        .then(
                            if (recordId == "0" || recordColor == Color.White) {
                                Modifier.border(
                                    width = 2.dp,
                                    color = Color.LightGray,
                                    shape = CircleShape,
                                )
                            } else {
                                Modifier
                            },
                        ),
            )

            Spacer(modifier = Modifier.width(12.dp))
            Text(recordTitle, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(12.dp))

            Icon(
                painter = painterResource(id = R.drawable.ic_trashcan),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = Color.Unspecified,
            )

            Spacer(modifier = Modifier.width(38.dp))
            // ▶ 다음 기록으로 이동
            IconButton(
                onClick = {
                    val nextId = timerViewModel.getNextRecordId(recordId)
                    if (nextId != null) {
                        navController.navigate("recordDetail/$nextId")
                    }
                },
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_right_triangle),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = Color.Unspecified,
                )
            }
        }

        Spacer(modifier = Modifier.height(21.dp))

        // 달력 UI
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF3F3F3)),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { monthState.value = monthState.value.minusMonths(1) }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_left_triangle),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = Color.Unspecified,
                        )
                    }

                    Spacer(modifier = Modifier.width(38.dp))
                    Text(monthTitle, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(38.dp))

                    IconButton(onClick = { monthState.value = monthState.value.plusMonths(1) }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_right_triangle),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = Color.Unspecified,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 49.dp),
                    horizontalArrangement = Arrangement.spacedBy(30.dp),
                ) {
                    listOf("월", "화", "수", "목", "금", "토", "일").forEach {
                        Text(
                            it,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Calendar grid
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(vertical = 6.dp),
                ) {
                    gridCells.chunked(7).forEach { week ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            week.forEach { dayVal ->
                                val isStudy = dayVal != null && studyDaySet.contains(dayVal)
                                val isSelected = selectedDay == dayVal

                                val color =
                                    when {
                                        dayVal == null -> Color(0xFFE0E0E0)
                                        isSelected -> Color(0xFFFF8686)
                                        isStudy -> Color(0xFFB3E5C2)
                                        else -> Color(0xFFE0E0E0)
                                    }

                                Box(
                                    modifier =
                                        Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(color)
                                            .clickable(enabled = isStudy) {
                                                selectedDay = dayVal
                                            },
                                )
                            }
                        }
                    }
                }
            }
        }
        // -------------------------
        //   상세 데이터 영역
        // -------------------------
        selectedDay?.let { day ->

            val details =
                if (recordId == "0") {
                    // 전체 타이머 → 해당 날짜 기록 전체
                    timerViewModel.getRecordDetailByDay(day)
                } else {
                    val currentTitle = recordTitle // 예: "자바스크립트"
                    timerViewModel
                        .getRecordDetailByDay(day)
                        .filter { it.title == currentTitle }
                }

            val totalSec =
                details.sumOf { item ->
                    item.records.sumOf { r ->
                        val t = r.duration.split(":")
                        val h = t[0].toInt()
                        val m = t[1].toInt()
                        val s = t[2].toInt()
                        h * 3600 + m * 60 + s
                    }
                }

            val totalFormatted =
                String.format(
                    "%02d:%02d:%02d",
                    totalSec / 3600,
                    (totalSec % 3600) / 60,
                    totalSec % 60,
                )

            LazyColumn(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .weight(1f),
            ) {
                // 🔥 전체(recordId == "0")일 때만 전체시간 카드 노출
                if (recordId == "0") {
                    item {
                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(end = 49.dp),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            Text("총 집중 시간", fontSize = 15.sp, color = Color.Gray)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier =
                                        Modifier
                                            .size(33.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                            .border(2.dp, Color.LightGray, CircleShape),
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Text("전체 시간", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            }

                            Text(
                                totalFormatted,
                                fontSize = 32.sp,
                                modifier = Modifier.padding(end = 18.dp),
                            )
                        }

                        Spacer(modifier = Modifier.height(13.dp))
                        Divider(thickness = 1.dp, color = Color(0xFFDDDDDD))
                    }
                }

                // 🔥🔥🔥 (중요) 개별 타이머 리스트 — 전체/특정 모두 공통
                items(
                    items = details,
                    key = { it.title }, // 고유 key
                ) { item ->

                    Spacer(modifier = Modifier.height(26.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier =
                                    Modifier
                                        .size(33.dp)
                                        .clip(CircleShape)
                                        .background(item.color),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(item.title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        }

                        Text(
                            item.totalTimeFormatted,
                            fontSize = 32.sp,
                            modifier = Modifier.padding(end = 18.dp),
                        )
                    }

                    Spacer(modifier = Modifier.height(13.dp))

                    Divider(thickness = 1.dp, color = Color(0xFFDDDDDD))

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.padding(start = 46.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "시작",
                            modifier = Modifier.width(90.dp),
                            color = Color.Gray,
                            fontSize = 15.sp,
                        )
                        Text(
                            "종료",
                            modifier = Modifier.width(90.dp),
                            color = Color.Gray,
                            fontSize = 15.sp,
                        )
                        Text("집중 시간", color = Color.Gray, fontSize = 15.sp)
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    item.records.forEach { row ->
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(start = 46.dp),
                        ) {
                            Text(row.start, modifier = Modifier.width(90.dp))
                            Text(row.end, modifier = Modifier.width(90.dp))
                            Text(row.duration)
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Divider(thickness = 1.dp, color = Color(0xFFDDDDDD))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewRecordDetailScreen() {
    val navController = rememberNavController()
    RecordDetailScreen(
        navController = navController,
        recordId = "1",
        timerViewModel = TimerViewModel(),
    )
}
