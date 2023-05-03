package com.d208.codespeed.data.mapper

import com.d208.codespeed.data.remote.dto.question.BestQuestionResponseDto
import com.d208.codespeed.domain.model.question.BestQuestionModel

internal fun BestQuestionResponseDto.toDomain() = BestQuestionModel(
    categoryId = this.categoryId,
    title = this.title,
    questionId = this.questionId
)