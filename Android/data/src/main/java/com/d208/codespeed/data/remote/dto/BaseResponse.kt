package com.d208.codespeed.data.remote.dto

import com.google.gson.annotations.SerializedName

data class BaseResponse<T>(
    @SerializedName("statusCode")
    val code: Int,
    @SerializedName("statusMessage")
    val message: String? = "",
    @SerializedName("data")
    val result: T,
    @SerializedName("statusName")
    val name: String,
    val timestamp: Long
)

data class ErrorResponse(
    @SerializedName("code")
    val code: Int,
    @SerializedName("message")
    val message: String?
)