package com.d208.codespeed.domain.usecase.question

import com.d208.codespeed.domain.repository.QuestionRepository
import javax.inject.Inject

class GetQuestionListApi @Inject constructor(
    private val questionRepository: QuestionRepository
) {
    suspend operator fun invoke(
        page: Int,
        rowPerPage: Int,
        orderBy: Int,
        categoryFilter: String
    ) = questionRepository.getQuestionList(page, rowPerPage, orderBy, categoryFilter)
}