package com.d208.codespeed.data.repository

import com.d208.codespeed.data.api.InterviewApi
import com.d208.codespeed.data.api.handleApi
import com.d208.codespeed.data.mapper.toDomain
import com.d208.codespeed.data.mapper.toRequest
import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.interview.*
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

    override suspend fun getInterviewResult(interviewData: MutableList<InterviewModel>): NetworkResult<List<InterViewResultModel>> {
        return handleApi {
            interviewApi.getInterviewResult(interviewData.map { it.toRequest() }).result.map { it.toDomain() }
        }
    }

    override suspend fun getInterviewQuestion(): NetworkResult<List<InterviewQuestionDomainModel>> {
        return handleApi {
            interviewApi.getInterviewQuestion().result.map { it.toDomain() }
        }
    }

    override suspend fun getInterviewHistory(page: Int, rowPerPage: Int): NetworkResult<List<InterviewHistoryDomainModel>> {
        return handleApi {
            interviewApi.getInterviewHistory(page, rowPerPage).result.content.map { it -> it.toDomain() }
        }
    }

    override suspend fun getInterviewExampleAnswer(interviewId: Int): NetworkResult<InterviewExampleAnswerDomainModel> {
        return handleApi {
            interviewApi.getInterviewExampleAnswer(interviewId).result.toDomain()
        }
    }
}