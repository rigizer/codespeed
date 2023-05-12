package com.d208.codespeed.data.remote.dto.quiz

import com.google.gson.annotations.SerializedName

data class QuizResultResponseDto(
    @SerializedName("correctCnt") val correctCount: Int,
    @SerializedName("expIncrease") val increaseExp: Int,
    @SerializedName("expMax") val expList: List<Int>,
    val currentLevel: Int,
    val currentExp: Int
)
