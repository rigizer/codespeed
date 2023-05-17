package com.d208.codespeed.ui.login

sealed class LoginSideEffects {
    object SignInKaKao : LoginSideEffects()
    object SignInGoogle : LoginSideEffects()
    object NavigateHomeFragment : LoginSideEffects()
    object FailSignIn : LoginSideEffects()
}