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
import com.d208.codespeed.domain.usecase.token.GetJwtByGoogleApi
import com.d208.codespeed.domain.usecase.token.GetJwtByKakaoApi
import com.d208.codespeed.domain.usecase.token.SetJwtTokenUseCase
import com.d208.codespeed.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "코스_LoginViewModel"

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val getJwtByKakaoApi: GetJwtByKakaoApi,
    private val getJwtByGoogleApi: GetJwtByGoogleApi,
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
    fun getJwtByKakao(accessToken: String, fcmToken: String){
        baseViewModelScope.launch {
            showLoading()
            getJwtByKakaoApi(accessToken, fcmToken)
                .onSuccess {
                    if (it.refreshToken != null){
                        setJwtToken(it)

                        _loginSideEffect.postValue(
                            LoginSideEffects.NavigateHomeFragment
                        )
                    } else{
                        failSignIn()
                    }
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

    // 카카오 액세스 토큰 서버에 보내서 회원 정보 받기
    fun getJwtByGoogle(accessToken: String, fcmToken: String){
        baseViewModelScope.launch {
            showLoading()
            getJwtByGoogleApi(accessToken, fcmToken)
                .onSuccess {
                    if (it.refreshToken != ""){
                        setJwtToken(it)

                        _loginSideEffect.postValue(
                            LoginSideEffects.NavigateHomeFragment
                        )
                    } else{
                        failSignIn()
                    }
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
            setJwtTokenUseCase(
                JWTModel(
                    userInfo.accessToken,
                    userInfo.refreshToken
                )
            )
        }
    }

    // 탈퇴 후 1시간이 경과하지 않았을 경우
    private fun failSignIn(){
        _loginSideEffect.postValue(
            LoginSideEffects.FailSignIn
        )
    }

    override fun kakaoBtnClickEvent() {
        _loginSideEffect.postValue(LoginSideEffects.SignInKaKao)
    }

    override fun googleBtnClickEvent() {
        _loginSideEffect.postValue(LoginSideEffects.SignInGoogle)
    }
}