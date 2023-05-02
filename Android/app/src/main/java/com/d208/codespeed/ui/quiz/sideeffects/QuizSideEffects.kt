package com.d208.codespeed.ui.quiz.sideeffects

sealed class QuizSideEffects{
    object NavigateQuizFinishFragment: QuizSideEffects()
    object ClickYesButton: QuizSideEffects()
    object ClickNoButton: QuizSideEffects()
    object ClickNextButton: QuizSideEffects()
}
