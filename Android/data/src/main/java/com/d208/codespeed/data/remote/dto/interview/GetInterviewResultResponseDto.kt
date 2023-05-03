package com.d208.codespeed.data.remote.dto.interview

import com.google.gson.annotations.SerializedName

data class GetInterviewResultResponseDto(
    val questionId: Int,
    val isCorrect: Boolean,
    @SerializedName("comment") val solution: String
)
