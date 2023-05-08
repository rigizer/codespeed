package com.d208.codespeed.data.remote.dto.interview

import com.google.gson.annotations.SerializedName

data class GetInterviewResultRequestDto(
    val questionId: Int,
    @SerializedName("memberAnswer") val answer: String,
    val facialScore: Int
)
