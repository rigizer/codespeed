package com.d208.codespeed.data.remote.dto.auth

import okhttp3.MultipartBody

data class UserInfoRequestDto (
    val nickname: String?,
    val isBasicProfile: Boolean
)