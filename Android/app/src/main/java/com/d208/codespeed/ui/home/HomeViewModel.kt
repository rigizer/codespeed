package com.d208.codespeed.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 현재 Hilt를 적용하지 않은 예시 뷰모델
 * ViewModel은 Presenter의 역할로 Presentation와 Domain간의 연결을 한다.
 * Domain에서는 Data레이어에 요청, Data레이어에서 받은 데이터를 Doamin을 거쳐 다시 Presentation으로 가져옴
 * */
class HomeViewModel : BaseViewModel(), HomeEventHandler {
    // 초기값은 UiState.Loading
    private val _homeList = MutableLiveData<UiState<List<HomeUiModel>>>(UiState.Loading)
    val homeList: LiveData<UiState<List<HomeUiModel>>> get() = _homeList

    private val _homeSideEffect = SingleLiveEvent<HomeSideEffects>()
    val homeSideEffects: LiveData<HomeSideEffects> get() = _homeSideEffect

    fun getList() {
        // 예시 코드, 해당 블럭에서 서버 통신 진행
        baseViewModelScope.launch {
            // 로딩 시작
            showLoading()
            delay(1000)
            // 나중에 서버에서 받은 데이터를 postValue 하면된다.
            // 해당 데이터는 데이터바인딩으로 통해 자동으로 갱신된다.
            _homeList.postValue(
                UiState.Success(
                    listOf(
                        HomeUiModel(1, "text1"),
                        HomeUiModel(2, "text2"),
                        HomeUiModel(3, "text3")
                    )
                )
            )
            // 로딩 종료
            dismissLoading()
        }
    }

    // 리사이클러뷰의 아이템 뷰를 클릭했을 때 이벤트
    override fun listClickEvent(content: String) {
        _homeSideEffect.postValue(HomeSideEffects.ShowToast(content))
    }
}