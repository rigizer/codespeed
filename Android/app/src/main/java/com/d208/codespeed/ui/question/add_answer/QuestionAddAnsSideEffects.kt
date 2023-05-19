package com.d208.codespeed.ui.question.add_answer

sealed class QuestionAddAnsSideEffects {
    object WriteClick: QuestionAddAnsSideEffects()
    object NavigateAnswerFragment: QuestionAddAnsSideEffects()
}