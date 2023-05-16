package com.d208.codespeed.domain.usecase.interview

import com.d208.codespeed.domain.model.interview.InterviewModel
import com.d208.codespeed.domain.repository.InterviewRepository
import javax.inject.Inject

class GetInterviewResultUseCase @Inject constructor(
    private val interviewRepository: InterviewRepository
) {
    suspend operator fun invoke(interviewData: MutableList<InterviewModel>) = interviewRepository.getInterviewResult(interviewData)
}