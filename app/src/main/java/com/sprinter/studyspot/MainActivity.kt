package com.sprinter.studyspot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.sprinter.studyspot.data.datastore.UserDataStore
import com.sprinter.studyspot.navigation.AppNavGraph
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.UUID

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 상태바 색
        window.statusBarColor = android.graphics.Color.WHITE

        // DataStore 인스턴스
        val dataStore = UserDataStore(this)

        // 앱 최초 실행 → device_id 생성
        lifecycleScope.launch {
            val savedId = dataStore.deviceId.firstOrNull()

            if (savedId == null) {
                val newId = UUID.randomUUID().toString()
                dataStore.saveDeviceId(newId)
            }
        }

        setContent {
            val navController = rememberNavController()
            AppNavGraph(navController = navController)
        }
    }
}
