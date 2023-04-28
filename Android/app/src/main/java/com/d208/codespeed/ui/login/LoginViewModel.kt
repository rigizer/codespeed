package com.d208.codespeed.ui.login

import android.util.Log
import androidx.lifecycle.LiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.data.remote.InternalServerErrorException
import com.d208.codespeed.data.remote.ServerNotFoundException
import com.d208.codespeed.domain.model.auth.JWTModel
import com.d208.codespeed.domain.model.token.JwtResponseModel
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.onSuccess
import com.d208.codespeed.domain.usecase.token.GetJwtByKakaoAPI
import com.d208.codespeed.domain.usecase.token.SetJwtTokenUseCase
import com.d208.codespeed.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "코스_LoginViewModel"

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val getJwtByKakaoAPI: GetJwtByKakaoAPI,
    private val setJwtTokenUseCase: SetJwtTokenUseCase
): BaseViewModel(), LoginEventHandler {
    private val _loginSideEffect = SingleLiveEvent<LoginSideEffects>()
    val loginSideEffects: LiveData<LoginSideEffects> get() = _loginSideEffect

    private var _fcmToken = ""
    val fcmToken get() = _fcmToken

    fun setFcmToken(token: String){
        _fcmToken = token
    }

    // 카카오 액세스 토큰 서버에 보내서 회원 정보 받기
    fun getUserInfoByKakao(accessToken: String, fcmToken: String){
        baseViewModelScope.launch {
            showLoading()
            getJwtByKakaoAPI(accessToken, fcmToken)
                .onSuccess {
                    setJwtToken(it)

                    _loginSideEffect.postValue(
                        LoginSideEffects.NavigateHomeFragment
                    )
                }.onError { e ->
                    when(e){
                        is ServerNotFoundException -> Log.e(TAG, "checkAppState: 서버 찾지 못함")
                        is InternalServerErrorException -> Log.e(TAG, "checkAppState: 서버 내부 오류")
                        else -> catchError(e)
                    }
                }
            dismissLoading()
        }
    }

    // SharedPreference에 JWT Token 넣기
    private fun setJwtToken(userInfo: JwtResponseModel){
        baseViewModelScope.launch {
            val accessToken = "${userInfo.tokenType} ${userInfo.accessToken}"
            setJwtTokenUseCase(
                JWTModel(
                    accessToken,
                    userInfo.refreshToken
                )
            )
        }
    }

    override fun btnClickEvent(social: Int) {
        when(social){
            0 -> _loginSideEffect.postValue(LoginSideEffects.SignInKaKao)
            1 -> _loginSideEffect.postValue(LoginSideEffects.SignInGoogle)
        }
    }
}