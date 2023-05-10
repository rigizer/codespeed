package com.d208.codespeed.ui.question.answer

import android.annotation.SuppressLint
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.data.remote.InternalServerErrorException
import com.d208.codespeed.data.remote.ServerNotFoundException
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.onSuccess
import com.d208.codespeed.domain.usecase.question.GetAnswerListApi
import com.d208.codespeed.domain.usecase.question.SetAnswerRecommendApi
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "코스_QuestionAnswerViewModel"

@HiltViewModel
@SuppressLint("LongLogTag")
class QuestionAnswerViewModel @Inject constructor(
    private val getAnswerListApi: GetAnswerListApi,
    private val setAnswerRecommendApi: SetAnswerRecommendApi
): BaseViewModel(), QuestionAnswerEventHandler {
    private val _answerEventHandler = SingleLiveEvent<QuestionAnswerSideEffects>()
    val answerEventHandler: LiveData<QuestionAnswerSideEffects> get() = _answerEventHandler

    private val _answerList = MutableLiveData<UiState<MutableList<AnswerContentUiModel>>>(UiState.Loading)
    val answerList:LiveData<UiState<MutableList<AnswerContentUiModel>>> get() = _answerList

    fun getAnswerList(questionId: Int){
        baseViewModelScope.launch {
            showLoading()
            getAnswerListApi(questionId, 0, 99)
                .onSuccess {
                    _answerList.postValue(
                        UiState.Success(
                            it.toUi().content!!.toMutableList()
                        )
                    )
                }
                .onError { e ->
                    when (e) {
                        is ServerNotFoundException -> Log.e(TAG, "checkAppState: 서버 찾지 못함")
                        is InternalServerErrorException -> Log.e(TAG, "checkAppState: 서버 내부 오류")
                        else -> catchError(e)
                    }
                }
            dismissLoading()
        }
    }

    // 추천해요 클릭 서버 통신
    fun setAnswerRecommend(id: Int){
        baseViewModelScope.launch {
            setAnswerRecommendApi(id)
        }
    }

    override fun writeAnsFabClickEvent() {
        _answerEventHandler.postValue(
            QuestionAnswerSideEffects.WriteAnsFabClick
        )
    }
}