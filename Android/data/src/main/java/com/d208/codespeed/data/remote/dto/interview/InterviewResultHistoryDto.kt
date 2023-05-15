package com.d208.codespeed.data.remote.dto.interview

data class InterviewResultHistoryResponse(
    val content: List<InterviewResultHistoryDto>
)

data class InterviewResultHistoryDto(
    val interviewPlayId: Int,
    val createdAt: Long,
    val solve: List<Solve>
)

data class Solve(
    val interviewId: Int,
    val facialScore: Int,
    val correct: Boolean
)