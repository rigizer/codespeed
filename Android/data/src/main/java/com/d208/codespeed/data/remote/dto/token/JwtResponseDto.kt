package com.d208.codespeed.data.remote.dto.token

import com.google.gson.annotations.SerializedName

data class JwtResponseDto (
    @SerializedName("accessToken")
    val accessToken: String?,
    @SerializedName("refreshToken")
    val refreshToken: String?,
    @SerializedName("tokenType")
    val tokenType: String?,
    @SerializedName("isExist")
    val isExist: Boolean?,
    @SerializedName("isLeft")
    val isLeft: Boolean?
)