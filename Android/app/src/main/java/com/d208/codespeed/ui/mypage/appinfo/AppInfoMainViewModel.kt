package com.d208.codespeed.ui.mypage.appinfo

import androidx.lifecycle.LiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.ui.base.BaseViewModel

class AppInfoMainViewModel: BaseViewModel(), AppInfoMainEventHandler {

    private val _appInfoMainSideEffects = SingleLiveEvent<AppInfoMainSideEffects>()
    val appInfoMainSideEffects: LiveData<AppInfoMainSideEffects> get() = _appInfoMainSideEffects

    override fun navigateUseTermFragment() = _appInfoMainSideEffects.postValue(AppInfoMainSideEffects.NavigateUseTermFragment)

    override fun navigatePrivacyTermFragment() = _appInfoMainSideEffects.postValue(AppInfoMainSideEffects.NavigatePrivacyTermFragment)

    override fun navigateOpenSourceFragment() = _appInfoMainSideEffects.postValue(AppInfoMainSideEffects.NavigateOpenSourceFragment)

    override fun navigateDeveloperFragment() = _appInfoMainSideEffects.postValue(AppInfoMainSideEffects.NavigateDeveloperFragment)
}