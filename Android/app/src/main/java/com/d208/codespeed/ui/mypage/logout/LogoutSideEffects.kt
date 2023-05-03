package com.d208.codespeed.ui.mypage.logout

sealed class LogoutSideEffects{
    object Logout: LogoutSideEffects()
    object Cancel: LogoutSideEffects()
}
