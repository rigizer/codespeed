package com.d208.codespeed.data.remote.dto.question

import com.google.gson.annotations.SerializedName

data class QuestionContentResponseDto(
    val bookmarkCnt: Int?,
    val categoryId: Int?,
    val categoryName: String?,
    val id: Int?,
    @SerializedName("bookmark")
    val isBookmark: Boolean?,
    @SerializedName("like")
    val isLike: Boolean?,
    @SerializedName("writer")
    val isWriter: Boolean?,
    val likeCnt: Int?,
    val memberNickname: String?,
    val profileImg: String?,
    val title: String?
)