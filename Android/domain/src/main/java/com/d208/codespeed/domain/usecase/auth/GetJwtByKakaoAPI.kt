package com.d208.codespeed.domain.usecase.auth

import com.d208.codespeed.domain.repository.AuthRepository
import javax.inject.Inject

class GetJwtByKakaoAPI @Inject constructor(
    private val authRepository: AuthRepository
){
    suspend operator fun invoke(accessToken : String) = authRepository.getJwtByKakao(accessToken)
}