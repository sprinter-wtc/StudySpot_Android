package com.sprinter.studyspot.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_prefs")

class UserDataStore(private val context: Context) {

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("access_token")
        private val DEVICE_ID_KEY = stringPreferencesKey("device_id")
    }

    // 🔥 토큰 저장
    suspend fun saveToken(token: String) {
        context.dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
        }
    }

    // 🔥 토큰 읽기
    val token: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[TOKEN_KEY]
    }

    // 🔥 토큰 삭제(로그아웃)
    suspend fun clearToken() {
        context.dataStore.edit { prefs ->
            prefs.remove(TOKEN_KEY)
        }
    }

    // ---------------------------------------------------
    // 🔥 Step 1: UUID 저장 기능 (디바이스 ID)
    // ---------------------------------------------------
    suspend fun saveDeviceId(deviceId: String) {
        context.dataStore.edit { prefs ->
            prefs[DEVICE_ID_KEY] = deviceId
        }
    }

    val deviceId: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[DEVICE_ID_KEY]
    }
}
