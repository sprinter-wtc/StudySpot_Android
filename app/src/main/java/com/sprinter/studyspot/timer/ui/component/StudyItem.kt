package com.sprinter.studyspot.timer.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// StudyItem (그대로 유지)
@Composable
fun StudyItem(
    color: Color,
    title: String,
    time: String,
    onClick: () -> Unit,
) {
    val isCompact = LocalConfiguration.current.screenWidthDp < 360

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(start = 28.dp)
                .padding(vertical = if (isCompact) 6.dp else 8.dp)
                .clickable { onClick() },
    ) {
        Box(
            modifier =
                Modifier
                    .size(if (isCompact) 31.dp else 33.dp)
                    .background(color, CircleShape),
        )
        Spacer(modifier = Modifier.width(if (isCompact) 8.dp else 12.dp))
        Text(
            title,
            fontWeight = FontWeight.Medium,
            fontSize = if (isCompact) 14.sp else 16.sp,
            color = Color.Black,
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            time,
            fontWeight = FontWeight.Medium,
            fontSize = if (isCompact) 30.sp else 32.sp,
            color = Color.Gray,
        )
        Spacer(modifier = Modifier.width(34.dp))
    }
}
