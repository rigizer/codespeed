package com.d208.codespeed.domain.usecase.interview

import com.d208.codespeed.domain.repository.InterviewRepository
import javax.inject.Inject

class GetInterviewExampleAnswerUseCase @Inject constructor(
    private val interviewRepository: InterviewRepository
) {
    suspend operator fun invoke(interviewId: Int) = interviewRepository.getInterviewExampleAnswer(interviewId)
}