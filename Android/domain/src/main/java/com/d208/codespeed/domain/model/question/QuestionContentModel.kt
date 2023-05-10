package com.d208.codespeed.domain.model.question

data class QuestionContentModel(
    val bookmarkCnt: Int?,
    val categoryId: Int?,
    val categoryName: String?,
    val id: Int?,
    val isBookmark: Boolean?,
    val isLike: Boolean?,
    val isWriter: Boolean?,
    val likeCnt: Int?,
    val memberNickname: String?,
    val profileImg: String?,
    val title: String?
)