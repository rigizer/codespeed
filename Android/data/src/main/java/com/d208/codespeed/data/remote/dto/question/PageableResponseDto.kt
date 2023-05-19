package com.d208.codespeed.data.remote.dto.question

data class PageableResponseDto(
    val offset: Int?,
    val pageNumber: Int?,
    val pageSize: Int?,
    val paged: Boolean?,
    val sort: SortInfoResponseDto?,
    val unpaged: Boolean?
)