package com.d208.codespeed.ui.add_question

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState
import kotlinx.coroutines.launch

class AddQuestionViewModel: BaseViewModel(), AddQuestionEventHandler {
    private val _addQuestionSideEffect = SingleLiveEvent<AddQuestionSideEffects>()
    val addQuestionSideEffects: LiveData<AddQuestionSideEffects> get() = _addQuestionSideEffect

    private val _spinnerList = MutableLiveData<UiState<List<String>>>(UiState.Loading)
    val spinnerList: LiveData<UiState<List<String>>> get() = _spinnerList

    private var _spinnerCategory = MutableLiveData<UiState<String>>()
    var spinnerCategory: LiveData<UiState<String>> = _spinnerCategory

    private val _questionLen = MutableLiveData<UiState<Int>>()
    val questionLen: LiveData<UiState<Int>> get() = _questionLen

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

    fun setSpinnerCategory(category: String){
        _spinnerCategory.postValue(
            UiState.Success(category)
        )
    }

    fun setQuestionLen(length: Int){
        _questionLen.postValue(
            UiState.Success(length)
        )
    }

    override fun write() {
        _addQuestionSideEffect.postValue(
            AddQuestionSideEffects.Write
        )
    }
}