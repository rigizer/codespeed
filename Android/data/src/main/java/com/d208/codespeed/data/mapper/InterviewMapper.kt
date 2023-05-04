package com.d208.codespeed.data.mapper

import com.d208.codespeed.data.remote.dto.interview.GetVoiceResponseDto
import com.d208.codespeed.data.remote.dto.interview.InterviewQuestionResponseDto
import com.d208.codespeed.domain.model.interview.InterviewQuestionDomainModel
import com.d208.codespeed.domain.model.interview.VoiceModel

internal fun GetVoiceResponseDto.toDomain() = VoiceModel(
    voiceUrl = this.voiceUrl
)

internal fun InterviewQuestionResponseDto.toDomain() = InterviewQuestionDomainModel(
    questionId = this.questionId,
    title = this.title
)