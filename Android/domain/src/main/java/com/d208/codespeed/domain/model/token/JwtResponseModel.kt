package com.d208.codespeed.domain.model.token

data class JwtResponseModel (
    val accessToken: String?,
    val refreshToken: String?,
    val tokenType: String?,
    val isExist: Boolean?,
    val isLeft: Boolean?
)