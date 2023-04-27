package com.d208.codespeed.ui.login

sealed class LoginSideEffects {
    object SignInKaKao : LoginSideEffects()
    object SignInGoogle : LoginSideEffects()
    class NavigateFragment(val isExist: Boolean) : LoginSideEffects()
}