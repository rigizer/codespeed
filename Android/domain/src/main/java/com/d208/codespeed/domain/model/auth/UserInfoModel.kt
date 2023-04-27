package com.d208.codespeed.domain.model.auth

data class UserInfoModel(
    val accessToken: String?,
    val refreshToken: String?,
    val tokenType: String?,
    val isExist: Boolean?
)
