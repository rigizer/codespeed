package com.d208.codespeed.data.api

import com.d208.codespeed.data.remote.dto.BaseResponse
import com.d208.codespeed.data.remote.dto.interview.*
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

internal interface InterviewApi {
    // TTS 음성 파일 주소 Api
    @GET("naver/clova-voice/{content}")
    suspend fun getVoice(@Path("content") text: String): BaseResponse<GetVoiceResponseDto>

    @POST("interview/result")
    suspend fun getInterviewResult(@Body interviewResultRequestDto: List<GetInterviewResultRequestDto>): BaseResponse<List<GetInterviewResultResponseDto>>

    @GET("interview/random")
    suspend fun getInterviewQuestion(): BaseResponse<List<InterviewQuestionResponseDto>>

    @GET("interview/history/{page}/{rowPerPage}")
    suspend fun getInterviewHistory(@Path("page") page: Int, @Path("rowPerPage") rowPerPage: Int): BaseResponse<InterviewResultHistoryResponse>

    @GET("interview/{interviewId}")
    suspend fun getInterviewExampleAnswer(@Path("interviewId") interviewId: Int): BaseResponse<InterviewExampleAnswerResponseDto>
}