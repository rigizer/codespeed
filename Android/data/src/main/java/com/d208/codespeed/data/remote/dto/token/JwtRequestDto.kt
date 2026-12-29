package com.d208.codespeed.data.remote.dto.token

import com.google.gson.annotations.SerializedName

data class JwtRequestDto(
    @SerializedName("accessToken")
    val accessToken: String,
    @SerializedName("fcmToken")
    val fcmToken: String
)
