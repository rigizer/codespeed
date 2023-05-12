package com.d208.codespeed.domain.model.interview

data class InterviewHistoryDomainModel(
    val createdAt: Long,
    val scoreList: ArrayList<Int>,
    val resultList: ArrayList<Results>
)

data class Results(
    val questionId: Int,
    val result: Boolean
)