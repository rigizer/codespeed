package com.d208.codespeed.ui.interview

sealed class InterviewSideEffects{
    object NavigateFirstDetailFragment: InterviewSideEffects()
    object NavigateSecondDetailFragment: InterviewSideEffects()
    object NavigateThirdDetailFragment: InterviewSideEffects()
    object NavigateHomerFragment: InterviewSideEffects()
}
