package com.d208.codespeed.domain.repository

import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.interview.*

interface InterviewRepository {
    suspend fun getVoice(text: String): NetworkResult<VoiceModel>
    suspend fun getInterviewResult(interviewData: MutableList<InterviewModel>): NetworkResult<List<InterViewResultModel>>
    suspend fun getInterviewQuestion(): NetworkResult<List<InterviewQuestionDomainModel>>
    suspend fun getInterviewHistory(page: Int, rowPerPage: Int): NetworkResult<List<InterviewHistoryDomainModel>>
    suspend fun getInterviewExampleAnswer(interviewId: Int): NetworkResult<InterviewExampleAnswerDomainModel>
}