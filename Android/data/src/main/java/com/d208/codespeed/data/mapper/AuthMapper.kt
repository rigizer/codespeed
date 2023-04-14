package com.d208.codespeed.data.mapper

import com.d208.codespeed.data.remote.dto.auth.GetJwtResponseDto
import com.d208.codespeed.domain.model.auth.JWTModel

internal fun GetJwtResponseDto.toDomain() = JWTModel(
    accessToken = this.accessToken ?: "",
    refreshToken = this.refreshToken ?: ""
)