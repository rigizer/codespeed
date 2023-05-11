package com.d208.codespeed.data.api

import com.d208.codespeed.data.remote.dto.BaseResponse
import com.d208.codespeed.data.remote.dto.token.JwtRequestDto
import com.d208.codespeed.data.remote.dto.token.JwtResponseDto
import retrofit2.http.Body
import retrofit2.http.POST

internal interface TokenApi {
    // 카카오 로그인 후 jwt token 받아오기
    @POST("members/kakao-login")
    suspend fun getJwtByKakaoAPI(
        @Body jwtRequestDto: JwtRequestDto
    ): BaseResponse<JwtResponseDto>

    // 구글 로그인 후 jwt token 받아오기
    @POST("members/google-login")
    suspend fun getJwtByGoogleAPI(
        @Body jwtRequestDto: JwtRequestDto
    ): BaseResponse<JwtResponseDto>
}