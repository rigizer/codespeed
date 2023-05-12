package com.d208.codespeed.ui.question.board

import android.annotation.SuppressLint
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.data.remote.InternalServerErrorException
import com.d208.codespeed.data.remote.ServerNotFoundException
import com.d208.codespeed.domain.*
import com.d208.codespeed.domain.usecase.question.GetQuestionListApi
import com.d208.codespeed.domain.usecase.question.SetQuestionRecommendApi
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.base.successOrNull
import com.d208.codespeed.ui.question.BoardData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "코스_QuestionBoardViewModel"

@SuppressLint("LongLogTag")
@HiltViewModel
class QuestionBoardViewModel @Inject constructor(
    private val getQuestionListApi: GetQuestionListApi,
    private val setQuestionRecommendApi: SetQuestionRecommendApi,
    private val pagingRepository: QuestionBoardPagingRepository
): BaseViewModel(), QuestionBoardEventHandler {
    private val _questionSideEffect = SingleLiveEvent<QuestionBoardSideEffects>()
    val questionSideEffect: LiveData<QuestionBoardSideEffects> get() = _questionSideEffect

    private val _chipsClickState = SingleLiveEvent<UiState<MutableMap<String, Boolean>>>()
    val chipsClickState: LiveData<UiState<MutableMap<String, Boolean>>> get() = _chipsClickState

    private val _questionListContent = MutableLiveData<UiState<MutableList<QuestionContentUiModel>>>(UiState.Loading)
    val questionListContent: LiveData<UiState<MutableList<QuestionContentUiModel>>> get() = _questionListContent

    private val _listOrder =  SingleLiveEvent<Int>()
    val listOrder: LiveData<Int> get() = _listOrder

    private val _categoryId =  SingleLiveEvent<String>()
    val categoryId: LiveData<String> get() = _categoryId

    // chip 상태 초기화
    fun setChipClickStateMap(chipClickState: MutableMap<String, Boolean>){
        _chipsClickState.postValue(
            UiState.Success(
                chipClickState
            )
        )
    }

    // 선택된 카테고리ID 구하기
    fun categoryIdToString(){
        var categoryStr = "0"
        chipsClickState.value?.successOrNull()?.forEach{ data ->
            if(!data.value) return@forEach
            Log.d(TAG, "categoryIdToString: $categoryStr")
            when(data.key){
                "네트워크" -> categoryStr = categoryStr.plus(",1")
                "운영체제" -> categoryStr = categoryStr.plus(",2")
                "데이터베이스" -> categoryStr = categoryStr.plus(",3")
                "자료구조" -> categoryStr = categoryStr.plus(",4")
                "프로그래밍언어" -> categoryStr = categoryStr.plus(",5")
                "디자인패턴" -> categoryStr = categoryStr.plus(",6")
            }
        }
        if (categoryStr != "0"){
            categoryStr = categoryStr.substring(2)
        }

        setCategoryId(categoryStr)
    }

    private fun setCategoryId(id: String){
        _categoryId.value = id
    }

    // 질문 리스트 가져오기
    fun getQuestionList(order:Int, categoryId: String){
        baseViewModelScope.launch {
            showLoading()
            getQuestionListApi(0, 99, order, categoryId)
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
        _listOrder.value = order
    }

    // 페이징 데이터 요청 및 캐시
    fun getQuestionContent(): LiveData<PagingData<QuestionContentUiModel>>?{
        val contentValue = questionListContent.value?.successOrNull()
        if (contentValue != null){
            return pagingRepository
                .getQuestionItemsByPaging(contentValue)
                .cachedIn(baseViewModelScope)
        }
        return null
    }

    // 추천해요 클릭 서버 통신
    fun setQuestionRecommend(id: Int){
        baseViewModelScope.launch {
            setQuestionRecommendApi(id)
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

    override fun listItemClickEvent(contentUiModel: QuestionContentUiModel) {
        _questionSideEffect.postValue(
            QuestionBoardSideEffects.ListItemClick(
                contentUiModel
            )
        )
    }
}