package com.d208.codespeed.domain.repository

import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.quiz.QuizModel
import com.d208.codespeed.domain.model.quiz.QuizResultModel
import com.d208.codespeed.domain.model.quiz.SolveModel

interface QuizRepository {
    suspend fun getQuizList(): NetworkResult<List<QuizModel>>
    suspend fun getQuizResult(solveList: MutableList<SolveModel>): NetworkResult<QuizResultModel>
}