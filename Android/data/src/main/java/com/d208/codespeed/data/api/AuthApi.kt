package com.d208.codespeed.data.api

import com.d208.codespeed.data.remote.dto.BaseResponse
import com.d208.codespeed.data.remote.dto.auth.GetJwtResponseDto
import com.d208.codespeed.data.remote.dto.auth.GetUserInfoResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

internal interface AuthApi {
    // 예시용 URL임!!
    @POST("/auth/jwt")
    suspend fun getJwtByKakao(
        @Body accessToken : String
    ) : BaseResponse<GetJwtResponseDto>

    @POST("/auth/refresh")
    suspend fun tokenRefresh(
        @Body refreshToken : String
    ): BaseResponse<GetJwtResponseDto>

    @GET("members/kakao-login")
    suspend fun getUserInfoByKakao(
        @Query("accessToken") accessToken: String
    ): BaseResponse<GetUserInfoResponseDto>

}