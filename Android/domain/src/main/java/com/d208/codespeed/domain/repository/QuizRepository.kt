package com.d208.codespeed.domain.repository

import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.quiz.QuizModel

interface QuizRepository {
    suspend fun getQuizList(): NetworkResult<List<QuizModel>>
}