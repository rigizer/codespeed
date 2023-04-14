package com.d208.codespeed.data.remote.dto.auth

import com.google.gson.annotations.SerializedName

data class GetJwtResponseDto(
    @SerializedName("accessToken")
    val accessToken : String?,
    val refreshToken : String?
)
