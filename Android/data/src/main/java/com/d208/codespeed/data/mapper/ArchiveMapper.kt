package com.d208.codespeed.data.mapper

import com.d208.codespeed.data.remote.dto.archive.ArchiveResponseDto
import com.d208.codespeed.data.remote.dto.archive.Content
import com.d208.codespeed.domain.model.archive.ArchiveDomainModel
import com.d208.codespeed.domain.model.archive.ContentDomainModel

internal fun ArchiveResponseDto.toDomain() = ArchiveDomainModel(
    content = getDomainContent(this.content),
    totalElements = this.totalElements
)

fun getDomainContent(content: List<Content>): List<ContentDomainModel> {
    val contentDomainModel = arrayListOf<ContentDomainModel>()

    content.forEach {
        contentDomainModel.add(ContentDomainModel(it.title, it.content))
    }
    return contentDomainModel
}
