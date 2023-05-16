package com.d208.codespeed.ui.question.answer

data class QuestionAnsItem(
    val profileImgUrl: String?,
    val nickname: String,
    val recommendState: Boolean,
    val recommendCnt: Int,
    val content: String
)
