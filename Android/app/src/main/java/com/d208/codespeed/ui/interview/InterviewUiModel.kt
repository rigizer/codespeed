package com.d208.codespeed.ui.interview

import com.d208.codespeed.domain.model.interview.InterViewResultModel
import com.d208.codespeed.domain.model.interview.InterviewModel

data class InterviewAnswerUiModel(
    val questionId: Int,
    val answer: String,
    val facialScore: Int
)

data class InterviewResultUiModel(
    val questionId: Int,
    val solution: String,
    val answer: Boolean
)

data class InterviewDetailUiModel(
    val question: String,
    val solution: String,
    val answer: Boolean
)

fun InterViewResultModel.toUi() = InterviewResultUiModel(
    questionId = this.questionId,
    solution = this.solution,
    answer = this.correct,
)

fun InterviewAnswerUiModel.toDomain() = InterviewModel(
    questionId = this.questionId,
    answer = this.answer,
    facialScore = this.facialScore
)