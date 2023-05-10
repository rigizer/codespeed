package com.d208.codespeed.ui.mypage.itvhistory

sealed class InterviewHistorySideEffects {
    class NavigateInterviewHistoryAnswerFragment(
        val interviewResult :InterviewResult
    ): InterviewHistorySideEffects()
}