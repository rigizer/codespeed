package com.d208.codespeed.data.remote.interceptor

import com.d208.codespeed.data.api.AuthApi
import com.d208.codespeed.data.api.handleApi
import com.d208.codespeed.data.preferences.AuthSharedPreference
import com.d208.codespeed.data.remote.createErrorException
import com.d208.codespeed.data.remote.createErrorResponse
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.onSuccess
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.io.IOException
import javax.inject.Inject

/*
   * bearer 토큰 필요한 api 사용시 accessToken유효한지 검사
   * 유효하지 않다면 재발급 api 호출
   * refreshToken이 유효하다면 정상적으로 accessToken재발급 후 기존 api 동작 완료
   * 사용시 주석 풀고 사용하기
*/

internal class BearerInterceptor @Inject constructor(
    private val authApi: AuthApi,
    private val authSharedPreference: AuthSharedPreference
) : Interceptor {

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        var accessToken = ""
        val request = chain.request()
        val response = chain.proceed(request)
        if (response.code == 400 || response.code == 401 || response.code == 403 || response.code == 404 || response.code == 500) {

            val requestUrl = request.url.toString()
            val responseBody = response.body
            val contentType = responseBody?.contentType()
            val bodyString = responseBody?.string() ?: ""
            val errorResponse = createErrorResponse(bodyString)
            // 본문은 한 번만 읽을 수 있으므로 호출한 쪽에서 다시 읽을 수 있도록 복원
            val restoredResponse = response.newBuilder()
                .body(bodyString.toResponseBody(contentType))
                .build()
            val errorException = createErrorException(requestUrl, response.code, errorResponse)
            if (errorResponse?.code == 401) {
                runBlocking {
                    //토큰 갱신 api 호출
                    handleApi { authApi.tokenRefresh() }
                        .onSuccess {
                            it.result?.let { response ->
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
                return restoredResponse
            }
            if (accessToken == ""){
                errorException?.let { throw it }
                return restoredResponse
            }else{
                val newRequest =
                    chain.request().newBuilder().header("Authorization", "Bearer $accessToken").build()
                return chain.proceed(newRequest)
            }
        } else {
            return response
        }
    }
}

