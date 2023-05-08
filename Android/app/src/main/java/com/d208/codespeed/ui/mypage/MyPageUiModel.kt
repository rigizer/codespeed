package com.d208.codespeed.ui.mypage

import com.d208.codespeed.domain.model.user.UserModel

data class MyPageUiModel(
    val nickname: String,
    val profileImage: String?,
    val level: String,
    val nextLevel: String,
    val expRemainingNextLevel: Int,
    val exp: Int,
    val maxExp: Int
)

fun UserModel.toUi() = MyPageUiModel(
    nickname = this.nickname,
    profileImage = this.profileImage,
    level = getLevel(this.level),
    nextLevel = getLevel(this.nextLevel),
    expRemainingNextLevel = this.expRemainingNextLevel,
    exp = this.exp,
    maxExp = this.maxExp
)

fun getLevel(level: Int): String {
    return when(level) {
        1 -> "응애 삐약이"
        2 -> "코린이 삐약이"
        3 -> "똘똘이 삐약이"
        4 -> "학사모 삐약이"
        else -> "개발자 삐약이"
    }
}