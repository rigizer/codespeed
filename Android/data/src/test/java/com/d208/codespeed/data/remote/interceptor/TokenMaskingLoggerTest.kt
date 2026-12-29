package com.d208.codespeed.data.remote.interceptor

import org.junit.Assert.assertEquals
import org.junit.Test

class TokenMaskingLoggerTest {
    @Test
    fun maskTokens_hidesOnlyTokenValues() {
        val body = """{"accessToken":"a.b.c","refreshToken" : "d.e.f","fcmToken":"g:h","tokenType":"Bearer"}"""

        assertEquals(
            """{"accessToken":"***","refreshToken":"***","fcmToken":"***","tokenType":"Bearer"}""",
            maskTokens(body)
        )
    }
}
