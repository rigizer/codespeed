package com.d208.codespeed.ui.question.board

data class QuestionItemContent(
    val profileImgUrl: String?,
    val nickname: String,
    val recommendState: Boolean,
    val recommendCnt: Int,
    val category: String,
    val content: String
)
