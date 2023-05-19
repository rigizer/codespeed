package com.d208.codespeed.data.preferences

import android.content.ContentValues
import android.content.Context
import android.util.Log

internal class AuthSharedPreference(context: Context) {

    private val prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    /**
     * 서버에서 발급한 accessToken
     * get,set을 통해 가져올 수 있음
     * */
    var accessToken: String?
        get() = prefs.getString("accessToken", null)
        set(value) {
            Log.d("SP", "JWT_ACCESS set: ${value}")
            prefs.edit().putString("accessToken", value).apply()
        }

    /**
     * 서버에서 발급한 refreshToken
     * accessToken을 재발급 받기 위함
     * refreshToken이 만료라면 로그인 만료임 -> 다시 로그인으로 가야함
     * */
    var refreshToken: String?
        get() = prefs.getString("refreshToken", null)
        set(value) {
            Log.d("SP", "JWT_REFRESH set: ${value}")
            prefs.edit().putString("refreshToken", value).apply()
        }

    /**
     * accessToken, refreshToken 전체 초기화
     * 성공 시 true, 실패 시 false
     * */
    fun clearAuthPreference(): Boolean {
        return try {
            prefs.edit().clear().apply()
            Log.d(
                ContentValues.TAG,
                "clearAuthPreference: Logout Success. accessToken : $accessToken,  refreshToken : $refreshToken"
            )
            true
        } catch (e: Exception) {
            Log.d(ContentValues.TAG, "clearAuthPreference: Logout Fail : ${e.message}")
            false
        }
    }
}