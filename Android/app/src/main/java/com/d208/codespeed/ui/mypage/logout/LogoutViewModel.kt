package com.d208.codespeed.ui.mypage.logout

import android.util.Log
import androidx.lifecycle.LiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.data.remote.InternalServerErrorException
import com.d208.codespeed.data.remote.ServerNotFoundException
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.onSuccess
import com.d208.codespeed.domain.usecase.token.ClearJwtTokenUseCase
import com.d208.codespeed.domain.usecase.token.GetJwtTokenUseCase
import com.d208.codespeed.domain.usecase.user.LogoutApi
import com.d208.codespeed.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "코스_LogoutViewModel"

@HiltViewModel
class LogoutViewModel @Inject constructor(
    private val logoutApi: LogoutApi,
    private val getJwtTokenUseCase: GetJwtTokenUseCase,
    private val clearJwtTokenUseCase: ClearJwtTokenUseCase
) : BaseViewModel(), LogoutEventHandler {
    private val _logoutSideEffect = SingleLiveEvent<LogoutSideEffects>()
    val logoutSideEffect: LiveData<LogoutSideEffects> get() = _logoutSideEffect

    // 서버와의 로그아웃
    fun logout(btnClickListener: LogoutBtnClickListener){
        baseViewModelScope.launch {
            logoutApi(
                getJwtTokenUseCase().accessToken!!,
                getJwtTokenUseCase().refreshToken!!
            ).onSuccess {
                clearJwtToken()
                btnClickListener.onClicked(true)
            }.onError {  e ->
                when(e){
                    is ServerNotFoundException -> Log.e(TAG, "checkAppState: 서버 찾지 못함")
                    is InternalServerErrorException -> Log.e(TAG, "checkAppState: 서버 내부 오류")
                    else -> catchError(e)
                }
                btnClickListener.onClicked(false)
            }
        }
    }

    // SharedPreference의 JWT Token 삭제
    private fun clearJwtToken(){
        baseViewModelScope.launch {
            clearJwtTokenUseCase()
        }
    }

    override fun logoutClickEvent() {
        _logoutSideEffect.postValue(
            LogoutSideEffects.Logout
        )
    }

    override fun cancelClickEvent() {
        _logoutSideEffect.postValue(
            LogoutSideEffects.Cancel
        )
    }
}