package com.d208.codespeed.ui.splash

import android.content.SharedPreferences
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.domain.model.auth.JWTModel
import com.d208.codespeed.domain.usecase.token.GetJwtTokenUseCase
import com.d208.codespeed.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "코스_SplashViewModel"

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val getJwtTokenUseCase: GetJwtTokenUseCase
): BaseViewModel() {

    // MutableLiveData는 여러번 사용될 때 (데이터)
    private val _splashScreenGone: MutableLiveData<Boolean> = MutableLiveData(false)
    val splashScreenGone: LiveData<Boolean> get() = _splashScreenGone

    // SingleLiveEvent는 한번만 사용될 때 (화면전환, 이벤트 등..)
    private val _navigationEvent = SingleLiveEvent<SplashSideEffects>()
    val navigationEvent: LiveData<SplashSideEffects> get() = _navigationEvent

    private var getToken: JWTModel = JWTModel(null, null)

    // SP에 토큰 있는지 확인
    fun getToken(){
        baseViewModelScope.launch {
            getToken = getJwtTokenUseCase()
            delay(2000)
            changeFragment()
        }
    }

    // 토큰 존재 여부에 따른 화면 전환
    private fun changeFragment(){
        if (getToken.accessToken != null){
            _navigationEvent.postValue(
                SplashSideEffects.NavigateHomeFragment
            )
        } else{
            _navigationEvent.postValue(
                SplashSideEffects.StartLoginFragment
            ) 
        }
    }
}