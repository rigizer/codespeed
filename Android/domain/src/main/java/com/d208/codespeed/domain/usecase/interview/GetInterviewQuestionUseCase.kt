package com.d208.codespeed.domain.usecase.interview

import com.d208.codespeed.domain.repository.InterviewRepository
import javax.inject.Inject

class GetInterviewQuestionUseCase @Inject constructor(
    private val interviewRepository: InterviewRepository
) {
    suspend operator fun invoke() = interviewRepository.getInterviewQuestion()
}