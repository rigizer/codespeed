package com.d208.codespeed.data.remote.dto.auth

data class GetUserInfoResponseDto(
    val accessToken: String?,
    val refreshToken: String?,
    val tokenType: String?,
    val isExist: Boolean?
)
