package com.d208.codespeed.ui.mypage.delete_account

import android.annotation.SuppressLint
import android.util.Log
import androidx.lifecycle.LiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.data.remote.InternalServerErrorException
import com.d208.codespeed.data.remote.ServerNotFoundException
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.onSuccess
import com.d208.codespeed.domain.usecase.token.ClearJwtTokenUseCase
import com.d208.codespeed.domain.usecase.user.DeleteAccountApi
import com.d208.codespeed.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "코스_DeleteAccountViewModel"

@SuppressLint("LongLogTag")
@HiltViewModel
class DeleteAccountViewModel @Inject constructor(
    private val deleteAccountApi: DeleteAccountApi,
    private val clearJwtTokenUseCase: ClearJwtTokenUseCase
): BaseViewModel(), DeleteAccountEventHandler {
    private val _deleteAccountSideEffect = SingleLiveEvent<DeleteAccountSideEffects>()
    val deleteAccountSideEffect: LiveData<DeleteAccountSideEffects> get() = _deleteAccountSideEffect

    // 서버 회원탈퇴
    fun deleteAccount(btnClickListener: DeleteAccountBtnClickListener){
        baseViewModelScope.launch {
            deleteAccountApi()
                .onSuccess {
                    deleteSocialAccount(it)

                    if (it != 0){
                        clearJwtToken()
                        btnClickListener.onClicked(true)
                    }
                }.onError { e ->
                    when(e){
                        is ServerNotFoundException -> Log.e(TAG, "checkAppState: 서버 찾지 못함")
                        is InternalServerErrorException -> Log.e(TAG, "checkAppState: 서버 내부 오류")
                        else -> catchError(e)
                    }
                    btnClickListener.onClicked(false)
                }
        }
    }

    // SharedPreference의 JWT Token 삭제
    private fun clearJwtToken(){
        baseViewModelScope.launch {
            clearJwtTokenUseCase()
        }
    }

    // 로그인 된 소셜에 따른 탈퇴 처리
    private fun deleteSocialAccount(socialId: Int){
        when(socialId){
            1 -> deleteKakaoAccount()
            2 -> deleteGoogleAccount()
            else -> failDeleteAccount()
        }
    }

    // kakao 회원탈퇴
    private fun deleteKakaoAccount(){
        _deleteAccountSideEffect.postValue(
            DeleteAccountSideEffects.DeleteKakaoAccount
        )
    }

    // google 회원탈퇴
    private fun deleteGoogleAccount(){
        _deleteAccountSideEffect.postValue(
            DeleteAccountSideEffects.DeleteGoogleAccount
        )
    }

    // 서버 회원탈퇴 실패
    private fun failDeleteAccount(){
        _deleteAccountSideEffect.postValue(
            DeleteAccountSideEffects.FailDeleteAccount
        )
    }

    override fun deleteAccountClickEvent() {
        _deleteAccountSideEffect.postValue(
            DeleteAccountSideEffects.DeleteAccount
        )
    }

    override fun cancelClickEvent() {
        _deleteAccountSideEffect.postValue(
            DeleteAccountSideEffects.Cancel
        )
    }
}