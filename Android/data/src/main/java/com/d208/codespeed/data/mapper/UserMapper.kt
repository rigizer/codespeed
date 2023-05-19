package com.d208.codespeed.data.mapper

import com.d208.codespeed.data.remote.dto.user.UserInfoResponseDto
import com.d208.codespeed.domain.model.user.UserModel

internal fun UserInfoResponseDto.toDomain() =  UserModel(
    nickname = this.nickname,
    profileImage = this.profileImg,
    level = this.level,
    nextLevel = this.nextLevel,
    expRemainingNextLevel = this.expRemainingNextLevel,
    exp = this.exp,
    maxExp = this.maxExp,
    email = this.email,
    isLeft = this.isLeft,
    provider = this.provider
)