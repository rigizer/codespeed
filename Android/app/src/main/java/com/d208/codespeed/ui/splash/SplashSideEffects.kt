package com.d208.codespeed.ui.splash

/**
 * 화면에서 발생하는 모든 이벤트
 * class는 파라미터가 필요할 때 사용(it으로 접근 가능)
 * object는 파라미터 없을 때 사용
 * 어떤 이벤트가 일어날지에 대해 적으면 됨(어디로 navigate된다, activity가 실행된다)
 * */
sealed class SplashSideEffects {
    object StartLoginActivity : SplashSideEffects()
    object NavigateHomeFragment : SplashSideEffects()
}