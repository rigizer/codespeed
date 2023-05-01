package com.d208.codespeed.data.mapper

import com.d208.codespeed.data.remote.dto.user.UserInfoResponseDto
import com.d208.codespeed.domain.model.user.UserModel

internal fun UserInfoResponseDto.toDomain() =  UserModel(
    nickname = this.nickname,
    profileImage = this.profileImg,
    level = this.level,
    exp = this.exp,
    email = this.email,
    isLeft = this.isLeft,
    provider = this.provider
)