package com.d208.codespeed.ui.question.detail

sealed class QuestionDetailSideEffects{
    object BookMarkClick: QuestionDetailSideEffects()
    object RecommendClick: QuestionDetailSideEffects()
    object CommentClick: QuestionDetailSideEffects()
}
