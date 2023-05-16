package com.d208.codespeed.data.api

import com.d208.codespeed.data.remote.dto.BaseResponse
import com.d208.codespeed.data.remote.dto.quiz.QuizListResponseDto
import com.d208.codespeed.data.remote.dto.quiz.QuizResultRequestDto
import com.d208.codespeed.data.remote.dto.quiz.QuizResultResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

internal interface QuizApi {
    // 랜덤 퀴즈 10개 조회 API
    @GET("quiz/random")
    suspend fun getQuizList(): BaseResponse<List<QuizListResponseDto>>

    // 퀴즈 채점 결과 API
    @POST("quiz/result")
    suspend fun getQuizResult(@Body solveList: List<QuizResultRequestDto>): BaseResponse<QuizResultResponseDto>
}