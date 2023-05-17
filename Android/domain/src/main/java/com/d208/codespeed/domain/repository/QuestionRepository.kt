package com.d208.codespeed.domain.repository

import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.question.BestAnswerModel
import com.d208.codespeed.domain.model.question.BestQuestionModel
import com.d208.codespeed.domain.model.question.QuestionDetailModel
import com.d208.codespeed.domain.model.question.ScrapModel

interface QuestionRepository {
    suspend fun getBestQuestionList(): NetworkResult<List<BestQuestionModel>>
    suspend fun addQuestion(category: Int, title: String): NetworkResult<Int>
    suspend fun getQuestionDetail(id: Int): NetworkResult<QuestionDetailModel>
    suspend fun setBookmark(id: Int): NetworkResult<Boolean>
    suspend fun setRecommend(id: Int): NetworkResult<Boolean>
    suspend fun getBestAnswer(questionId: Int): NetworkResult<BestAnswerModel>
    suspend fun getScrap(page: Int, rowPerPage: Int): NetworkResult<ScrapModel>
}