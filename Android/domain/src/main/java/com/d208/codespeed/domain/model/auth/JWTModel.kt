package com.d208.codespeed.domain.model.auth

data class JWTModel(
    val accessToken: String?,
    val refreshToken : String?
)
