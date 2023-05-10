package com.d208.codespeed.data.remote.dto.question

data class AnswerResponseDto (
    val content: List<AnswerContentResponseDto>?,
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