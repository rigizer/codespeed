package com.d208.codespeed.ui.mypage

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.data.remote.TokenExpiredException
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.onSuccess
import com.d208.codespeed.domain.usecase.user.GetUserInfoUseCase
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "코스_MypageViewModel"

@HiltViewModel
class MyPageViewModel @Inject constructor(
    private val getUserInfoUseCase: GetUserInfoUseCase
): BaseViewModel(), MyPageEventHandler {

    private val _myPageUserInfo = MutableLiveData<UiState<MyPageUiModel>>(UiState.Loading)
    val myPageUserInfo: LiveData<UiState<MyPageUiModel>> get() = _myPageUserInfo

    fun getMyPageUserInfoData() = baseViewModelScope.launch {
        _myPageUserInfo.postValue(UiState.Loading)
        showLoading()

        getUserInfoUseCase()
            .onSuccess {
                _myPageUserInfo.postValue(UiState.Success(it.toUi()))
                dismissLoading()
            }
            .onError { e ->
                dismissLoading()
                when (e) {
                    is TokenExpiredException -> catchError(e)
                    else -> setError(1)
                }
            }
    }

    private val _myPageSideEffects = SingleLiveEvent<MyPageSideEffects>()
    val myPageSideEffects: LiveData<MyPageSideEffects> get() = _myPageSideEffects

    fun navigateLoginFragment(){
        _myPageSideEffects.postValue(MyPageSideEffects.NavigateLoginFragment)
    }

    override fun logoutClickEvent() = _myPageSideEffects.postValue(MyPageSideEffects.Logout)
    override fun navigateAppInfoMainFragment() = _myPageSideEffects.postValue(MyPageSideEffects.NavigateAppInfoMainFragment)
    override fun navigateInterviewHistoryFragment() = _myPageSideEffects.postValue(MyPageSideEffects.NavigateInterviewHistoryFragment)
    override fun navigateUpdateUserFragment() =  _myPageSideEffects.postValue(MyPageSideEffects.NavigateUpdateUserFragment)
    override fun navigateScrapFragment() = _myPageSideEffects.postValue(MyPageSideEffects.NavigateScrapFragment)
    override fun deleteAccountClickEvent() = _myPageSideEffects.postValue(MyPageSideEffects.DeleteAccount)
}