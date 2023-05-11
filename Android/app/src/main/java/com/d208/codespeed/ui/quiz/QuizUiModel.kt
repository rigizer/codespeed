package com.d208.codespeed.ui.quiz

import com.d208.codespeed.domain.model.quiz.QuizModel

data class QuizUiModel(
    val questionId: Int,
    val question: String,
    val answer: Int,
    val explanation: String
)

fun QuizModel.toUi() = QuizUiModel(
    questionId = this.questionId,
    question = this.question,
    answer = this.answer,
    explanation = this.comment
)

data class SolveUiModel(
    val questionId: Int,
    val answer: Int
)

data class QuizResultUiModel(
    val correctCount: Int,
    val increaseScore: Int,
    var level: Int,
    val currentExp: Int,
    val expList: List<Int>,
    val grade: String,
)