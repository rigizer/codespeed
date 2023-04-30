package com.d208.codespeed.ui.archive.model

import com.d208.codespeed.domain.model.archive.ArchiveDomainModel
import com.d208.codespeed.domain.model.archive.ContentDomainModel

data class ArchiveModel(
    val content: List<ContentModel>,
    val totalElements: Int,
)

data class ContentModel(
    val title: String,
    val content: String
)

fun ArchiveDomainModel.toUIModel() = ArchiveModel(
    content = getContentModel(this.content),
    totalElements = this.totalElements
)

fun getContentModel(content: List<ContentDomainModel>): List<ContentModel> {
    val contentModel = arrayListOf<ContentModel>()

    content.forEach {
        contentModel.add(ContentModel(it.title, it.content))
    }
    return contentModel
}