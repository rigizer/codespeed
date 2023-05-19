package com.d208.codespeed.data.remote.dto.token

data class JwtResponseDto (
    val accessToken: String?,
    val refreshToken: String?,
    val tokenType: String?,
    val isExist: Boolean?,
    val isLeft: Boolean?
)