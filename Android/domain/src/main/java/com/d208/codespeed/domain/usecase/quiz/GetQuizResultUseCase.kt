package com.d208.codespeed.domain.usecase.quiz

import com.d208.codespeed.domain.model.quiz.SolveModel
import com.d208.codespeed.domain.repository.QuizRepository
import javax.inject.Inject

class GetQuizResultUseCase @Inject constructor(
    private val quizRepository: QuizRepository
) {
    suspend operator fun invoke(solveList: MutableList<SolveModel>) = quizRepository.getQuizResult(solveList)
}