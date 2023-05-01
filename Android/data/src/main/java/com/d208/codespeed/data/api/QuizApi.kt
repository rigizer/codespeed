package com.d208.codespeed.data.api

import com.d208.codespeed.data.remote.dto.BaseResponse
import com.d208.codespeed.data.remote.dto.quiz.QuizListResponseDto
import retrofit2.http.GET

internal interface QuizApi {
    // 랜덤 퀴즈 10개 조회 Api
    @GET("api/v1/quiz/random")
    suspend fun getQuizList(): BaseResponse<List<QuizListResponseDto>>
}