// TimerProgress.kt
package com.sprinter.studyspot.timer.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun TimerProgress(
    totalSeconds: Long,
    elapsedSeconds: Long,
    maxDisplaySeconds: Long = 60 * 60L,
    modifier: Modifier = Modifier,
    progressColor: Color = Color(0xFFB8E9BB),
) {
    val density = LocalDensity.current
    val remainingSeconds = (totalSeconds - elapsedSeconds).coerceAtLeast(0L)
    val remainingRatio = (remainingSeconds.toFloat() / maxDisplaySeconds.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = remainingRatio,
        animationSpec = tween(300, easing = LinearEasing),
    )

    Canvas(modifier = modifier.aspectRatio(1f)) {
        val center = Offset(size.width / 2f, size.height / 2f)

        // 배경 원
        drawCircle(color = Color(0xFFD9D9D9), radius = size.minDimension / 2f, center = center)

        // 진행 원
        drawArc(
            color = progressColor,
            startAngle = -90f,
            sweepAngle = 360f * animatedProgress,
            useCenter = true,
            style = Fill,
        )

        // 물방울
        val dropRadiusPx = (35f / 2f).dp.toPx()
        drawCircle(color = Color.White, radius = dropRadiusPx, center = center)

        // 뿔
        val hornWidthPx = 23.dp.toPx()
        val hornHeightPx = 25.dp.toPx()
        val path =
            Path().apply {
                val tipY = center.y - dropRadiusPx - hornHeightPx / 2
                moveTo(center.x, tipY)
                lineTo(center.x - hornWidthPx / 2, center.y - dropRadiusPx + hornHeightPx / 2)
                lineTo(center.x + hornWidthPx / 2, center.y - dropRadiusPx + hornHeightPx / 2)
                close()
            }
        drawPath(path, color = Color.White)
    }
}

// 데모
@Composable
fun TimerProgressDemo() {
    var elapsed by remember { mutableStateOf(0L) }
    val total = 45 * 60L

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            if (elapsed < total) elapsed++
        }
    }

    TimerProgress(totalSeconds = total, elapsedSeconds = elapsed)
}

@Preview(
    showBackground = true,
    name = "45분 시작 - 실시간 감소",
    widthDp = 500, // 그대로
    heightDp = 500, // 그대로
)
@Composable
fun Preview45MinInteractive() {
    var elapsed by remember { mutableStateOf(0L) }
    val total = 45 * 60L

    // Interactive Mode에서만 동작
    LaunchedEffect(Unit) {
        while (elapsed < total) {
            delay(1000)
            elapsed++
        }
    }

    TimerProgress(
        totalSeconds = total,
        elapsedSeconds = elapsed,
        modifier = Modifier.size(190.dp),
    )
}
