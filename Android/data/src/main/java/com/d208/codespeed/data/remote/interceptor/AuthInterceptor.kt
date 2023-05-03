package com.d208.codespeed.data.remote.interceptor

import com.d208.codespeed.data.preferences.AuthSharedPreference
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import javax.inject.Inject

/**
 * 헤더에 토큰을 달아주기 위함
 * @param - authSharedPreference AccessToken을 가져오기 위함
 * */
internal class AuthInterceptor @Inject constructor(
    private val authSharedPreference: AuthSharedPreference
): Interceptor {
    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val builder: Request.Builder = chain.request().newBuilder()

        var jwtToken = ""
        runBlocking {
            authSharedPreference.accessToken?.let {
                jwtToken = "Bearer $it"
            }
        }

        builder.addHeader("Authorization", jwtToken)
        return chain.proceed(builder.build())
    }
}