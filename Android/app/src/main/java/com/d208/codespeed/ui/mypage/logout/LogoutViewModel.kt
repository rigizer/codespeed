package com.d208.codespeed.ui.mypage.logout

import androidx.lifecycle.LiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.domain.usecase.token.ClearJwtTokenUseCase
import com.d208.codespeed.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LogoutViewModel @Inject constructor(
    private val clearJwtTokenUseCase: ClearJwtTokenUseCase
)
    : BaseViewModel(), LogoutEventHandler {
    private val _logoutSideEffect = SingleLiveEvent<LogoutSideEffects>()
    val logoutSideEffect: LiveData<LogoutSideEffects> get() = _logoutSideEffect

    // SharedPreference의 JWT Token 삭제
    fun clearJwtToken(){
        baseViewModelScope.launch {
            clearJwtTokenUseCase()
        }
    }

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