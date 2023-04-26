package com.d208.codespeed.domain.usecase.interview

import com.d208.codespeed.domain.repository.InterviewRepository
import javax.inject.Inject

class GetVoiceUseCase @Inject constructor(
    private val interviewRepository: InterviewRepository
) {
    suspend operator fun invoke(text: String) = interviewRepository.getVoice(text)
}