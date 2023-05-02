package com.d208.codespeed.data.mapper

import com.d208.codespeed.data.remote.dto.quiz.QuizListResponseDto
import com.d208.codespeed.domain.model.quiz.QuizModel

internal fun QuizListResponseDto.toDomain() = QuizModel(
    questionId = this.id,
    question = this.question,
    answer = this.answer,
    comment = this.comment
)