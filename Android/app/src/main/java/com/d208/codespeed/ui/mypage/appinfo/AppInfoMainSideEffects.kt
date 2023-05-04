package com.d208.codespeed.ui.mypage.appinfo

sealed class AppInfoMainSideEffects {
    object NavigateUseTermFragment: AppInfoMainSideEffects()
    object NavigatePrivacyTermFragment: AppInfoMainSideEffects()
    object NavigateOpenSourceFragment: AppInfoMainSideEffects()
    object NavigateDeveloperFragment: AppInfoMainSideEffects()
}