package com.d208.codespeed.ui.question.add_answer

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState

class QuestionAddAnsViewModel: BaseViewModel(), QuestionAddAnsEventHandler {
    private val _addAnsSideEffect = SingleLiveEvent<QuestionAddAnsSideEffects>()
    val addAnsSideEffect: LiveData<QuestionAddAnsSideEffects> get() = _addAnsSideEffect

    private val _answerLen = MutableLiveData<UiState<Int>>()
    val answerLen: LiveData<UiState<Int>> get() = _answerLen

    fun setAnswerLen(length: Int){
        _answerLen.postValue(
            UiState.Success(length)
        )
    }

    override fun writeClickEvent() {
        _addAnsSideEffect.postValue(
            QuestionAddAnsSideEffects.WriteClick
        )
    }
}