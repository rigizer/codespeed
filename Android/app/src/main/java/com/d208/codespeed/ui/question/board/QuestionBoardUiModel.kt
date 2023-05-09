package com.d208.codespeed.ui.question.board

import com.d208.codespeed.domain.model.question.*

data class QuestionBoardUiModel(
    val id: Int?,
    val isWriter: Boolean?,
    val memberNickname: String?,
    val profileImg: String?,
    val categoryId: Int?,
    val categoryName: String?,
    val title: String?,
    var likeCnt: Int?,
    var isLike: Boolean?,
    var bookmarkCnt: Int?,
    var isBookmark: Boolean?,
)

internal fun QuestionListModel.toUi() = QuestionBoardUiModel(
    id = this.id,
    isWriter = this.isWriter,
    memberNickname = this.memberNickname,
    profileImg = this.profileImg,
    categoryId = this.categoryId,
    categoryName = when(categoryId){
        1 -> "네트워크"
        2 -> "운영체제"
        3 -> "데이터베이스"
        4 -> "자료구조"
        5 -> "프로그래밍언어"
        else -> "디자인패턴"
    },
    title = this.title,
    likeCnt = this.likeCnt,
    isLike = this.isLike,
    bookmarkCnt = this.bookmarkCnt,
    isBookmark = this.isBookmark
)

data class QuestionUiModel(
    val content: List<ContentUiModel>?,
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

internal fun QuestionModel.toUi() = QuestionUiModel(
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

data class ContentUiModel(
    val bookmarkCnt: Int?,
    val categoryId: Int?,
    val categoryName: String?,
    val id: Int?,
    val isBookmark: Boolean?,
    var isLike: Boolean?,
    val isWriter: Boolean?,
    var likeCnt: Int?,
    val memberNickname: String?,
    val profileImg: String?,
    val title: String?
)

internal fun ContentModel.toUi() = ContentUiModel(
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
    isBookmark = this.isBookmark,
    isLike = this.isLike,
    isWriter = this.isWriter,
    likeCnt = this.likeCnt,
    memberNickname = this.memberNickname,
    profileImg = this.profileImg,
    title = this.title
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