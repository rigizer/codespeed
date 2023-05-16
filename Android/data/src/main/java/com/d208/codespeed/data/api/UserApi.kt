package com.d208.codespeed.data.api

import com.d208.codespeed.data.remote.dto.BaseResponse
import com.d208.codespeed.data.remote.dto.user.LogoutRequestDto
import com.d208.codespeed.data.remote.dto.user.UserInfoRequestDto
import com.d208.codespeed.data.remote.dto.user.UserInfoResponseDto
import okhttp3.MultipartBody
import retrofit2.http.*

interface UserApi {
    // 유저 정보 조회 API
    @GET("members/info")
    suspend fun getUserInfo(): BaseResponse<UserInfoResponseDto>

    // 닉네임 중복체크 API
    @GET("members/nickname/{nickname}/exists")
    suspend fun chkNickname(
        @Query("nickname") nickname: String
    ): BaseResponse<Boolean>

    // 회원 정보 수정 API
    @Multipart
    @PUT("members/profile")
    suspend fun changeUserInfo(
        @Part profileImg: MultipartBody.Part?,
        @Part("profileRequestDTO") userInfo: UserInfoRequestDto
    ): BaseResponse<Boolean>


    // 로그아웃 API
    @POST("members/logout")
    suspend fun logout(
        @Body logoutRequestDto: LogoutRequestDto
    ): BaseResponse<Boolean>

    // 회원탈퇴 API
    @DELETE("members/withdrawal")
    suspend fun deleteAccount(): BaseResponse<Int>
}