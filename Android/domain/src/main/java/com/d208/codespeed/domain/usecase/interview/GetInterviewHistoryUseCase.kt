package com.d208.codespeed.domain.usecase.interview

import com.d208.codespeed.domain.repository.InterviewRepository
import javax.inject.Inject

class GetInterviewHistoryUseCase @Inject constructor(
    private val interviewRepository: InterviewRepository
) {
    suspend operator fun invoke(page: Int, rowPerPage: Int) = interviewRepository.getInterviewHistory(page, rowPerPage)
}