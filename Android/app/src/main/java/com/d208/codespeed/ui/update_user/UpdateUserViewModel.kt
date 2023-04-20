package com.d208.codespeed.ui.update_user

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState

class UpdateUserViewModel: BaseViewModel(), UpdateUserEventHandler {
    private val _updateUserSideEffect = SingleLiveEvent<UpdateUserSideEffects>()
    val updateUserSideEffect: LiveData<UpdateUserSideEffects> get() = _updateUserSideEffect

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
        _updateUserSideEffect.postValue(UpdateUserSideEffects.ChangeProfileImg)
    }

    override fun chkNickname() {
        _updateUserSideEffect.postValue(UpdateUserSideEffects.ChkNickname)
    }

    override fun updateAccount() {
        _updateUserSideEffect.postValue(UpdateUserSideEffects.UpdateAccount)
    }
}