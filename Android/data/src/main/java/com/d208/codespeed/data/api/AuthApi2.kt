package com.d208.codespeed.data.api

import com.d208.codespeed.data.remote.dto.BaseResponse
import com.d208.codespeed.data.remote.dto.auth.UserInfoRequestDto
import okhttp3.MultipartBody
import retrofit2.http.*

interface AuthApi2 {
    @GET("members/nickname/{nickname}/exists")
    suspend fun chkNickname(
        @Query("nickname") nickname: String
    ): BaseResponse<Boolean>

    @Multipart
    @PUT("members/profile")
    suspend fun changeUserInfo(
        @Part profileImg: MultipartBody.Part?,
        @Part("profileRequestDTO") userInfo: UserInfoRequestDto
    ):BaseResponse<Boolean>
}