package com.d208.codespeed.data.remote.dto.user

data class UserInfoResponseDto(
    val nickname: String,
    val profileImg: String?,
    val level: Int,
    val exp: Int,
    val email: String,
    val isLeft: Boolean,
    val provider: String,
)
