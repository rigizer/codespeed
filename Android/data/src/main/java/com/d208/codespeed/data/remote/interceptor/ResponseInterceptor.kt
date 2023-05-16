package com.d208.codespeed.data.remote.interceptor

import android.util.Log
import com.d208.codespeed.data.api.handleApi
import com.d208.codespeed.data.remote.createErrorException
import com.d208.codespeed.data.remote.createErrorResponse
import okhttp3.Interceptor
import okhttp3.Response

internal class ResponseInterceptor: Interceptor{
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)

        return if (response.code == 400 || response.code == 403 || response.code == 500) {
//            Log.d("코드스피드", "intercept: ${response.body?.string()}")
            val requestUrl = request.url.toString()
            val errorResponse = response.body?.string()?.let { createErrorResponse(it) }
            val errorException = createErrorException(requestUrl, response.code, errorResponse)
            Log.d("코드스피드", "intercept2: ${errorResponse?.code} ${response.code}")
            errorException?.let { throw it }
            response
        } else {
            Log.d("코드스피드", "intercept: $response")
            response
        }
    }
}