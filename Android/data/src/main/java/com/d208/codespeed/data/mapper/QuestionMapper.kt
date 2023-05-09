package com.d208.codespeed.data.mapper

import com.d208.codespeed.data.remote.dto.question.*
import com.d208.codespeed.domain.model.question.*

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

internal fun QuestionListResponseDto.toDomain() = QuestionListModel(
    id = this.id,
    isWriter = this.isWriter,
    memberNickname = this.memberNickname,
    profileImg = this.profileImg,
    categoryId = this.categoryId,
    title = this.title,
    likeCnt = this.likeCnt,
    isLike = this.isLike,
    bookmarkCnt = this.bookmarkCnt,
    isBookmark = this.isBookmark
)

internal fun QuestionResponseDto.toDomain() = QuestionModel(
    content = this.content!!.map { it.toDomain() },
    empty = this.empty,
    first = this.first,
    last = this.last,
    number = this.number,
    numberOfElements = this.numberOfElements,
    pageable = this.pageable!!.toDomain(),
    size = this.size,
    sort = this.sort!!.toDomain(),
    totalElements = this.totalElements,
    totalPages = this.totalPages
)

internal fun ContentResponseDto.toDomain() = ContentModel(
    bookmarkCnt = this.bookmarkCnt,
    categoryId = this.categoryId,
    categoryName = this.categoryName,
    id = this.id,
    isBookmark = this.isBookmark,
    isLike = this.isLike,
    isWriter = this.isWriter,
    likeCnt = this.likeCnt,
    memberNickname = this.memberNickname,
    profileImg = this.profileImg,
    title = this.title
)

internal fun PageableResponseDto.toDomain() = PageableModel(
    offset = this.offset,
    pageNumber = this.pageNumber,
    pageSize = this.pageSize,
    paged = this.paged,
    sort = this.sort!!.toDomain(),
    unpaged = this.unpaged
)

internal fun SortInfoResponseDto.toDomain() = SortInfoModel(
    empty = this.empty,
    sorted = this.sorted,
    unsorted = this.unsorted
)