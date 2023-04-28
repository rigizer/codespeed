package com.d208.codespeed.domain.repository

import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.archive.ArchiveDomainModel

interface ArchiveRepository {
    suspend fun getCsArchive(category: Int, page: Int, rowPerPage: Int): NetworkResult<ArchiveDomainModel>
}