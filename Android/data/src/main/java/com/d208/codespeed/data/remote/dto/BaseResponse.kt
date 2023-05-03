package com.d208.codespeed.data.remote.dto

import com.google.gson.annotations.SerializedName

data class BaseResponse<T>(
    @SerializedName("status")
    val code: Int,
    @SerializedName("message")
    val message: String? = "",
    @SerializedName("data")
    val result: T,
    @SerializedName("statusName")
    val name: String,
    val timestamp: Long
)

data class ErrorResponse(
    @SerializedName("status")
    val code: Int,
    @SerializedName("message")
    val message: String?,
    val statusName: String?,
    val timestamp: Long
)