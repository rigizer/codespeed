package com.d208.codespeed.ui.question.board

import android.annotation.SuppressLint
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.data.remote.InternalServerErrorException
import com.d208.codespeed.data.remote.ServerNotFoundException
import com.d208.codespeed.domain.*
import com.d208.codespeed.domain.usecase.question.GetQuestionListApi
import com.d208.codespeed.domain.usecase.question.SetRecommendApi
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.base.successOrNull
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "코스_QuestionBoardViewModel"

@SuppressLint("LongLogTag")
@HiltViewModel
class QuestionBoardViewModel @Inject constructor(
    private val getQuestionListApi: GetQuestionListApi,
    private val setRecommendApi: SetRecommendApi
): BaseViewModel(), QuestionBoardEventHandler {
    private val _questionSideEffect = SingleLiveEvent<QuestionBoardSideEffects>()
    val questionSideEffect: LiveData<QuestionBoardSideEffects> get() = _questionSideEffect

    private val _chipsClickState = SingleLiveEvent<UiState<MutableMap<String, Boolean>>>()
    val chipsClickState: LiveData<UiState<MutableMap<String, Boolean>>> get() = _chipsClickState

    private val _questionListContent = MutableLiveData<UiState<MutableList<ContentUiModel>>>(UiState.Loading)
    val questionListContent: LiveData<UiState<MutableList<ContentUiModel>>> get() = _questionListContent

    private val _listOrder =  SingleLiveEvent<Int>()
    val listOrder: LiveData<Int> get() = _listOrder

    private val _categoryId =  SingleLiveEvent<Int>()
    val categoryId: LiveData<Int> get() = _categoryId

    // chip 상태 초기화
    fun getChipsClickStateMap(){
        baseViewModelScope.launch {
            _chipsClickState.postValue(
                UiState.Success(
                    mutableMapOf(
                        "네트워크" to false,
                        "운영체제" to false,
                        "데이터베이스" to false,
                        "자료구조" to false,
                        "프로그래밍언어" to false,
                        "디자인패턴" to false
                    )
                )
            )
        }
    }

    // 질문 리스트 가져오기
    fun getQuestionList(order:Int, categoryId: Int){
        baseViewModelScope.launch {
            showLoading()
            getQuestionListApi(0, 99, order, categoryId.toString())
                .onSuccess {
                    _questionListContent.postValue(
                        UiState.Success(
                            it.toUi().content!!.toMutableList()
                        )
                    )
                }.onError { e ->
                    when (e) {
                        is ServerNotFoundException -> Log.e(TAG, "checkAppState: 서버 찾지 못함")
                        is InternalServerErrorException -> Log.e(TAG, "checkAppState: 서버 내부 오류")
                        else -> catchError(e)
                    }
                }
            dismissLoading()
        }
    }

    fun setListOrder(order: Int){
        _listOrder.postValue(order)
    }

    fun setCategoryId(id: Int){
        _categoryId.postValue(id)
    }

    // 추천해요 클릭 서버 통신
    fun setRecommend(id: Int){
        baseViewModelScope.launch {
            setRecommendApi(id)
        }
    }

    // chip 클릭시 상태 변경
    fun changeChipsState(key: String){
        baseViewModelScope.launch {
            _chipsClickState.value!!.successOrNull()!![key] =
                !_chipsClickState.value!!.successOrNull()!![key]!!
        }
    }

    override fun networkChipClickEvent() {
        _questionSideEffect.postValue(
            QuestionBoardSideEffects.NetworkChipClick
        )
    }

    override fun operatingSystemChipClickEvent() {
        _questionSideEffect.postValue(
            QuestionBoardSideEffects.OperatingSystemChipClick
        )
    }

    override fun databaseChipClickEvent() {
        _questionSideEffect.postValue(
            QuestionBoardSideEffects.DatabaseChipClick
        )
    }

    override fun dataStructureChipClickEvent() {
        _questionSideEffect.postValue(
            QuestionBoardSideEffects.DataStructureChipClick
        )
    }

    override fun languageChipClickEvent() {
        _questionSideEffect.postValue(
            QuestionBoardSideEffects.LanguageChipClick
        )
    }

    override fun designPatternClickEvent() {
        _questionSideEffect.postValue(
            QuestionBoardSideEffects.DesignPatternChipClick
        )
    }

    override fun sortClickEvent() {
        _questionSideEffect.postValue(
            QuestionBoardSideEffects.SortClick
        )
    }

    override fun fabClickEvent() {
        _questionSideEffect.postValue(
            QuestionBoardSideEffects.WriteFabClick
        )
    }

    override fun listItemClickEvent(contentUiModel: ContentUiModel) {
        _questionSideEffect.postValue(
            QuestionBoardSideEffects.ListItemClick(
                contentUiModel
            )
        )
    }
}