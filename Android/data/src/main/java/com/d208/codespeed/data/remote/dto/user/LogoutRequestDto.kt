package com.d208.codespeed.data.remote.dto.user

data class LogoutRequestDto(
    val accessToken: String,
    val refreshToken: String
)
