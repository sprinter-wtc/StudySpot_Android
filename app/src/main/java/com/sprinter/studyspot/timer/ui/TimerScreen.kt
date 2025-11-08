// timer/ui/TimerScreen.kt
package com.sprinter.studyspot.timer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.sprinter.studyspot.timer.ui.component.StudyItem
import kotlinx.coroutines.delay
import java.net.URLEncoder

@Composable
fun TimerScreen(
    navController: NavController,
    colorValue: String = "0",
    title: String = "기본 타이머",
    hour: Int = 0,
    minute: Int = 0,
    second: Int = 0,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp

    val circleSize = when {
        screenWidth < 360.dp -> 150.dp
        screenWidth < 600.dp -> 190.dp
        else -> 250.dp
    }

    var elapsed by remember { mutableStateOf(0L) }
    var selectedTab by remember { mutableStateOf(0) }

    val selectedColor = remember(colorValue) {
        try {
            if (colorValue == "0" || colorValue.isBlank()) Color(0xFFD9D9D9)
            else Color(colorValue.toULong())
        } catch (e: Exception) {
            Color(0xFFD9D9D9)
        }
    }

    val selectedTitle = if (title.isNotBlank()) title else "기본 타이머"
    val formattedTime = String.format("%02d:%02d:%02d", hour, minute, second)
    val total = (hour * 3600L) + (minute * 60L) + second

    LaunchedEffect(Unit) {
        while (elapsed < total) {
            delay(1000)
            elapsed++
        }
    }

    val remainingSeconds = (total - elapsed).coerceAtLeast(0L)
    val h = remainingSeconds / 3600
    val m = (remainingSeconds % 3600) / 60
    val s = remainingSeconds % 60
    val timeText = String.format("%02d:%02d:%02d", h, m, s)

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        TimerProgress(
            totalSeconds = total,
            elapsedSeconds = elapsed,
            modifier = Modifier.size(circleSize).aspectRatio(1f)
        )

        Spacer(modifier = Modifier.height(16.dp))
        Text("남은시간", fontSize = 14.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = timeText,
            fontSize = if (screenWidth < 360.dp) 28.sp else 36.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(32.dp))

        Surface(color = Color.White, modifier = Modifier.fillMaxSize()) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 41.dp)
                ) {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color.Transparent,
                        divider = { },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        indicator = { tabPositions ->
                            Box(
                                modifier = Modifier
                                    .tabIndicatorOffset(tabPositions[selectedTab])
                                    .height(2.dp)
                                    .background(Color.Black)
                            )
                        }
                    ) {
                        Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                            Text(
                                "타이머",
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = if (selectedTab == 0) Color.Black else Color.Gray,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }
                        Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                            Text(
                                "기록",
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = if (selectedTab == 1) Color.Black else Color.Gray,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(modifier = Modifier.weight(1f)) {
                    item {
                        StudyItem(
                            color = selectedColor,
                            title = selectedTitle,
                            time = formattedTime,
                            onClick = {
                                val encodedTitle = URLEncoder.encode(selectedTitle, "UTF-8")
                                val colorValueStr = selectedColor.value.toString()
                                navController.navigate(
                                    "timerSetting?title=$encodedTitle&color=$colorValueStr&hour=$hour&minute=$minute&second=$second"
                                )
                            }
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .padding(start = 28.dp, end = 16.dp, top = 8.dp)
                                .clip(RoundedCornerShape(24.dp)),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_add_button),
                                contentDescription = "추가",
                                tint = Color.Unspecified,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "추가하기",
                                fontWeight = FontWeight.Medium,
                                fontSize = 16.sp,
                                color = Color(0xFF999999)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Preview(showBackground = true, device = Devices.PIXEL_4)
@Composable
fun TimerScreenPreview() {
    MaterialTheme {
        TimerScreen(navController = rememberNavController())
    }
}