package com.d208.codespeed.data.api

import com.d208.codespeed.data.remote.dto.BaseResponse
import com.d208.codespeed.data.remote.dto.token.JwtResponseDto
import retrofit2.http.GET

interface AuthApi {
    @GET("members/reissue")
    suspend fun tokenRefresh(): BaseResponse<JwtResponseDto>
}