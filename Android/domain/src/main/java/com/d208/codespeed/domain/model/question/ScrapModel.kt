package com.d208.codespeed.domain.model.question

data class ScrapModel(
    val content: List<ScrapContentModel>?,
    val empty: Boolean?,
    val first: Boolean?,
    val last: Boolean?,
    val number: Int?,
    val numberOfElements: Int?,
    val pageable: PageableModel?,
    val size: Int?,
    val sort: SortInfoModel?,
    val totalElements: Int?,
    val totalPages: Int?
)
