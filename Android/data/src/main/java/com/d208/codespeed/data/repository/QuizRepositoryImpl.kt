package com.d208.codespeed.data.repository

import com.d208.codespeed.data.api.QuizApi
import com.d208.codespeed.data.api.handleApi
import com.d208.codespeed.data.mapper.toData
import com.d208.codespeed.data.mapper.toDomain
import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.quiz.QuizModel
import com.d208.codespeed.domain.model.quiz.QuizResultModel
import com.d208.codespeed.domain.model.quiz.SolveModel
import com.d208.codespeed.domain.repository.QuizRepository
import javax.inject.Inject

internal class QuizRepositoryImpl @Inject constructor(
    private val quizApi: QuizApi
) : QuizRepository {
    override suspend fun getQuizList(): NetworkResult<List<QuizModel>> {
        return handleApi {
            quizApi.getQuizList().result.map { it.toDomain() }
        }
    }

    override suspend fun getQuizResult(solveList: MutableList<SolveModel>): NetworkResult<QuizResultModel> {
        return handleApi {
            quizApi.getQuizResult(solveList.map { it.toData() }).result.toDomain()
        }
    }


}