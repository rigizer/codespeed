package com.d208.codespeed.ui.home

// 뷰모델 이외의 이벤트 처리
interface HomeEventHandler {
    fun listClickEvent(questionId: String)
    fun navigateInterviewFragment()
    fun navigateMyPageMainFragment()
    fun navigateQuestionBoardFragment()
    fun navigateCsArchiveStartFragment()
    fun navigateQuizStartFragment()
}