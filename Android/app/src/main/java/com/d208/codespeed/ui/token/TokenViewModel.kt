package com.d208.codespeed.ui.token

import androidx.lifecycle.LiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.ui.base.BaseViewModel

class TokenViewModel: BaseViewModel(), TokenEventHandler {
    private val _tokenSideEffects = SingleLiveEvent<TokenSideEffects>()
    val tokenSideEffects: LiveData<TokenSideEffects> get() = _tokenSideEffects

    override fun navigateLoginFragment() {
        _tokenSideEffects.postValue(
            TokenSideEffects.NavigateLoginFragment
        )
    }
}