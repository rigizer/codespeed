package com.d208.codespeed.data.mapper

import com.d208.codespeed.data.remote.dto.interview.GetInterviewResultRequestDto
import com.d208.codespeed.data.remote.dto.interview.GetInterviewResultResponseDto
import com.d208.codespeed.data.remote.dto.interview.GetVoiceResponseDto
import com.d208.codespeed.domain.model.interview.InterViewResultModel
import com.d208.codespeed.domain.model.interview.InterviewModel
import com.d208.codespeed.data.remote.dto.interview.InterviewQuestionResponseDto
import com.d208.codespeed.domain.model.interview.InterviewQuestionDomainModel
import com.d208.codespeed.domain.model.interview.VoiceModel

internal fun GetVoiceResponseDto.toDomain() = VoiceModel(
    voiceUrl = this.voiceUrl
)

internal fun GetInterviewResultResponseDto.toDomain() = InterViewResultModel(
    questionId = this.questionId,
    isCorrect = this.isCorrect,
    solution = this.solution
)

internal fun InterviewModel.toRequest() = GetInterviewResultRequestDto(
    questionId = this.questionId,
    answer = this.answer,
    facialScore = this.facialScore

)

internal fun InterviewQuestionResponseDto.toDomain() = InterviewQuestionDomainModel(
    questionId = this.questionId,
    title = this.title
)