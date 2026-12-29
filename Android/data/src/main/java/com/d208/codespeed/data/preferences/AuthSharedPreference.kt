package com.d208.codespeed.data.preferences

import android.content.Context
import android.os.Build
import android.util.Log

private const val TAG = "AuthSharedPreference"

/**
 * 서버에서 발급한 토큰 저장소
 * API 23 이상 : Keystore 키로 암호화하여 저장
 * API 23 미만 : Keystore에 AES 키를 보관할 수 없으므로 메모리에만 보관 (앱을 다시 시작하면 재로그인 필요)
 * */
internal class AuthSharedPreference(context: Context) {

    private val prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    private val tokenCipher: KeystoreTokenCipher? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) KeystoreTokenCipher() else null

    // 복호화한 토큰. 저장소는 처음 접근할 때 한 번만 읽음
    private val tokens = mutableMapOf<String, String>()
    private var isLoaded = false

    /**
     * 서버에서 발급한 accessToken
     * get,set을 통해 가져올 수 있음
     * */
    var accessToken: String?
        get() = getToken(ACCESS_TOKEN)
        set(value) = setToken(ACCESS_TOKEN, value)

    /**
     * 서버에서 발급한 refreshToken
     * accessToken을 재발급 받기 위함
     * refreshToken이 만료라면 로그인 만료임 -> 다시 로그인으로 가야함
     * */
    var refreshToken: String?
        get() = getToken(REFRESH_TOKEN)
        set(value) = setToken(REFRESH_TOKEN, value)

    /**
     * accessToken, refreshToken 전체 초기화
     * 성공 시 true, 실패 시 false
     * */
    @Synchronized
    fun clearAuthPreference(): Boolean {
        tokens.clear()
        isLoaded = true
        return try {
            prefs.edit().clear().apply()
            true
        } catch (e: Exception) {
            Log.w(TAG, "clearAuthPreference: ${e.javaClass.simpleName}")
            false
        }
    }

    @Synchronized
    private fun getToken(name: String): String? {
        loadTokens()
        return tokens[name]
    }

    @Synchronized
    private fun setToken(name: String, value: String?) {
        loadTokens()
        if (value == null) tokens.remove(name) else tokens[name] = value
        saveToken(name, value)
    }

    private fun loadTokens() {
        if (isLoaded) return
        isLoaded = true

        try {
            TOKEN_NAMES.forEach { name ->
                val encrypted = prefs.getString(encryptedName(name), null)
                if (encrypted != null && tokenCipher != null) {
                    tokens[name] = tokenCipher.decrypt(name, encrypted)
                } else {
                    // 이전 버전이 평문으로 저장한 토큰은 한 번 옮긴 뒤 삭제
                    prefs.getString(name, null)?.let { plainToken ->
                        tokens[name] = plainToken
                        saveToken(name, plainToken)
                    }
                }
            }
        } catch (e: Exception) {
            // 복호화할 수 없으면 로그아웃 상태로 처리
            Log.w(TAG, "loadTokens: ${e.javaClass.simpleName}")
            clearAuthPreference()
        }
    }

    // 암호화할 수 없으면 저장하지 않고 메모리에만 유지
    private fun saveToken(name: String, value: String?) {
        val encrypted = value?.let { encryptOrNull(name, it) }
        val editor = prefs.edit().remove(name)
        if (encrypted == null) {
            editor.remove(encryptedName(name))
        } else {
            editor.putString(encryptedName(name), encrypted)
        }
        editor.apply()
    }

    private fun encryptOrNull(name: String, value: String): String? {
        val cipher = tokenCipher ?: return null
        return try {
            cipher.encrypt(name, value)
        } catch (e: Exception) {
            Log.w(TAG, "encrypt: ${e.javaClass.simpleName}")
            // 사용할 수 없게 된 키일 수 있으므로 키를 새로 만들어 한 번만 다시 시도
            try {
                cipher.deleteKey()
                cipher.encrypt(name, value)
            } catch (e: Exception) {
                Log.w(TAG, "encrypt retry: ${e.javaClass.simpleName}")
                null
            }
        }
    }

    private fun encryptedName(name: String) = "encrypted_$name"

    companion object {
        private const val ACCESS_TOKEN = "accessToken"
        private const val REFRESH_TOKEN = "refreshToken"
        private val TOKEN_NAMES = listOf(ACCESS_TOKEN, REFRESH_TOKEN)
    }
}
