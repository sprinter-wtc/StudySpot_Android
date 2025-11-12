// MainActivity.kt
package com.sprinter.studyspot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.rememberNavController
import com.sprinter.studyspot.navigation.AppNavGraph

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            window.statusBarColor = android.graphics.Color.WHITE

            val navController = rememberNavController()
            AppNavGraph(navController = navController)
        }
    }
}
