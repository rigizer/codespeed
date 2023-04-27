package com.d208.codespeed.ui.login

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.data.remote.InternalServerErrorException
import com.d208.codespeed.data.remote.ServerNotFoundException
import com.d208.codespeed.domain.model.auth.JWTModel
import com.d208.codespeed.domain.model.auth.UserInfoModel
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.onSuccess
import com.d208.codespeed.domain.usecase.auth.GetUserInfoByKakaoAPI
import com.d208.codespeed.domain.usecase.auth.SetJwtTokenUseCase
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "코스_LoginViewModel"

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val getUserInfoByKakaoAPI: GetUserInfoByKakaoAPI,
    private val setJwtTokenUseCase: SetJwtTokenUseCase
): BaseViewModel(), LoginEventHandler {
    private val _loginSideEffect = SingleLiveEvent<LoginSideEffects>()
    val loginSideEffects: LiveData<LoginSideEffects> get() = _loginSideEffect

    private val _userInfo = MutableLiveData<UiState<UserInfoModel>>(UiState.Loading)
    val userInfo: LiveData<UiState<UserInfoModel>> get() = _userInfo

    // 카카오 액세스 토큰 서버에 보내서 회원 정보 받기
    fun getUserInfoByKakao(accessToken: String){
        baseViewModelScope.launch {
            showLoading()
            getUserInfoByKakaoAPI(accessToken)
                .onSuccess {
                    _userInfo.postValue(
                        UiState.Success(it)
                    )
                    setJwtToken(it)

                    _loginSideEffect.postValue(
                        LoginSideEffects.NavigateFragment(it.isExist!!)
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
    private fun setJwtToken(userInfo: UserInfoModel){
        baseViewModelScope.launch {
            setJwtTokenUseCase(
                JWTModel(
                    userInfo.accessToken,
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