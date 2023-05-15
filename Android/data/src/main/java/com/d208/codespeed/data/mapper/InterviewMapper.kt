package com.d208.codespeed.data.mapper

import com.d208.codespeed.data.remote.dto.interview.*
import com.d208.codespeed.domain.model.interview.*

internal fun GetVoiceResponseDto.toDomain() = VoiceModel(
    voiceUrl = this.voiceUrl
)

internal fun GetInterviewResultResponseDto.toDomain() = InterViewResultModel(
    questionId = this.questionId,
    correct = this.correct,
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

internal fun InterviewResultHistoryDto.toDomain() = InterviewHistoryDomainModel(
    createdAt = this.createdAt,
    scoreList = getScoreList(this.solve),
    resultList = getResultList(this.solve)
)

fun getResultList(solve: List<Solve>): ArrayList<Results> {
    val res = arrayListOf<Results>()
    solve.map { it ->
        res.add(Results(it.interviewId, it.correct))
    }
    return res
}

fun getScoreList(solve: List<Solve>): ArrayList<Int> {
    val res = arrayListOf<Int>()
    solve.map { it ->
        res.add(it.facialScore)
    }
    return res
}

internal fun InterviewExampleAnswerResponseDto.toDomain() = InterviewExampleAnswerDomainModel(
    title = this.title,
    content = this.content
)
