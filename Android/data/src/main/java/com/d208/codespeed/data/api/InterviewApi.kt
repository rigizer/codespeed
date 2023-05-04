package com.d208.codespeed.data.api

import com.d208.codespeed.data.remote.dto.BaseResponse
import com.d208.codespeed.data.remote.dto.interview.GetVoiceResponseDto
import com.d208.codespeed.data.remote.dto.interview.InterviewQuestionResponseDto
import retrofit2.http.GET
import retrofit2.http.Path

internal interface InterviewApi {
    // TTS 음성 파일 주소 Api
    @GET("naver/clova-voice/{content}")
    suspend fun getVoice(@Path("content") text: String): BaseResponse<GetVoiceResponseDto>

    @GET("interview/random")
    suspend fun getInterviewQuestion(): BaseResponse<List<InterviewQuestionResponseDto>>
}