package com.d208.codespeed.data.repository

import com.d208.codespeed.data.api.ArchiveApi
import com.d208.codespeed.data.api.handleApi
import com.d208.codespeed.data.mapper.toDomain
import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.archive.ArchiveDomainModel
import com.d208.codespeed.domain.repository.ArchiveRepository
import javax.inject.Inject

internal class ArchiveRepositoryImpl @Inject constructor(
    private val archiveApi: ArchiveApi
): ArchiveRepository {
    override suspend fun getCsArchive(
        category: Int,
        page: Int,
        rowPerPage: Int
    ): NetworkResult<ArchiveDomainModel> {
        return handleApi {
            archiveApi.getCsArchive(category, page, rowPerPage).result.toDomain()
        }
    }
}