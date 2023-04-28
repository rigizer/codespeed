package com.d208.codespeed.data.api

import com.d208.codespeed.data.remote.dto.BaseResponse
import com.d208.codespeed.data.remote.dto.auth.GetJwtResponseDto
import retrofit2.http.Body
import retrofit2.http.POST

internal interface AuthApi {
    // 예시용 URL임!!
    @POST("/auth/refresh")
    suspend fun tokenRefresh(
        @Body refreshToken : String
    ): BaseResponse<GetJwtResponseDto>
}