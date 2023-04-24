package com.d208.codespeed.domain.repository

import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.question.BestQuestionModel

interface QuestionRepository {
    suspend fun getBestQuestionList() : NetworkResult<List<BestQuestionModel>>
}