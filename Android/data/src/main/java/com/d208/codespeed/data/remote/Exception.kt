package com.d208.codespeed.data.remote

import com.d208.codespeed.data.remote.dto.ErrorResponse
import com.google.gson.Gson
import java.io.IOException

// 커스텀 예외 처리
class ServerNotFoundException(e: Throwable?, code : Int, msg: String?) : IOException(e) // 서버 못찾음
class InternalServerErrorException(e: Throwable?, code : Int, msg: String?) : IOException(e) // 서버 내부 에러
class TokenExpiredException(e: Throwable?, code : Int, msg: String?) : IOException(e) // Refresh 토큰 만료 에러



// 예외 응답 찾기
fun createErrorResponse(responseBodyString: String): ErrorResponse? =
    try {
        Gson().newBuilder().create().getAdapter(ErrorResponse::class.java)
            .fromJson(responseBodyString)
    } catch (e: Exception) {
        null
    }


// 예외 생성
fun createErrorException(
    url: String?,
    httpCode: Int,
    errorResponse: ErrorResponse?
): Exception? =
    when (errorResponse?.code) {
        // 에러코드마다 수정
        else -> {
            when (httpCode) {
                401 -> TokenExpiredException(Throwable(errorResponse?.message), 401, url)
                404 -> ServerNotFoundException(Throwable(errorResponse?.message), 404, url)
                500 -> InternalServerErrorException(Throwable(errorResponse?.message), 500, url)
                else -> null
            }
        }
    }