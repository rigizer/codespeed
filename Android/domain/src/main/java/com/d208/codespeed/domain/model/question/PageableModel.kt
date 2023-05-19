package com.d208.codespeed.domain.model.question

data class PageableModel(
    val offset: Int?,
    val pageNumber: Int?,
    val pageSize: Int?,
    val paged: Boolean?,
    val sort: SortInfoModel?,
    val unpaged: Boolean?
)