package com.sprinter.studyspot.timer.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.sprinter.studyspot.R
import com.sprinter.studyspot.timer.ui.component.RecordItemCard
import com.sprinter.studyspot.timer.ui.component.SwipeableStudyItem
import com.sprinter.studyspot.timer.ui.component.TimerItemData
import com.sprinter.studyspot.timer.viewmodel.TimerViewModel
import java.net.URLEncoder

@Composable
fun TimerScreen(
    navController: NavController,
    timerViewModel: TimerViewModel,
    colorValue: String = "0",
    title: String = "기본 타이머",
    hour: Int = 0,
    minute: Int = 0,
    second: Int = 0,
    modifier: Modifier = Modifier,
) {
    val timerList by remember { derivedStateOf { timerViewModel.timers } }

    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp

    val circleSize =
        when {
            screenWidth < 360.dp -> 150.dp
            screenWidth < 600.dp -> 190.dp
            else -> 250.dp
        }

    var elapsed by remember { mutableStateOf(0L) }
    val selectedTab = timerViewModel.selectedTab

    val selectedColor =
        remember(colorValue) {
            try {
                if (colorValue == "0" || colorValue.isBlank()) {
                    Color(0xFFD9D9D9)
                } else {
                    Color(colorValue.toULong())
                }
            } catch (e: Exception) {
                Color(0xFFD9D9D9)
            }
        }

    val total = timerViewModel.getTotalTimerSeconds()
    val remainingSeconds = (total - elapsed).coerceAtLeast(0L)
    val h = remainingSeconds / 3600
    val m = (remainingSeconds % 3600) / 60
    val s = remainingSeconds % 60
    val timeText = String.format("%02d:%02d:%02d", h, m, s)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Transparent,
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(Color.White),
        ) {
            Column(
                modifier = modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // ✅ 상단 타이머 영역
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(0.45f)
                            .background(Color(0xFFF5F5F5)),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier =
                                Modifier
                                    .size(circleSize)
                                    .aspectRatio(1f)
                                    .background(Color(0xFFD9D9D9), RoundedCornerShape(999.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            TimerProgress(
                                totalSeconds = total,
                                elapsedSeconds = elapsed,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text("남은시간", fontSize = 14.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = timeText,
                            fontSize = if (screenWidth < 360.dp) 28.sp else 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                        )
                    }
                }

                // ✅ 하단 영역 (탭 전환)
                Surface(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(0.55f),
                    color = Color.White,
                ) {
                    Column {
                        // 🔹 탭 바
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 41.dp),
                        ) {
                            TabRow(
                                selectedTabIndex = selectedTab,
                                containerColor = Color.Transparent,
                                divider = { },
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                indicator = { tabPositions ->
                                    Box(
                                        modifier =
                                            Modifier
                                                .tabIndicatorOffset(tabPositions[selectedTab])
                                                .height(2.dp)
                                                .background(Color.Black),
                                    )
                                },
                            ) {
                                Tab(
                                    selected = selectedTab == 0,
                                    onClick = { timerViewModel.updateSelectedTab(0) },
                                ) {
                                    Text(
                                        "타이머",
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp,
                                        color = if (selectedTab == 0) Color.Black else Color.Gray,
                                        modifier = Modifier.padding(vertical = 12.dp),
                                    )
                                }
                                Tab(
                                    selected = selectedTab == 1,
                                    onClick = { timerViewModel.updateSelectedTab(1) },
                                ) {
                                    Text(
                                        "기록",
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp,
                                        color = if (selectedTab == 1) Color.Black else Color.Gray,
                                        modifier = Modifier.padding(vertical = 12.dp),
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // 🔹 탭 내용 분기
                        Box(modifier = Modifier.fillMaxSize()) {
                            if (selectedTab == 0) {
                                // ✅ 타이머 탭
                                LazyColumn(
                                    modifier =
                                        Modifier
                                            .fillMaxSize()
                                            .padding(bottom = 80.dp),
                                ) {
                                    items(timerList) { timer ->
                                        SwipeableStudyItem(
                                            color = timer.color,
                                            title = timer.title,
                                            time =
                                                String.format(
                                                    "%02d:%02d:%02d",
                                                    timer.hour,
                                                    timer.minute,
                                                    timer.second,
                                                ),
                                            onEdit = {
                                                val encodedTitle =

                                                    URLEncoder.encode(timer.title, "UTF-8")
                                                val colorValueStr = timer.color.value.toString()
                                                navController.navigate(
                                                    "timerSetting?title=$encodedTitle&color=$colorValueStr&hour=${timer.hour}&minute=${timer.minute}&second=${timer.second}&id=${timer.id}",
                                                )
                                            },
                                            onDelete = { timerViewModel.deleteTimer(timer.id) },
                                            onClick = {
                                                val encodedTitle =
                                                    URLEncoder.encode(timer.title, "UTF-8")
                                                val colorValueStr = timer.color.value.toString()
                                                val total =
                                                    timer.hour * 3600 + timer.minute * 60 + timer.second
                                                navController.navigate(
                                                    "timerRunning?title=$encodedTitle&color=$colorValueStr&total=$total",
                                                )
                                            },
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }
                                }

                                // 추가 버튼
                                IconButton(
                                    onClick = {
                                        timerViewModel.addTimer(
                                            TimerItemData(
                                                id =
                                                    java.util.UUID
                                                        .randomUUID()
                                                        .toString(),
                                                title = "새 타이머",
                                                color = Color(0xFFD9D9D9),
                                                hour = 0,
                                                minute = 0,
                                                second = 0,
                                            ),
                                        )
                                    },
                                    modifier =
                                        Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(24.dp),
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_add_button),
                                        contentDescription = "추가",
                                        tint = Color.Unspecified,
                                        modifier = Modifier.size(32.dp),
                                    )
                                }
                            } else if (selectedTab == 1) {
                                // ✅ 기록 탭
                                LazyColumn(
                                    modifier =
                                        Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 16.dp),
                                ) {
                                    items(timerViewModel.records) { record ->
                                        // 🔹 안전한 Color 변환 (핵심 수정)
                                        val recordColor: Color =
                                            when (val c = record.color) {
                                                is Color -> c
                                                is Int -> Color(c)
                                                else -> Color(0xFFD9D9D9)
                                            }

                                        val encodedTitle = URLEncoder.encode(record.title, "UTF-8")
                                        val colorValueStr = recordColor.value.toString()

                                        RecordItemCard(
                                            color = recordColor,
                                            title = record.title,
                                            totalTime = record.totalTime,
                                            dayCounts = record.dayCounts,
                                            onClick = {
                                                navController.navigate(
                                                    "recordDetail/${record.id}?title=$encodedTitle&color=$colorValueStr",
                                                )
                                            },
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, device = Devices.PIXEL_4)
@Composable
fun TimerScreenPreview() {
    val dummyViewModel = remember { TimerViewModel() }

    MaterialTheme {
        TimerScreen(
            navController = rememberNavController(),
            timerViewModel = dummyViewModel,
        )
    }
}
