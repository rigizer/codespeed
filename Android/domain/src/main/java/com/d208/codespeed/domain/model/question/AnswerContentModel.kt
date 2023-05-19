package com.d208.codespeed.domain.model.question

data class AnswerContentModel(
    val id: Int,
    val isWriter: Boolean,
    val memberNickname: String,
    val profileImg: String,
    val questionId: Int,
    val content: String,
    val isDeleted: Boolean,
    val likeCnt: Int,
    val isLike: Boolean
)
