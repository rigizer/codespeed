package com.d208.codespeed.data.mapper

import com.d208.codespeed.data.remote.dto.token.JwtResponseDto
import com.d208.codespeed.domain.model.token.JwtResponseModel

internal fun JwtResponseDto.toDomain() = JwtResponseModel(
    accessToken = this.accessToken ?: "",
    refreshToken = this.refreshToken ?: "",
    tokenType = this.tokenType ?: "",
    isExist = this.isExist ?: false,
    isLeft = this.isLeft ?: false
)