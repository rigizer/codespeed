package com.d208.codespeed.data.api

import com.d208.codespeed.data.remote.dto.BaseResponse
import com.d208.codespeed.data.remote.dto.interview.GetInterviewResultRequestDto
import com.d208.codespeed.data.remote.dto.interview.GetInterviewResultResponseDto
import com.d208.codespeed.data.remote.dto.interview.GetVoiceResponseDto
import com.d208.codespeed.data.remote.dto.interview.InterviewQuestionResponseDto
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
}