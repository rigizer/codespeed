package com.d208.codespeed.ui.question.add_question

sealed class AddQuestionSideEffects {
    object Write: AddQuestionSideEffects()
    object NavigateQuestionDetailFragment: AddQuestionSideEffects()
}