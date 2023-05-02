package com.d208.codespeed.domain.usecase.user

import com.d208.codespeed.domain.repository.UserRepository
import java.io.File
import javax.inject.Inject

class ChangeUserInfoApi @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(
        nickname: String?,
        profileImg: File?,
        isBasicProfile: Boolean
    ) = userRepository.changeUserInfo(nickname, profileImg, isBasicProfile)
}