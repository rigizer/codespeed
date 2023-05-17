package com.d208.codespeed.ui.question.add_question

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.data.remote.InternalServerErrorException
import com.d208.codespeed.data.remote.ServerNotFoundException
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.onSuccess
import com.d208.codespeed.domain.usecase.question.AddQuestionApi
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "코스_AddQuestionViewModel"

@HiltViewModel
class AddQuestionViewModel @Inject constructor(
    private val addQuestionApi: AddQuestionApi
): BaseViewModel(), AddQuestionEventHandler {
    private val _addQuestionSideEffect = SingleLiveEvent<AddQuestionSideEffects>()
    val addQuestionSideEffects: LiveData<AddQuestionSideEffects> get() = _addQuestionSideEffect

    private val _spinnerList = MutableLiveData<UiState<List<String>>>(UiState.Loading)
    val spinnerList: LiveData<UiState<List<String>>> get() = _spinnerList

    private val _questionLen = MutableLiveData<UiState<Int>>(UiState.Loading)
    val questionLen: LiveData<UiState<Int>> get() = _questionLen

    private val _categoryIdx = MutableLiveData<Int>()
    val categoryIdx: LiveData<Int> get() = _categoryIdx

    private val _questionId = MutableLiveData<Int>()
    val questionId: LiveData<Int> get() = _questionId

    // 질문 등록
    fun addQuestion(category: Int, title: String){
        baseViewModelScope.launch {
            showLoading()
            addQuestionApi(category, title)
                .onSuccess {
                    setQuestionId(it)
                    navigateQuestionDetailFragment()
                }.onError { e ->
                    when(e){
                        is ServerNotFoundException -> Log.e(TAG, "checkAppState: 서버 찾지 못함")
                        is InternalServerErrorException -> Log.e(TAG, "checkAppState: 서버 내부 오류")
                        else -> catchError(e)
                    }
                }
            dismissLoading()
        }
    }

    fun getList(){
        baseViewModelScope.launch {
            _spinnerList.postValue(
                UiState.Success(
                    listOf(
                        "네트워크",
                        "운영체제",
                        "데이터베이스",
                        "자료구조",
                        "프로그래밍언어",
                        "디자인패턴"
                    )
                )
            )
        }
    }

    private fun setQuestionId(id: Int){
        _questionId.postValue(id)
    }

    fun setCategoryIdx(idx: Int){
        _categoryIdx.postValue(idx)
    }

    fun setQuestionLen(length: Int){
        _questionLen.postValue(
            UiState.Success(length)
        )
    }

    private fun navigateQuestionDetailFragment(){
        _addQuestionSideEffect.postValue(
            AddQuestionSideEffects.NavigateQuestionDetailFragment
        )
    }

    override fun write() {
        _addQuestionSideEffect.postValue(
            AddQuestionSideEffects.Write
        )
    }
}