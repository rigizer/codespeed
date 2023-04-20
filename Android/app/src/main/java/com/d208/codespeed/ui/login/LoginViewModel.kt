package com.d208.codespeed.ui.login

import androidx.lifecycle.LiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.ui.base.BaseViewModel

class LoginViewModel: BaseViewModel(), LoginEventHandler {
    private val _loginSideEffect = SingleLiveEvent<LoginSideEffects>()
    val loginSideEffects: LiveData<LoginSideEffects> get() = _loginSideEffect

    override fun btnClickEvent(social: Int) {
        when(social){
            0 -> _loginSideEffect.postValue(LoginSideEffects.SignInKaKao)
            1 -> _loginSideEffect.postValue(LoginSideEffects.SignInGoogle)
        }
    }
}