package com.d208.codespeed.data.repository

import com.d208.codespeed.data.api.QuestionApi
import com.d208.codespeed.data.api.handleApi
import com.d208.codespeed.data.mapper.toDomain
import com.d208.codespeed.data.remote.dto.question.AddQuestionRequestDto
import com.d208.codespeed.data.remote.dto.question.WriteAnswerRequestDto
import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.question.BestAnswerModel
import com.d208.codespeed.domain.model.question.BestQuestionModel
import com.d208.codespeed.domain.model.question.QuestionDetailModel
import com.d208.codespeed.domain.model.question.ScrapModel
import com.d208.codespeed.domain.model.question.*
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

    override suspend fun addQuestion(category: Int, title: String): NetworkResult<Int> {
        return handleApi {
            questionApi.addQuestion(
                AddQuestionRequestDto(category, title)
            ).result
        }
    }

    override suspend fun getQuestionDetail(id: Int): NetworkResult<QuestionDetailModel> {
        return handleApi {
            questionApi.getQuestionDetail(id).result.toDomain()
        }
    }

    override suspend fun setBookmark(id: Int): NetworkResult<Boolean> {
        return handleApi {
            questionApi.setBookMark(id).result
        }
    }

    override suspend fun setQuestionRecommend(id: Int): NetworkResult<Boolean> {
        return handleApi {
            questionApi.setQuestionRecommend(id).result
        }
    }

    override suspend fun getBestAnswer(questionId: Int): NetworkResult<BestAnswerModel?> {
        return handleApi {
            questionApi.getBestAnswer(questionId).result?.toDomain()
        }
    }

    override suspend fun getQuestionList(
        page: Int,
        rowPerPage: Int,
        orderBy: Int,
        categoryFilter: String
    ): NetworkResult<QuestionModel> {
        return handleApi {
            questionApi.getQuestionList(
                page, rowPerPage, orderBy, categoryFilter
            ).result.toDomain()
        }
    }

    override suspend fun getAnswerList(
        questionId: Int,
        page: Int,
        rowPerPage: Int
    ): NetworkResult<AnswerModel> {
        return handleApi {
            questionApi.getAnswerList(
                questionId, page, rowPerPage
            ).result.toDomain()
        }
    }

    override suspend fun setAnswerRecommend(id: Int): NetworkResult<Boolean> {
        return handleApi {
            questionApi.setAnswerRecommend(id).result
        }
    }

    override suspend fun writeAnswer(questionId: Int, content: String): NetworkResult<String> {
        return handleApi {
            questionApi.writeAnswer(
                WriteAnswerRequestDto(questionId, content)
            ).result
        }
    }

    override suspend fun getScrap(page: Int, rowPerPage: Int): NetworkResult<ScrapModel> {
        return handleApi {
            questionApi.getScrap(page, rowPerPage).result.toDomain()
        }
    }
}

