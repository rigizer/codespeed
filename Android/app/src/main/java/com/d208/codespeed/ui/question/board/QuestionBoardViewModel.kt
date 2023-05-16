package com.d208.codespeed.ui.question.board

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.base.successOrNull
import kotlinx.coroutines.launch

private const val TAG = "코스_QuestionBoardViewModel"

class QuestionBoardViewModel: BaseViewModel(), QuestionBoardEventHandler {
    private val _questionSideEffect = SingleLiveEvent<QuestionBoardSideEffects>()
    val questionSideEffect: LiveData<QuestionBoardSideEffects> get() = _questionSideEffect

    private val _chipsClickState = SingleLiveEvent<UiState<MutableMap<String, Boolean>>>()
    val chipsClickState: LiveData<UiState<MutableMap<String, Boolean>>> get() = _chipsClickState

    private val _questionList = MutableLiveData<UiState<MutableList<QuestionItemContent>>>(UiState.Loading)
    val questionList: LiveData<UiState<MutableList<QuestionItemContent>>> = _questionList

    private val _questionId = MutableLiveData<Int>()
    val questionId: LiveData<Int> get() = _questionId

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
    fun getQuestionListItem(){
        baseViewModelScope.launch {
            showLoading()

            _questionList.postValue(
                UiState.Success(
                    mutableListOf(
                        QuestionItemContent(
                            null,
                            "민하",
                            true,
                            100,
                            "데이터베이스",
                            "TCP와 UDP의 차이??"
                        ),
                        QuestionItemContent(
                            "",
                            "민하",
                            false,
                            100,
                            "데이터베이스",
                            "TCP와 UDP의 차이??"
                        ),
                        QuestionItemContent(
                            "",
                            "민하",
                            false,
                            100,
                            "데이터베이스",
                            "TCP와 UDP의 차이??"
                        ),
                        QuestionItemContent(
                            "",
                            "민하",
                            true,
                            100,
                            "데이터베이스",
                            "TCP와 UDP의 차이??"
                        ),
                        QuestionItemContent(
                            "",
                            "민하",
                            true,
                            100,
                            "데이터베이스",
                            "TCP와 UDP의 차이??"
                        )
                    )

                )
            )
            dismissLoading()
        }
    }

    // chip 클릭시 상태 변경
    fun changeChipsState(key: String){
        baseViewModelScope.launch {
            _chipsClickState.value!!.successOrNull()!![key] =
                !_chipsClickState.value!!.successOrNull()!![key]!!
        }
    }

    fun setQuestionId(id: Int){
        _questionId.postValue(id)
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

    override fun listItemClickEvent(questionItemContent: QuestionItemContent) {
        _questionSideEffect.postValue(
            QuestionBoardSideEffects.ListItemClick(
                questionItemContent
            )
        )
    }
}