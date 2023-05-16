package com.d208.codespeed.ui.quiz

import com.d208.codespeed.domain.model.quiz.QuizModel
import com.d208.codespeed.domain.model.quiz.QuizResultModel
import com.d208.codespeed.domain.model.quiz.SolveModel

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

data class QuizResultUiModel(
    val increaseScore: Int,
    var level: Int,
    val currentExp: Int,
    val expList: List<Int>,
    val isInitExp: Boolean
)

data class ScoreUiModel(
    val correctCount:Int,
    val increaseExp:Int
)

fun QuizModel.toUi() = QuizUiModel(
    questionId = this.questionId,
    question = this.question,
    answer = this.answer,
    explanation = this.comment
)

fun SolveUiModel.toDomain() = SolveModel(
    questionId = this.questionId,
    answer = this.answer
)

fun QuizResultModel.toScoreUi() = ScoreUiModel(
    correctCount = this.correctCount,
    increaseExp = this.increaseExp
)

fun QuizResultModel.toUi() = QuizResultUiModel(
    increaseScore = this.increaseExp,
    level = this.currentLevel,
    currentExp = this.currentExp,
    expList = this.expList,
    isInitExp = true
)

