package com.d208.codespeed.domain.usecase.archive

import com.d208.codespeed.domain.repository.ArchiveRepository
import javax.inject.Inject

class GetCsArchiveUseCase @Inject constructor(
    private val csArchiveRepository: ArchiveRepository
) {
    suspend operator fun invoke(category: Int, page: Int, rowPerPage: Int) = csArchiveRepository.getCsArchive(category, page, rowPerPage)
}