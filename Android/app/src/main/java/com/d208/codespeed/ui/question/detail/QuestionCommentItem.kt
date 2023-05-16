package com.d208.codespeed.ui.question.detail

data class QuestionCommentItem(
    val profileImgUrl: String?,
    val nickname: String,
    val recommendState: Boolean,
    val recommendCnt: Int,
    val content: String
)
