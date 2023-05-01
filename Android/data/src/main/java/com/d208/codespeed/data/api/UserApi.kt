package com.d208.codespeed.data.api

import com.d208.codespeed.data.remote.dto.BaseResponse
import com.d208.codespeed.data.remote.dto.user.UserInfoResponseDto
import retrofit2.http.GET

interface UserApi {
    // 유저 정보 조회 API
    @GET("members/info")
    suspend fun getUserInfo(): BaseResponse<UserInfoResponseDto>
}