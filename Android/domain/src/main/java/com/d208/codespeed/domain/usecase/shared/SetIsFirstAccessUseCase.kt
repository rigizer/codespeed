package com.d208.codespeed.domain.usecase.shared

import com.d208.codespeed.domain.repository.AppInfoRepository
import javax.inject.Inject

class SetIsFirstAccessUseCase @Inject constructor(
    private val appInfoRepository: AppInfoRepository
){
    operator fun invoke(value: Boolean) = appInfoRepository.setIsFirstAccess(value)
}