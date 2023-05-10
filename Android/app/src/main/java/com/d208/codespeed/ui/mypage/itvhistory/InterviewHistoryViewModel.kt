package com.d208.codespeed.ui.mypage.itvhistory

import androidx.lifecycle.LiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.ui.base.BaseViewModel

class InterviewHistoryViewModel: BaseViewModel(), InterviewHistoryEventHandler {
    val interviewResults = arrayListOf(
        InterviewResult(1, true),
        InterviewResult(2, false),
        InterviewResult(3, true)
    )

    private val _interviewHistorySideEffects = SingleLiveEvent<InterviewHistorySideEffects>()
    val interviewHistorySideEffects: LiveData<InterviewHistorySideEffects> get() = _interviewHistorySideEffects

    override fun navigateInterviewHistoryAnswerFragment(interviewResult: InterviewResult) {
        _interviewHistorySideEffects.postValue(InterviewHistorySideEffects.NavigateInterviewHistoryAnswerFragment(interviewResult))
    }
}