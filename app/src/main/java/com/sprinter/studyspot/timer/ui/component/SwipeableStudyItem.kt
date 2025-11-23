// timer/ui/component/SwipeableStudyItem.kt
package com.sprinter.studyspot.timer.ui.component

import androidx.compose.animation.core.tween
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sprinter.studyspot.R
import kotlin.math.roundToInt

enum class SwipeState { Closed, Swiped }

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SwipeableStudyItem(
    color: Color,
    title: String,
    time: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit,
) {
    val density = LocalDensity.current
    var widthPx by remember { mutableStateOf(0f) }

    val decay = rememberSplineBasedDecay<Float>()

    val state =
        remember {
            AnchoredDraggableState(
                initialValue = SwipeState.Closed,
                positionalThreshold = { distance -> distance * 0.5f },
                velocityThreshold = { with(density) { 100.dp.toPx() } },
                snapAnimationSpec = tween<Float>(),
                decayAnimationSpec = decay,
                confirmValueChange = { true },
            )
        }

    // 앵커 업데이트: Swiped = 오른쪽으로 40% 이동
    LaunchedEffect(widthPx) {
        if (widthPx > 0f) {
            state.updateAnchors(
                DraggableAnchors {
                    SwipeState.Closed at 0f
                    SwipeState.Swiped at +widthPx * 0.4f // 오른쪽으로 이동
                },
            )
        }
    }

    // 안전한 offset 계산
    val safeOffsetX by remember {
        derivedStateOf {
            val current = state.offset
            if (current.isNaN()) return@derivedStateOf 0f

            val swipedPos = state.anchors.positionOf(SwipeState.Swiped) ?: 0f
            current.coerceIn(0f, swipedPos) // min: 0f, max: swipedPos (양수)
        }
    }

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(64.dp)
                .onGloballyPositioned { coordinates ->
                    widthPx = coordinates.size.width.toFloat()
                },
    ) {
        // 배경 버튼 (왼쪽에 고정)
        Row(
            modifier =
                Modifier
                    .matchParentSize()
                    .background(Color(0xFFF0F0F0))
                    .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.Start, // 왼쪽 정렬
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_edit),
                contentDescription = "Edit",
                tint = Color.Black,
                modifier =
                    Modifier
                        .size(24.dp)
                        .clickable { onEdit() },
            )
            Spacer(modifier = Modifier.width(24.dp))
            Icon(
                painter = painterResource(id = R.drawable.ic_delete),
                contentDescription = "Delete",
                tint = Color.Black,
                modifier =
                    Modifier
                        .size(24.dp)
                        .clickable { onDelete() },
            )
        }

        // 앞쪽 카드: 오른쪽으로 스와이프
        Surface(
            color = Color.White,
            modifier =
                Modifier
                    .offset {
                        if (widthPx <= 0f) {
                            IntOffset(0, 0)
                        } else {
                            IntOffset(safeOffsetX.roundToInt(), 0)
                        }
                    }.anchoredDraggable(
                        state = state,
                        orientation = Orientation.Horizontal,
                    ).background(Color.White)
                    .clickable(
                        enabled = state.currentValue == SwipeState.Closed,
                        onClick = onClick,
                    ),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 28.dp, end = 16.dp)
                        .height(64.dp),
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(33.dp)
                            .background(color, CircleShape),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = title,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    color = Color.Black,
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = time,
                    fontWeight = FontWeight.Medium,
                    fontSize = 28.sp,
                    color = Color.Gray,
                )
            }
        }
    }
}
