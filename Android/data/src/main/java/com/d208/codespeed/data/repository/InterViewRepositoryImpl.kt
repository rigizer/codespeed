package com.d208.codespeed.data.repository

import com.d208.codespeed.data.api.InterviewApi
import com.d208.codespeed.data.api.handleApi
import com.d208.codespeed.data.mapper.toDomain
import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.interview.InterviewQuestionDomainModel
import com.d208.codespeed.domain.model.interview.VoiceModel
import com.d208.codespeed.domain.repository.InterviewRepository
import javax.inject.Inject

internal class InterViewRepositoryImpl @Inject constructor(
    private val interviewApi: InterviewApi
) : InterviewRepository {
    override suspend fun getVoice(text: String): NetworkResult<VoiceModel> {
        return handleApi {
            interviewApi.getVoice(text).result.toDomain()
        }
    }

    override suspend fun getInterviewQuestion(): NetworkResult<List<InterviewQuestionDomainModel>> {
        return handleApi {
            interviewApi.getInterviewQuestion().result.map { it.toDomain() }
        }
    }
}