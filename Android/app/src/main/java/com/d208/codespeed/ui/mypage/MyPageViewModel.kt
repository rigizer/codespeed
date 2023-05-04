package com.d208.codespeed.ui.mypage

import androidx.lifecycle.LiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.ui.base.BaseViewModel

private const val TAG = "코스_MypageViewModel"

class MyPageViewModel: BaseViewModel(), MyPageEventHandler {

    private val _myPageSideEffects = SingleLiveEvent<MyPageSideEffects>()
    val myPageSideEffects: LiveData<MyPageSideEffects> get() = _myPageSideEffects

    fun navigateLoginFragment(){
        _myPageSideEffects.postValue(MyPageSideEffects.NavigateLoginFragment)
    }

    override fun logoutClickEvent() = _myPageSideEffects.postValue(MyPageSideEffects.Logout)
    override fun navigateAppInfoMainFragment() = _myPageSideEffects.postValue(MyPageSideEffects.NavigateAppInfoMainFragment)
    override fun navigateInterviewHistoryFragment() = _myPageSideEffects.postValue(MyPageSideEffects.NavigateInterviewHistoryFragment)
    override fun navigateUpdateUserFragment() =  _myPageSideEffects.postValue(MyPageSideEffects.NavigateUpdateUserFragment)
}