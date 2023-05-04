package com.d208.codespeed.domain.usecase.quiz

import com.d208.codespeed.domain.repository.QuizRepository
import javax.inject.Inject

class GetQuizListUseCase @Inject constructor(
    private val quizRepository: QuizRepository
) {
    suspend operator fun invoke() = quizRepository.getQuizList()
}