package com.d208.codespeed.data.remote.dto.question

data class ScrapResponseDto(
    val content: List<ScrapContentResponseDto>?,
    val empty: Boolean?,
    val first: Boolean?,
    val last: Boolean?,
    val number: Int?,
    val numberOfElements: Int?,
    val pageable: PageableResponseDto?,
    val size: Int?,
    val sort: SortInfoResponseDto?,
    val totalElements: Int?,
    val totalPages: Int?
)
