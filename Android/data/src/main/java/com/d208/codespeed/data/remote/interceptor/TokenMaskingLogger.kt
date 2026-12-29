package com.d208.codespeed.data.remote.interceptor

import okhttp3.logging.HttpLoggingInterceptor

/**
 * 로그인, 재발급, 로그아웃의 요청/응답 본문에 담긴 토큰을 가리고 출력하는 HTTP 로거
 * */
internal class TokenMaskingLogger : HttpLoggingInterceptor.Logger {
    override fun log(message: String) {
        HttpLoggingInterceptor.Logger.DEFAULT.log(maskTokens(message))
    }
}

private val TOKEN_FIELD = Regex("\"(accessToken|refreshToken|fcmToken)\"\\s*:\\s*\"[^\"]*\"")

internal fun maskTokens(message: String): String =
    TOKEN_FIELD.replace(message) { "\"${it.groupValues[1]}\":\"***\"" }
