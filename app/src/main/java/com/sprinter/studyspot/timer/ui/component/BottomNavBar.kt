package com.sprinter.studyspot.timer.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.rememberNavController
import com.sprinter.studyspot.R

@Composable
fun BottomNavBar(
    navController: androidx.navigation.NavController,
    currentRoute: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp)
            .background(Color.White)
            .padding(horizontal = 36.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        BottomNavItem(
            icon = R.drawable.ic_clock,
            label = "타이머",
            isSelected = currentRoute.startsWith("timer"),
            onClick = {
                navController.navigate(
                    "timer?title=기본%20타이머&color=0&hour=0&minute=0&second=0"
                ) {
                    launchSingleTop = true
                }
            },
        )

        BottomNavItem(
            icon = R.drawable.ic_home,
            label = "홈",
            isSelected = currentRoute == "home",
            onClick = { navController.navigate("home") },
        )

        BottomNavItem(
            icon = R.drawable.ic_search,
            label = "검색",
            isSelected = currentRoute == "search",
            onClick = { navController.navigate("search") },
        )
    }
}

@Composable
private fun BottomNavItem(
    icon: Int,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(60.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = label,
            modifier = Modifier.size(20.dp),
            tint = Color.Black,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.Black,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Preview(showBackground = true)
@Composable
fun BottomNavBarPreview() {
    BottomNavBar(
        navController = rememberNavController(),
        currentRoute = "home",
    )
}
