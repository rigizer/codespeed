package com.d208.codespeed.ui.mypage

import androidx.lifecycle.LiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.ui.base.BaseViewModel

class MypageViewModel: BaseViewModel(), MypageEventHandler{
    private val _mypageSideEffect = SingleLiveEvent<MypageSideEffects>()
    val mypageSideEffects: LiveData<MypageSideEffects> get() = _mypageSideEffect

    override fun deleteAccount() {
        _mypageSideEffect.postValue(
            MypageSideEffects.DeleteAccount
        )
    }
}