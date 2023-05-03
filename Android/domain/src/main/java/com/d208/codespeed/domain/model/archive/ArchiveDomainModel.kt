package com.d208.codespeed.domain.model.archive

data class ArchiveDomainModel(
    val content: List<ContentDomainModel>,
    val totalElements: Int,
)

data class ContentDomainModel(
    val title: String,
    val content: String
)