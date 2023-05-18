package com.d208.codespeed.ui.mypage.delete_account

sealed class DeleteAccountSideEffects{
    object DeleteAccount: DeleteAccountSideEffects()
    object Cancel: DeleteAccountSideEffects()
    object DeleteKakaoAccount: DeleteAccountSideEffects()
    object DeleteGoogleAccount: DeleteAccountSideEffects()
    object FailDeleteAccount: DeleteAccountSideEffects()
}
