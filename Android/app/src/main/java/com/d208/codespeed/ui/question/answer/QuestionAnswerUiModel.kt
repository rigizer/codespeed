package com.d208.codespeed.ui.question.answer

import com.d208.codespeed.domain.model.question.AnswerContentModel
import com.d208.codespeed.domain.model.question.AnswerModel
import com.d208.codespeed.domain.model.question.PageableModel
import com.d208.codespeed.domain.model.question.SortInfoModel

data class AnswerUiModel(
    val content: List<AnswerContentUiModel>?,
    val empty: Boolean?,
    val first: Boolean?,
    val last: Boolean?,
    val number: Int?,
    val numberOfElements: Int?,
    val pageable: PageableUiModel?,
    val size: Int?,
    val sort: SortInfoUiModel?,
    val totalElements: Int?,
    val totalPages: Int?
)

internal fun AnswerModel.toUi() = AnswerUiModel(
    content = this.content!!.map { it.toUi() },
    empty = this.empty,
    first = this.first,
    last = this.last,
    number = this.number,
    numberOfElements = this.numberOfElements,
    pageable = this.pageable!!.toUi(),
    size = this.size,
    sort = this.sort!!.toUi(),
    totalElements = this.totalElements,
    totalPages = this.totalPages
)

data class AnswerContentUiModel(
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

internal fun AnswerContentModel.toUi() = AnswerContentUiModel(
    id = id,
    isWriter = isWriter,
    memberNickname = memberNickname,
    profileImg = profileImg,
    questionId = questionId,
    content = content,
    isDeleted = isDeleted,
    likeCnt = likeCnt,
    isLike = isLike
)

data class PageableUiModel(
    val offset: Int?,
    val pageNumber: Int?,
    val pageSize: Int?,
    val paged: Boolean?,
    val sort: SortInfoUiModel?,
    val unpaged: Boolean?
)

internal fun PageableModel.toUi() = PageableUiModel(
    offset = this.offset,
    pageNumber = this.pageNumber,
    pageSize = this.pageSize,
    paged = this.paged,
    sort = this.sort!!.toUi(),
    unpaged = this.unpaged
)

data class SortInfoUiModel(
    val empty: Boolean?,
    val sorted: Boolean?,
    val unsorted: Boolean?
)

internal fun SortInfoModel.toUi() = SortInfoUiModel(
    empty = this.empty,
    sorted = this.sorted,
    unsorted = this.unsorted
)