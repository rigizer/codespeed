package com.d208.codespeed.data.api

import com.d208.codespeed.data.remote.dto.BaseResponse
import com.d208.codespeed.data.remote.dto.question.*
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

internal interface QuestionApi {
    // best 질문 받아오기
    @GET("question/best-question")
    suspend fun getBestQuestionList() : BaseResponse<List<BestQuestionResponseDto>>

    // 질문 작성하기
    @POST("question")
    suspend fun addQuestion(
        @Body addQuestionRequestDto: AddQuestionRequestDto
    ): BaseResponse<Int>

    // 질문 상세 페이지
    @GET("question/{id}")
    suspend fun getQuestionDetail(
        @Path("id") id: Int
    ): BaseResponse<QuestionDetailResponseDto>

    // 질문 북마크
    @GET("question/bookmark/{id}")
    suspend fun setBookMark(
        @Path("id") id: Int
    ): BaseResponse<Boolean>

    // 질문 추천해요
    @GET("question/like/{id}")
    suspend fun setQuestionRecommend(
        @Path("id") id: Int
    ): BaseResponse<Boolean>

    // 질문 상세 페이지 베스트 답변
    @GET("answer/best-answer/{questionId}")
    suspend fun getBestAnswer(
        @Path("questionId") questionId: Int
    ): BaseResponse<BestAnswerResponseDto?>

    // 질문 리스트 띄우기
    @GET("question/list/{page}/{rowPerPage}/{orderBy}/{categoryFilter}")
    suspend fun getQuestionList(
        @Path("page") page: Int,
        @Path("rowPerPage") rowPerPage: Int,
        @Path("orderBy") orderBy: Int,
        @Path("categoryFilter") categoryFilter: String
    ): BaseResponse<QuestionResponseDto>

    // 답변 리스트 띄우기
    @GET("answer/{questionId}/list/{page}/{rowPerPage}")
    suspend fun getAnswerList(
        @Path("questionId") questionId: Int,
        @Path("page") page: Int,
        @Path("rowPerPage") rowPerPage: Int
    ): BaseResponse<AnswerResponseDto>

    // 답변 좋아요
    @GET("answer/like/{id}")
    suspend fun setAnswerRecommend(
        @Path("id") id: Int
    ): BaseResponse<Boolean>

    // 답변 작성
    @POST("answer")
    suspend fun writeAnswer(
        @Body writeAnswerRequestDto: WriteAnswerRequestDto
    ): BaseResponse<String>

    // 스크랩 목록
    @GET("question/bookmark/{page}/{rowPerPage}")
    suspend fun getScrap(
        @Path("page") page: Int,
        @Path("rowPerPage") rowPerPage: Int
    ): BaseResponse<ScrapResponseDto>
}