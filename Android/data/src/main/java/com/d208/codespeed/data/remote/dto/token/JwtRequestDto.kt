package com.d208.codespeed.data.remote.dto.token

data class JwtRequestDto(
    val accessToken: String,
    val fcmToken: String
)
