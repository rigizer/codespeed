package com.d208.codespeed.domain.model.question

data class QuestionListModel (
    val id: Int?,
    val isWriter: Boolean?,
    val memberNickname: String?,
    val profileImg: String?,
    val categoryId: Int?,
    val title: String?,
    val likeCnt: Int?,
    val isLike: Boolean?,
    val bookmarkCnt: Int?,
    val isBookmark: Boolean?
)