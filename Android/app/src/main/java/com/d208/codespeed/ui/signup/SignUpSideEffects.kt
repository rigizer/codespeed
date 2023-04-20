package com.d208.codespeed.ui.signup

sealed class SignUpSideEffects {
    object ChangeProfileImg: SignUpSideEffects()
    object ChkNickname : SignUpSideEffects()
    object SignUp: SignUpSideEffects()
    object NavigateHomeFragment: SignUpSideEffects()
}