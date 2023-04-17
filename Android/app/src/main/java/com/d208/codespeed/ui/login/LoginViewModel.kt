package com.d208.codespeed.ui.login

import android.util.Log
import androidx.lifecycle.LiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.ui.base.BaseViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class LoginViewModel: BaseViewModel(), LoginEventHandler {
    private val _loginSideEffect = SingleLiveEvent<LoginSideEffects>()
    val loginSideEffects: LiveData<LoginSideEffects> get() = _loginSideEffect

    fun kakaoLogin(){
        baseViewModelScope.launch {
            showLoading()
            delay(1000)

        }
    }

    fun googleLogin(){
        baseViewModelScope.launch {
            showLoading()
            delay(1000)

        }
    }

    override fun btnClickEvent(social: Int) {
        when(social){
            0 -> _loginSideEffect.postValue(LoginSideEffects.SignInKaKao)
            1 -> _loginSideEffect.postValue(LoginSideEffects.SignInGoogle)
        }
    }
}