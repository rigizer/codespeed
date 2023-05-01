package com.d208.codespeed.ui.update_user

import android.net.Uri
import android.util.Log
import androidx.core.net.toFile
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.data.remote.InternalServerErrorException
import com.d208.codespeed.data.remote.ServerNotFoundException
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.onSuccess
import com.d208.codespeed.domain.usecase.auth.ChangeUserInfoApi
import com.d208.codespeed.domain.usecase.auth.ChkNicknameApi
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.base.successOrNull
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import javax.inject.Inject

private const val TAG = "코스_UpdateUserViewModel"

@HiltViewModel
class UpdateUserViewModel @Inject constructor(
    private val chkNicknameApi: ChkNicknameApi,
    private val changeUserInfoApi: ChangeUserInfoApi
): BaseViewModel(), UpdateUserEventHandler {
    private val _updateUserSideEffect = SingleLiveEvent<UpdateUserSideEffects>()
    val updateUserSideEffect: LiveData<UpdateUserSideEffects> get() = _updateUserSideEffect

    private val _nickname = MutableLiveData<UiState<String?>>(UiState.Loading)
    val nickname: LiveData<UiState<String?>> get() = _nickname

    private val _profileImg = MutableLiveData<UiState<File?>>(UiState.Loading)
    val profileImg: LiveData<UiState<File?>> get() = _profileImg

    private val _basicProfileState = MutableLiveData<Boolean>()
    val basicProfileState: LiveData<Boolean> get() = _basicProfileState

    private val _nicknameState = MutableLiveData<Boolean?>()
    val nicknameState: LiveData<Boolean?> get() = _nicknameState

    // 완료 버튼 클릭 시
    fun changeUserInfo(nickname: String?, profileImg: File?, isBasicProfile: Boolean){
        baseViewModelScope.launch {
            changeUserInfoApi(nickname, profileImg, isBasicProfile)
                .onSuccess {
                    navigateFragment(it)
                }
                .onError { e ->
                    when(e){
                        is ServerNotFoundException -> Log.e(TAG, "checkAppState: 서버 찾지 못함")
                        is InternalServerErrorException -> Log.e(TAG, "checkAppState: 서버 내부 오류")
                        else -> catchError(e)
                    }
                }
        }
    }

    // 닉네임 중복 체크
    suspend fun chkExistNickname(nickname: String){
        baseViewModelScope.launch {
            chkNicknameApi(nickname)
                .onSuccess {
                    setNicknameState(it)
                }
                .onError { e ->
                    when(e){
                        is ServerNotFoundException -> Log.e(TAG, "checkAppState: 서버 찾지 못함")
                        is InternalServerErrorException -> Log.e(TAG, "checkAppState: 서버 내부 오류")
                        else -> catchError(e)
                    }
                }
        }
    }

    fun setNickname(nickname: String?){
        _nickname.postValue(
            UiState.Success(nickname)
        )
    }

    fun setNicknameState(state: Boolean?){
        _nicknameState.postValue(state)
    }

    fun setProfileImg(imgFile: File?){
        _profileImg.postValue(
            UiState.Success(imgFile)
        )
    }

    fun setBasicProfileState(state: Boolean){
        _basicProfileState.postValue(state)
    }

    private fun navigateFragment(result: Boolean){
        _updateUserSideEffect.postValue(
            UpdateUserSideEffects.NavigateMypageFragment(result)
        )
    }

    override fun profileImgClickEvent() {
        _updateUserSideEffect.postValue(UpdateUserSideEffects.ChangeProfileImg)
    }

    override fun chkNicknameClickEvent(nickname: String) {
        _updateUserSideEffect.postValue(
            UpdateUserSideEffects.ChkNickname(nickname)
        )
    }

    override fun updateBtnClickEvent() {
        _updateUserSideEffect.postValue(
            UpdateUserSideEffects.UpdateAccount
        )
    }
}