package com.d208.codespeed.data.remote.dto.quiz

import com.google.gson.annotations.SerializedName

data class QuizResultRequestDto(
    @SerializedName("quizId") val questionId: Int,
    @SerializedName("memberAnswer") val answer: Int
)
