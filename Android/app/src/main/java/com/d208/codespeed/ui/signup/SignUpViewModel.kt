package com.d208.codespeed.ui.signup

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState

class SignUpViewModel: BaseViewModel(), SignUpEventHandler {
    private val _signUpSideEffect = SingleLiveEvent<SignUpSideEffects>()
    val signUpSideEffects: LiveData<SignUpSideEffects> get() = _signUpSideEffect

    private val _profileImg = MutableLiveData<UiState<Uri?>>(UiState.Loading)
    val profileImg: LiveData<UiState<Uri?>> get() = _profileImg

    private val _nicknameState = MutableLiveData<UiState<Int>>(UiState.Loading)
    val nicknameState: LiveData<UiState<Int>> get() = _nicknameState

    fun setProfileImg(imgUri: Uri?){
        _profileImg.postValue(
            UiState.Success(imgUri)
        )
    }

    fun setNicknameState(state: Int){
        _nicknameState.postValue(
            UiState.Success(state)
        )
    }

    override fun changeProfileImg() {
        _signUpSideEffect.postValue(SignUpSideEffects.ChangeProfileImg)
    }

    override fun chkNickname() {
        _signUpSideEffect.postValue(SignUpSideEffects.ChkNickname)
    }

    override fun signUp() {
        _signUpSideEffect.postValue(SignUpSideEffects.SignUp)
    }
}