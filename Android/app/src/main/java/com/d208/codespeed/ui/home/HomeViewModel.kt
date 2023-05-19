package com.d208.codespeed.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.data.remote.TokenExpiredException
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.onSuccess
import com.d208.codespeed.domain.usecase.question.GetBestQuestionListUseCase
import com.d208.codespeed.domain.usecase.shared.GetIsFirstAccessUseCase
import com.d208.codespeed.domain.usecase.shared.SetIsFirstAccessUseCase
import com.d208.codespeed.domain.usecase.user.GetUserInfoUseCase
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.question.BoardData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 현재 Hilt를 적용하지 않은 예시 뷰모델
 * ViewModel은 Presenter의 역할로 Presentation와 Domain간의 연결을 한다.
 * Domain에서는 Data레이어에 요청, Data레이어에서 받은 데이터를 Doamin을 거쳐 다시 Presentation으로 가져옴
 * */
private const val TAG = "HomeViewModel_코드스피드"

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getUserInfoUseCase: GetUserInfoUseCase,
    private val getBestQuestionListUseCase: GetBestQuestionListUseCase,
    private val getIsFirstAccessUseCase: GetIsFirstAccessUseCase,
    private val setIsFirstAccessUseCase: SetIsFirstAccessUseCase
) : BaseViewModel(), HomeEventHandler {

    fun getIsFirstAccessData(): Boolean {
        return getIsFirstAccessUseCase.invoke()
    }

    fun setIsFirstAccessData(value: Boolean) {
        setIsFirstAccessUseCase.invoke(value)
    }

    // 초기값은 UiState.Loading
    private val _homeSideEffect = SingleLiveEvent<HomeSideEffects>()
    val homeSideEffects: LiveData<HomeSideEffects> get() = _homeSideEffect

    private val _userInfo = MutableLiveData<UiState<HomeUserInfoUiModel>>(UiState.Loading)
    val userInfo: LiveData<UiState<HomeUserInfoUiModel>> get() = _userInfo

    private val _bestList = MutableLiveData<UiState<List<BestQuestionUiModel>>>(UiState.Loading)
    val bestList: LiveData<UiState<List<BestQuestionUiModel>>> get() = _bestList

    // 유저 정보 조회
    fun getUserInfoData() {
        baseViewModelScope.launch {
            _userInfo.postValue(UiState.Loading)

            getUserInfoUseCase()
                .onSuccess {
                    _userInfo.postValue(UiState.Success(it.toUi()))
                    getList()
                }
                .onError { e ->
                    _userInfo.postValue(UiState.Error(e))
                    when (e) {
                        is TokenExpiredException -> catchError(e)
                        else -> setError(1)
                    }
                }
        }
    }


    fun getList() {
        // 예시 코드, 해당 블럭에서 서버 통신 진행
        baseViewModelScope.launch {
            // 나중에 서버에서 받은 데이터를 postValue 하면된다.
            // 해당 데이터는 데이터바인딩으로 통해 자동으로 갱신된다.
            _bestList.postValue(UiState.Loading)
            delay(500)
            getBestQuestionListUseCase()
                .onSuccess {
                    // 데이터 통신 성공, 데이터바인딩을 하거나 이벤트(화면전환, 다이얼로그 표시 등)을 표시
                    _bestList.postValue(UiState.Success(it.map { data -> data.toUi() }))
                }
                .onError { e ->
                    // 해당 오류가 어떤 오류인지 분류 -> 커스텀 예외에 걸린다면 해당 로직에 맞게 처리 가능
                    when (e) {
                        is TokenExpiredException -> catchError(e)
                        else -> setError(2)
                    }
                }
        }
    }

    // 기술면접 예상질문 chip 상태 초기화
    fun getBoardData(): BoardData {
        return BoardData(
            mutableMapOf(
                "네트워크" to false,
                "운영체제" to false,
                "데이터베이스" to false,
                "자료구조" to false,
                "프로그래밍언어" to false,
                "디자인패턴" to false
            ),
            0
        )
    }

    // 리사이클러뷰의 아이템 뷰를 클릭했을 때 이벤트
    override fun listClickEvent(questionId: Int) {
        _homeSideEffect.postValue(HomeSideEffects.NavigateQuestionDetailFragment(questionId))
    }

    // AI 면접 화면으로 이동
    override fun navigateInterviewFragment() =
        _homeSideEffect.postValue(HomeSideEffects.NavigateInterViewFragment)

    // 마이페이지 화면으로 이동
    override fun navigateMyPageMainFragment() =
        _homeSideEffect.postValue(HomeSideEffects.NavigateMyPageMainFragment)

    // 기술면접 예상질문으로 이동
    override fun navigateQuestionBoardFragment() {
        _homeSideEffect.postValue(HomeSideEffects.NavigateQuestionBoardFragment)
    }

    // 퀴즈 시작 화면으로 이동
    override fun navigateQuizStartFragment() =
        _homeSideEffect.postValue(HomeSideEffects.NavigateQuizStartFragment)

    // 기술면접 모아보기 화면으로 이동
    override fun navigateCsArchiveStartFragment() =
        _homeSideEffect.postValue(HomeSideEffects.NavigateCsArchiveStartFragment)
}