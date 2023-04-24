package com.d208.codespeed.ui.mypage.logout

import androidx.lifecycle.LiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.mypage.logout.LogoutEventHandler
import com.d208.codespeed.ui.mypage.logout.LogoutSideEffects

class LogoutViewModel: BaseViewModel(), LogoutEventHandler {
    private val _logoutSideEffect = SingleLiveEvent<LogoutSideEffects>()
    val logoutSideEffect: LiveData<LogoutSideEffects> get() = _logoutSideEffect

    override fun logout() {
        _logoutSideEffect.postValue(
            LogoutSideEffects.Logout
        )
    }

    override fun cancel() {
        _logoutSideEffect.postValue(
            LogoutSideEffects.Cancel
        )
    }
}