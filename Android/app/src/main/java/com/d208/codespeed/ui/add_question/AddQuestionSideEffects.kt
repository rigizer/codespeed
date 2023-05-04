package com.d208.codespeed.ui.add_question

sealed class AddQuestionSideEffects {
    object Write: AddQuestionSideEffects()
    object NavigateQuestionDetailFragment: AddQuestionSideEffects()
}