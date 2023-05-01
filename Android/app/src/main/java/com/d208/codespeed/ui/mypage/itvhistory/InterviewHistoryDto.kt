package com.d208.codespeed.ui.mypage.itvhistory

data class InterviewHistoryDto (
    val scoreList: ArrayList<Int>,
    val resultList: ArrayList<InterviewResult>
)

data class InterviewResult (
    val questionId: Int,
    val result: Boolean
)
