package com.d208.codespeed.data.api

import com.d208.codespeed.data.remote.dto.BaseResponse
import com.d208.codespeed.data.remote.dto.token.JwtRequestDto
import com.d208.codespeed.data.remote.dto.token.JwtResponseDto
import retrofit2.http.Body
import retrofit2.http.POST

interface TokenApi {
    @POST("members/kakao-login")
    suspend fun getUserInfoByKakao(
        @Body jwtRequestDto: JwtRequestDto
    ): BaseResponse<JwtResponseDto>
}