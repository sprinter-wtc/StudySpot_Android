package com.sprinter.studyspot.auth.ui

import android.content.Context
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sprinter.studyspot.auth.viewmodel.LoginViewModel
import com.sprinter.studyspot.data.datastore.UserDataStore
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    context: Context,
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val token by viewModel.token.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()

    val dataStore = remember { UserDataStore(context) }
    val scope = rememberCoroutineScope()

    // UUID 불러오기
    val deviceId by dataStore.deviceId.collectAsState(initial = null)

    // UUID가 준비되면 로그인 시작
    LaunchedEffect(deviceId) {
        if (deviceId != null) {
            viewModel.login(deviceId!!)
        }
    }

    // 토큰 성공
    LaunchedEffect(token) {
        token?.let {
            scope.launch {
                dataStore.saveToken(it)
                onLoginSuccess()
            }
        }
    }

    when {
        loading -> Text("로그인 중…")
        error != null -> Text("오류: ${error}")
        else -> Text("로그인 시도 중…")
    }
}
