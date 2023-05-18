package com.d208.codespeed.data.remote.interceptor

import android.util.Log
import com.d208.codespeed.data.api.AuthApi
import com.d208.codespeed.data.api.handleApi
import com.d208.codespeed.data.preferences.AuthSharedPreference
import com.d208.codespeed.data.remote.createErrorException
import com.d208.codespeed.data.remote.createErrorResponse
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.onSuccess
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import javax.inject.Inject

/*
   * bearer 토큰 필요한 api 사용시 accessToken유효한지 검사
   * 유효하지 않다면 재발급 api 호출
   * refreshToken이 유효하다면 정상적으로 accessToken재발급 후 기존 api 동작 완료
   * 사용시 주석 풀고 사용하기
*/

private const val TAG = "코스_ BearerInterceptor"

internal class BearerInterceptor @Inject constructor(
    private val authApi: AuthApi,
    private val authSharedPreference: AuthSharedPreference
) : Interceptor {

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        var accessToken = ""
        val request = chain.request()
        val response = chain.proceed(request)
        if (response.code == 400 || response.code == 401 || response.code == 403 || response.code == 500) {

            val requestUrl = request.url.toString()
            val errorResponse = response.body?.string()?.let { createErrorResponse(it) }
            val errorException = createErrorException(requestUrl, response.code, errorResponse)
            if (errorResponse?.code == 401) {
                runBlocking {
                    //토큰 갱신 api 호출
                    handleApi { authApi.tokenRefresh() }
                        .onSuccess {
                            it.result?.let { response ->
                                Log.d("코드스피드", "accessToken: $response")
                                authSharedPreference.accessToken = response.accessToken
                                accessToken = response.accessToken ?: ""
                            }
                        }
                        .onError {
                            authSharedPreference.clearAuthPreference()
                            accessToken = ""
                        }
                }
            } else {
                errorException?.let { throw it }
                return response
            }
            if (accessToken == ""){
                errorException?.let { throw it }
                return response
            }else{
                val newRequest =
                    chain.request().newBuilder().addHeader("Authorization", "Bearer $accessToken").build()
                return chain.proceed(newRequest)
            }
        } else {
            return response
        }
    }
}

