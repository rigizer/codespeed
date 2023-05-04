package com.d208.codespeed.data.mapper

import com.d208.codespeed.data.remote.dto.question.BestAnswerResponseDto
import com.d208.codespeed.data.remote.dto.question.BestQuestionResponseDto
import com.d208.codespeed.data.remote.dto.question.QuestionDetailResponseDto
import com.d208.codespeed.domain.model.question.BestAnswerModel
import com.d208.codespeed.domain.model.question.BestQuestionModel
import com.d208.codespeed.domain.model.question.QuestionDetailModel

internal fun BestQuestionResponseDto.toDomain() = BestQuestionModel(
    categoryId = this.categoryId,
    title = this.title,
    questionId = this.questionId
)

internal fun QuestionDetailResponseDto.toDomain() = QuestionDetailModel(
    answerCnt = this.answerCnt,
    bookmarkCnt = this.bookmarkCnt,
    categoryId = this.categoryId,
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

internal fun BestAnswerResponseDto.toDomain() = BestAnswerModel(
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