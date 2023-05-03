package com.d208.codespeed.domain.model.user

data class UserModel(
    val nickname: String,
    val profileImage: String?,
    val level: Int,
    val exp: Int,
    val email: String,
    val isLeft: Boolean,
    val provider: String,
)
