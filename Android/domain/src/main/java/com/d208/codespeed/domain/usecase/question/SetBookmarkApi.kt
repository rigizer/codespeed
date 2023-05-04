package com.d208.codespeed.domain.usecase.question

import com.d208.codespeed.domain.repository.QuestionRepository
import javax.inject.Inject

class SetBookmarkApi @Inject constructor(
    private val questionRepository: QuestionRepository
) {
    suspend operator fun invoke(id: Int) = questionRepository.setBookmark(id)
}