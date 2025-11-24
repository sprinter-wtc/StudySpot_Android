package com.sprinter.studyspot.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sprinter.studyspot.data.auth.repository.LoginRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {

    private val repo = LoginRepository()

    private val _token = MutableStateFlow<String?>(null)
    val token: StateFlow<String?> = _token

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun login(ssaid: String) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            val result = repo.login(ssaid)

            result.onSuccess { t ->
                _token.value = t
            }.onFailure { e ->
                _error.value = e.message
            }

            _loading.value = false
        }
    }
}
