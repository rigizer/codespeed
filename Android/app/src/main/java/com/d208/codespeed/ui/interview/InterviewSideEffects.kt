package com.d208.codespeed.ui.interview

sealed class InterviewSideEffects{
    class ClickAnswerResult(val questionId: Int): InterviewSideEffects()
    object NavigateHomerFragment: InterviewSideEffects()
}
