package com.d208.codespeed.data.remote.dto.quiz

data class QuizListResponseDto (
    val id: Int,
    val question: String,
    val answer: Int,
    val comment: String
)