package com.d208.codespeed.domain.usecase.question

import com.d208.codespeed.domain.repository.QuestionRepository
import javax.inject.Inject

class AddQuestionApi @Inject constructor(
    private val questionRepository: QuestionRepository
) {
    suspend operator fun invoke(
        category: Int,
        title: String
    ) = questionRepository.addQuestion(category, title)
}