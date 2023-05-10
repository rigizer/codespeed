package com.d208.codespeed.ui.question.add_answer

import android.annotation.SuppressLint
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.data.remote.InternalServerErrorException
import com.d208.codespeed.data.remote.ServerNotFoundException
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.onSuccess
import com.d208.codespeed.domain.usecase.question.WriteAnswerApi
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "코스_ QuestionAddAnsViewModel"

@HiltViewModel
class QuestionAddAnsViewModel @Inject constructor(
    private val writeAnswerApi: WriteAnswerApi
): BaseViewModel(), QuestionAddAnsEventHandler {
    private val _addAnsSideEffect = SingleLiveEvent<QuestionAddAnsSideEffects>()
    val addAnsSideEffect: LiveData<QuestionAddAnsSideEffects> get() = _addAnsSideEffect

    private val _questionId = MutableLiveData<Int>()
    val questionId: LiveData<Int> get() = _questionId

    private val _questionTitle = MutableLiveData<String>()
    val questionTitle: LiveData<String> get() = _questionTitle

    private val _answerLen = MutableLiveData<UiState<Int>>(UiState.Loading)
    val answerLen: LiveData<UiState<Int>> get() = _answerLen

    fun setQuestionId(id: Int){
        _questionId.postValue(id)
    }

    fun setQuestionTitle(title: String){
        _questionTitle.postValue(title)
    }

    @SuppressLint("LongLogTag")
    fun writeAnswer(questionId: Int, content: String){
        baseViewModelScope.launch {
            showLoading()
            writeAnswerApi(questionId, content)
                .onSuccess {
                    _addAnsSideEffect.postValue(
                        QuestionAddAnsSideEffects.NavigateAnswerFragment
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