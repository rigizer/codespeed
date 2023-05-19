package com.d208.codespeed.data.remote.interceptor

import com.d208.codespeed.data.preferences.AuthSharedPreference
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okio.IOException
import javax.inject.Inject

internal class AuthRefreshInterceptor @Inject constructor(
    private val authSharedPreference: AuthSharedPreference
): Interceptor {
    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val builder: Request.Builder = chain.request().newBuilder()

        var refreshToken = ""
        runBlocking {
            authSharedPreference.refreshToken?.let {
                refreshToken = "Bearer $it"
            }
        }

        builder.addHeader("Authorization", refreshToken)
        return chain.proceed(builder.build())
    }
}