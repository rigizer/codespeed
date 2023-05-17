package com.d208.codespeed.domain.usecase.question

import com.d208.codespeed.domain.repository.QuestionRepository
import javax.inject.Inject

class GetAnswerListApi @Inject constructor(
    private val questionRepository: QuestionRepository
) {
    suspend operator fun invoke(
        questionId: Int,
        page: Int,
        rowPerPage: Int
    ) = questionRepository.getAnswerList(questionId, page, rowPerPage)
}