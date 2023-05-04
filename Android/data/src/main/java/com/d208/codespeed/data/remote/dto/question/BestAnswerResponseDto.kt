package com.d208.codespeed.data.remote.dto.question

data class BestAnswerResponseDto(
    val id: Int?,
    val isWriter: Boolean?,
    val memberNickname: String?,
    val profileImg: String?,
    val questionId: Int?,
    val content: String?,
    val isDeleted: Boolean?,
    val likeCnt: Int,
    val isLike: Boolean?
)
