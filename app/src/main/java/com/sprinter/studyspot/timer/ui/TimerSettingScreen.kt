package com.sprinter.studyspot.timer.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.sprinter.studyspot.R
import com.sprinter.studyspot.timer.ui.component.TimerItemData
import com.sprinter.studyspot.timer.viewmodel.TimerViewModel
import java.net.URLEncoder
import java.util.UUID

@Composable
private fun TimeUnitField(
    value: String,
    onValueChange: (String) -> Unit,
    maxLength: Int,
    maxValue: Int,
) {
    var internalValue by remember(value) { mutableStateOf(value) }

    LaunchedEffect(value) {
        if (value != internalValue) internalValue = value
    }

    val isError =
        internalValue.isNotEmpty() && internalValue.toIntOrNull()?.let { it > maxValue } == true

    OutlinedTextField(
        value = internalValue,
        onValueChange = { raw ->
            val digits = raw.filter { it.isDigit() }.take(maxLength)
            if (digits != internalValue) {
                internalValue = digits
                onValueChange(digits)
            }
        },
        modifier =
            Modifier
                .width(64.dp)
                .height(56.dp)
                .background(Color(0xFFF0F0F0), RoundedCornerShape(30.dp))
                .border(
                    width = if (isError) 2.dp else 0.dp,
                    color = if (isError) Color.Red else Color.Transparent,
                    shape = RoundedCornerShape(30.dp),
                ),
        textStyle =
            TextStyle(
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = if (isError) Color.Red else Color.Black,
                textAlign = TextAlign.Center,
            ),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        visualTransformation = { text ->
            val padded = text.text.padStart(2, '0').take(2)
            TransformedText(
                text =
                    androidx.compose.ui.text
                        .AnnotatedString(padded),
                offsetMapping =
                    object : OffsetMapping {
                        override fun originalToTransformed(offset: Int) = offset.coerceAtMost(2)

                        override fun transformedToOriginal(offset: Int) = offset.coerceAtMost(2)
                    },
            )
        },
        colors =
            TextFieldDefaults.colors(
                unfocusedContainerColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
            ),
        placeholder = {
            Text(
                "00",
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerSettingScreen(
    navController: NavController? = null,
    timerViewModel: TimerViewModel,
    initialTitle: String = "새 타이머",
    initialHour: Int = 0,
    initialMinute: Int = 0,
    initialSecond: Int = 0,
    initialColor: Color? = null,
    timerId: String? = null,
) {
    val decodedTitle =
        try {
            java.net.URLDecoder.decode(initialTitle, "UTF-8")
        } catch (e: Exception) {
            initialTitle
        }

    var selectedColor by remember { mutableStateOf<Color?>(initialColor) }
    var timerTitle by remember { mutableStateOf(decodedTitle) }

    var hourStr by remember { mutableStateOf(initialHour.toString().padStart(2, '0')) }
    var minuteStr by remember { mutableStateOf(initialMinute.toString().padStart(2, '0')) }
    var secondStr by remember { mutableStateOf(initialSecond.toString().padStart(2, '0')) }

    val hour = hourStr.toIntOrNull() ?: 0
    val minute = minuteStr.toIntOrNull() ?: 0
    val second = secondStr.toIntOrNull() ?: 0
    val isValid = hour in 0..99 && minute in 0..59 && second in 0..59

    Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp, start = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_left_arrow),
                    contentDescription = "뒤로가기",
                    modifier =
                        Modifier
                            .size(28.dp)
                            .clickable { navController?.popBackStack() },
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "\"$timerTitle\" 타이머를 설정하시는군요!\n오늘 공부 목표 시간을 설정해보세요!",
                fontSize = 14.sp,
                color = Color.DarkGray,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
            )

            Spacer(modifier = Modifier.height(28.dp))

            // ✅ 색상 선택
            val colors =
                listOf(
                    Color(0xFFB8E9BB),
                    Color(0xFFFFDB86),
                    Color(0xFFFF8686),
                    Color(0xFFF9C0EB),
                    Color(0xFFD2ACAC),
                    Color(0xFFD9D9D9),
                    Color(0xFFAECDE5),
                )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                colors.forEach { color ->
                    Box(
                        modifier =
                            Modifier
                                .size(27.dp, 26.dp)
                                .background(color, RoundedCornerShape(8.dp))
                                .border(
                                    width = if (selectedColor == color) 3.dp else 0.dp,
                                    color = if (selectedColor == color) Color.Black else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp),
                                ).clickable { selectedColor = color },
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            Text("타이머 이름", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(
                value = timerTitle,
                onValueChange = { timerTitle = it },
                shape = RoundedCornerShape(30.dp),
                singleLine = true,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .background(Color(0xFFF0F0F0), RoundedCornerShape(30.dp)),
                textStyle = TextStyle(fontSize = 16.sp, color = Color.Black),
                placeholder = { Text("타이머 이름", color = Color.Gray, fontSize = 16.sp) },
                keyboardOptions =
                    KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Text, // 한글/영문 둘 다 가능
                    ),
                colors =
                    TextFieldDefaults.colors(
                        unfocusedContainerColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                    ),
            )

            Spacer(modifier = Modifier.height(32.dp))
            Text("시간 설정", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TimeUnitField(
                    value = hourStr,
                    onValueChange = { hourStr = it },
                    maxLength = 2,
                    maxValue = 99,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(":", fontSize = 28.sp)
                Spacer(modifier = Modifier.width(8.dp))
                TimeUnitField(
                    value = minuteStr,
                    onValueChange = { minuteStr = it },
                    maxLength = 2,
                    maxValue = 59,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(":", fontSize = 28.sp)
                Spacer(modifier = Modifier.width(8.dp))
                TimeUnitField(
                    value = secondStr,
                    onValueChange = { secondStr = it },
                    maxLength = 2,
                    maxValue = 59,
                )
            }

            Spacer(modifier = Modifier.height(30.dp))
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(end = 16.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Surface(
                    modifier =
                        Modifier
                            .size(77.dp, 41.dp)
                            .clickable(enabled = isValid) {
                                val safeTitle = timerTitle.ifBlank { "기본 타이머" }
                                val encodedTitle = URLEncoder.encode(safeTitle, "UTF-8")
                                val colorValue = selectedColor?.value?.toString() ?: "0"

                                val updatedTimer =
                                    TimerItemData(
                                        id = timerId ?: UUID.randomUUID().toString(),
                                        title = safeTitle,
                                        color = selectedColor ?: Color(0xFFD9D9D9),
                                        hour = hour,
                                        minute = minute,
                                        second = second,
                                    )
                                timerViewModel.updateTimer(updatedTimer) // ✅ ViewModel 업데이트

                                navController?.navigate(
                                    "timer?title=$encodedTitle&color=$colorValue&hour=$hour&minute=$minute&second=$second",
                                ) {
                                    popUpTo("timerSetting") { inclusive = true }
                                }
                            },
                    shape = RoundedCornerShape(8.dp),
                    color = if (isValid) Color(0xFFF0F0F0) else Color(0xFFE0E0E0),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_confirm_check),
                            contentDescription = "완료",
                            tint = if (isValid) Color.Unspecified else Color.Gray,
                            modifier = Modifier.size(48.dp),
                        )
                    }
                }
            }
        }
    }
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
fun TimerSettingPreview() {
    val vm = TimerViewModel()
    TimerSettingScreen(navController = rememberNavController(), timerViewModel = vm)
}
