package com.d208.codespeed.ui.update_user

sealed class UpdateUserSideEffects {
    object ChangeProfileImg: UpdateUserSideEffects()
    object ChkNickname : UpdateUserSideEffects()
    object UpdateAccount: UpdateUserSideEffects()
    object NavigateMypageFragment: UpdateUserSideEffects()
}