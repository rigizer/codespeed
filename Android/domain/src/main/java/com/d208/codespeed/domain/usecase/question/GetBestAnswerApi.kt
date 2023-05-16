package com.d208.codespeed.domain.usecase.question

import com.d208.codespeed.domain.repository.QuestionRepository
import javax.inject.Inject

class GetBestAnswerApi @Inject constructor(
    private val questionRepository: QuestionRepository
) {
    suspend operator fun invoke(questionId: Int) = questionRepository.getBestAnswer(questionId)
}