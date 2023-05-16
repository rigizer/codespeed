package com.d208.codespeed.domain.model.interview

data class InterViewResultModel(
    val questionId: Int,
    val correct: Boolean,
    val solution: String
)
