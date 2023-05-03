package com.d208.codespeed.domain.model.interview

data class InterViewResultModel(
    val questionId: Int,
    val isCorrect: Boolean,
    val solution: String
)
