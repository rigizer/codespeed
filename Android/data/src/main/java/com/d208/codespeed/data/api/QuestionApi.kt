package com.d208.codespeed.data.api

import com.d208.codespeed.data.remote.dto.BaseResponse
import com.d208.codespeed.data.remote.dto.question.AddQuestionRequestDto
import com.d208.codespeed.data.remote.dto.question.BestQuestionResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

internal interface QuestionApi {
    // best 질문 받아오기
    @GET("question/best-question")
    suspend fun getBestQuestionList() : BaseResponse<List<BestQuestionResponseDto>>

    // 질문 작성하기
    @POST("question")
    suspend fun addQuestion(
        @Body addQuestionRequestDto: AddQuestionRequestDto
    ): BaseResponse<Int>
}