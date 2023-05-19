package com.d208.codespeed.ui.question.detail

import com.d208.codespeed.domain.model.question.BestAnswerModel
import com.d208.codespeed.domain.model.question.QuestionDetailModel

data class QuestionDetailUiModel(
    val id: Int?,
    val memberNickname: String?,
    val profileImg: String?,
    val categoryId: Int?,
    val categoryName: String?,
    val title: String?,
    val likeCnt: Int?,
    val bookmarkCnt: Int?,
    val answerCnt: Int?,
    val bookmark: Boolean?,
    val writer: Boolean?,
    val like: Boolean?,
    val deleted: Boolean?
)

internal fun QuestionDetailModel.toUI() = QuestionDetailUiModel(
    answerCnt = this.answerCnt,
    bookmarkCnt = this.bookmarkCnt,
    categoryId = this.categoryId,
    categoryName = when(categoryId){
        1 -> "네트워크"
        2 -> "운영체제"
        3 -> "데이터베이스"
        4 -> "자료구조"
        5 -> "프로그래밍언어"
        else -> "디자인패턴"
    },
    id = this.id,
    bookmark = this.bookmark,
    like = this.like,
    writer = this.writer,
    likeCnt = this.likeCnt,
    memberNickname = this.memberNickname,
    profileImg = this.profileImg,
    title = this.title,
    deleted = this.deleted
)

data class BestAnswerUiModel(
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

internal fun BestAnswerModel.toUi() = BestAnswerUiModel(
    id = this.id,
    isWriter = this.isWriter,
    memberNickname = this.memberNickname,
    profileImg = this.profileImg,
    questionId = this.questionId,
    content = this.content,
    isDeleted = this.isDeleted,
    likeCnt = this.likeCnt,
    isLike = this.isLike
)