package com.d208.codespeed.data.remote.dto.question

data class QuestionDetailResponseDto(
    val id: Int?,
    val memberNickname: String?,
    val profileImg: String?,
    val categoryId: Int?,
    val title: String?,
    val likeCnt: Int?,
    val bookmarkCnt: Int?,
    val answerCnt: Int?,
    val bookmark: Boolean?,
    val writer: Boolean?,
    val like: Boolean?,
    val deleted: Boolean?
)