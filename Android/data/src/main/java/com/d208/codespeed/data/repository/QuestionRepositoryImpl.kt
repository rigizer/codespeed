package com.d208.codespeed.data.repository

import com.d208.codespeed.data.api.QuestionApi
import com.d208.codespeed.data.api.handleApi
import com.d208.codespeed.data.mapper.toDomain
import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.question.BestQuestionModel
import com.d208.codespeed.domain.repository.QuestionRepository
import javax.inject.Inject

internal class QuestionRepositoryImpl @Inject constructor(
    private val questionApi: QuestionApi
) : QuestionRepository{
    override suspend fun getBestQuestionList(): NetworkResult<List<BestQuestionModel>> {
        return handleApi {
            questionApi.getBestQuestionList().result.map { it.toDomain() }
        }
    }
}