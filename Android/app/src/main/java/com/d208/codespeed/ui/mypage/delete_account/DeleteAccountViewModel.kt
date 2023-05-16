package com.d208.codespeed.ui.mypage.delete_account

import androidx.lifecycle.LiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.ui.base.BaseViewModel

class DeleteAccountViewModel: BaseViewModel(), DeleteAccountEventHandler {
    private val _deleteAccountSideEffect = SingleLiveEvent<DeleteAccountSideEffects>()
    val deleteAccountSideEffect: LiveData<DeleteAccountSideEffects> get() = _deleteAccountSideEffect

    override fun deleteAccountClickEvent() {
        _deleteAccountSideEffect.postValue(
            DeleteAccountSideEffects.DeleteAccount
        )
    }

    override fun cancelClickEvent() {
        _deleteAccountSideEffect.postValue(
            DeleteAccountSideEffects.Cancel
        )
    }
}