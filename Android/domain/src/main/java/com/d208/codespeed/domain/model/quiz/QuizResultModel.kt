package com.d208.codespeed.domain.model.quiz

data class QuizResultModel(
    val correctCount: Int,
    val increaseExp: Int,
    val expList: List<Int>,
    val currentLevel: Int,
    val currentExp: Int
)
