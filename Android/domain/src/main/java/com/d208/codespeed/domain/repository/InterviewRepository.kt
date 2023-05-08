package com.d208.codespeed.domain.repository

import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.interview.InterViewResultModel
import com.d208.codespeed.domain.model.interview.InterviewModel
import com.d208.codespeed.domain.model.interview.InterviewQuestionDomainModel
import com.d208.codespeed.domain.model.interview.VoiceModel

interface InterviewRepository {
    suspend fun getVoice(text: String): NetworkResult<VoiceModel>
    suspend fun getInterviewResult(interviewData: MutableList<InterviewModel>): NetworkResult<List<InterViewResultModel>>
    suspend fun getInterviewQuestion(): NetworkResult<List<InterviewQuestionDomainModel>>
}