package com.d208.codespeed.ui.home

import com.d208.codespeed.domain.model.question.BestQuestionModel
import com.d208.codespeed.domain.model.user.UserModel

data class HomeUiModel(
    val title : String,
    val content : String
)

data class HomeUserInfoUiModel(
    val nickname: String,
    val profileImage: String?,
    val level: Int,
    val grade: String,
)

internal fun UserModel.toUi() = HomeUserInfoUiModel(
    nickname = this.nickname,
    profileImage = this.profileImage,
    level = this.level,
    grade =  when(this.level){
        1 -> "응애 삐약이"
        2 -> "코린이 삐약이"
        3 -> "똘똘이 삐약이"
        4 -> "학사모 삐약이"
        else -> "개발자 삐약이"
    },
)

data class BestQuestionUiModel(
    val categoryName: String,
    val title: String,
    val questionId: Int
)

internal fun BestQuestionModel.toUi() = BestQuestionUiModel(
    categoryName = when(this.categoryId){
        1 -> "네트워크"
        2 -> "운영체제"
        3 -> "데이터베이스"
        4 -> "자료구조"
        5 -> "프로그래밍언어"
        else -> "디자인패턴"
    },
    title = this.title,
    questionId = this.questionId
)
