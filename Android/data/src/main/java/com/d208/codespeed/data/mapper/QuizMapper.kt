package com.d208.codespeed.data.mapper

import com.d208.codespeed.data.remote.dto.quiz.QuizListResponseDto
import com.d208.codespeed.data.remote.dto.quiz.QuizResultRequestDto
import com.d208.codespeed.data.remote.dto.quiz.QuizResultResponseDto
import com.d208.codespeed.domain.model.quiz.QuizModel
import com.d208.codespeed.domain.model.quiz.QuizResultModel
import com.d208.codespeed.domain.model.quiz.SolveModel

internal fun QuizListResponseDto.toDomain() = QuizModel(
    questionId = this.id,
    question = this.question,
    answer = this.answer,
    comment = this.comment
)

internal fun QuizResultResponseDto.toDomain() = QuizResultModel(
    correctCount = this.correctCount,
    increaseExp = this.increaseExp,
    expList = this.expList,
    currentLevel = this.currentLevel,
    currentExp = this.currentExp
)

internal fun SolveModel.toData() = QuizResultRequestDto(
    questionId = this.questionId,
    answer = this.answer
)