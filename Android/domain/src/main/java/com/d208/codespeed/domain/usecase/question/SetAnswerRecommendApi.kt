package com.d208.codespeed.domain.usecase.question

import com.d208.codespeed.domain.repository.QuestionRepository
import javax.inject.Inject

class SetAnswerRecommendApi @Inject constructor(
    private val questionRepository: QuestionRepository
) {
    suspend operator fun invoke(id: Int) = questionRepository.setAnswerRecommend(id)
}