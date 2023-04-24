package com.d208.codespeed.ui.home

import com.d208.codespeed.domain.model.question.BestQuestionModel

data class HomeUiModel(
    val title : String,
    val content : String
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
