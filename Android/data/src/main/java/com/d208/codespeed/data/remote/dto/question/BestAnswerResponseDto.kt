package com.d208.codespeed.data.remote.dto.question

import com.google.gson.annotations.SerializedName

data class BestAnswerResponseDto(
    val id: Int?,
    @SerializedName("writer")
    val isWriter: Boolean?,
    val memberNickname: String?,
    val profileImg: String?,
    val questionId: Int?,
    val content: String?,
    @SerializedName("deleted")
    val isDeleted: Boolean?,
    val likeCnt: Int,
    @SerializedName("like")
    val isLike: Boolean?
)
