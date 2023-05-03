package com.d208.codespeed.data.remote.dto.auth

data class GetJwtResponseDto(
    val accessToken: String,
    val refreshToken: String
)
