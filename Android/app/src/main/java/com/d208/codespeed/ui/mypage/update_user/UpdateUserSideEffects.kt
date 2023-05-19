package com.d208.codespeed.ui.mypage.update_user

sealed class UpdateUserSideEffects {
    object ChangeProfileImg: UpdateUserSideEffects()
    class ChkNickname(val nickname: String) : UpdateUserSideEffects()
    object UpdateAccount: UpdateUserSideEffects()
    class NavigateMypageFragment(val result: Boolean): UpdateUserSideEffects()
}