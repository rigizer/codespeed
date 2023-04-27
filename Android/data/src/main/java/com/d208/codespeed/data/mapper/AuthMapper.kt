package com.d208.codespeed.data.mapper

import com.d208.codespeed.data.remote.dto.auth.GetJwtResponseDto
import com.d208.codespeed.data.remote.dto.auth.GetUserInfoResponseDto
import com.d208.codespeed.domain.model.auth.JWTModel
import com.d208.codespeed.domain.model.auth.UserInfoModel

internal fun GetJwtResponseDto.toDomain() = JWTModel(
    accessToken = this.accessToken ?: "",
    refreshToken = this.refreshToken ?: ""
)

internal fun GetUserInfoResponseDto.toDomain() = UserInfoModel(
    accessToken = this.accessToken ?: "",
    refreshToken = this.refreshToken ?: "",
    tokenType = this.tokenType ?: "",
    isExist = this.isExist ?: false
)