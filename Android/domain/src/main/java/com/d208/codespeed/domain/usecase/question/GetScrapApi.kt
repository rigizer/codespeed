package com.d208.codespeed.domain.usecase.question

import com.d208.codespeed.domain.repository.QuestionRepository
import javax.inject.Inject

class GetScrapApi @Inject constructor(
    private val questionRepository: QuestionRepository
) {
    suspend operator fun invoke(page: Int, rowPerPage: Int) = questionRepository.getScrap(page, rowPerPage)
}