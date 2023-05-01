package com.d208.codespeed.ui.mypage

sealed class MyPageSideEffects {
    object NavigateAppInfoMainFragment: MyPageSideEffects()
    object NavigateInterviewHistoryFragment: MyPageSideEffects()
    object NavigateUpdateUserFragment: MyPageSideEffects()
}