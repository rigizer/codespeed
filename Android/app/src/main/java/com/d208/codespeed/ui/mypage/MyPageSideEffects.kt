package com.d208.codespeed.ui.mypage

sealed class MyPageSideEffects {
    object Logout: MyPageSideEffects()
    object NavigateAppInfoMainFragment: MyPageSideEffects()
    object NavigateInterviewHistoryFragment: MyPageSideEffects()
    object NavigateUpdateUserFragment: MyPageSideEffects()
    object NavigateLoginFragment : MyPageSideEffects()
    object NavigateScrapFragment : MyPageSideEffects()
    object DeleteAccount: MyPageSideEffects()
}