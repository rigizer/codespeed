package com.d208.codespeed.domain.repository

import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.interview.InterviewQuestionDomainModel
import com.d208.codespeed.domain.model.interview.VoiceModel

interface InterviewRepository {
    suspend fun getVoice(text: String): NetworkResult<VoiceModel>
    suspend fun getInterviewQuestion(): NetworkResult<List<InterviewQuestionDomainModel>>
}