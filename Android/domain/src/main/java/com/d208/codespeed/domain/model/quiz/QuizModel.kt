package com.d208.codespeed.domain.model.quiz

data class QuizModel(
    val questionId: Int,
    val question: String,
    val answer: Int,
    val comment: String
)
