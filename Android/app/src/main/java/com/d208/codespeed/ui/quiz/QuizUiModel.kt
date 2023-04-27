package com.d208.codespeed.ui.quiz

data class QuizUiModel(
    val questionId: Int,
    val question: String,
    val answer: Int,
    val explanation: String
)

data class SolveUiModel(
    val questionId: Int,
    val answer: Int
)