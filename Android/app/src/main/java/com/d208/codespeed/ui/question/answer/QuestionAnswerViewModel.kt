package com.d208.codespeed.ui.question.answer

import android.annotation.SuppressLint
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.data.remote.InternalServerErrorException
import com.d208.codespeed.data.remote.ServerNotFoundException
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.onSuccess
import com.d208.codespeed.domain.usecase.question.GetAnswerListApi
import com.d208.codespeed.domain.usecase.question.SetAnswerRecommendApi
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.base.successOrNull
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "코스_QuestionAnswerViewModel"

@HiltViewModel
@SuppressLint("LongLogTag")
class QuestionAnswerViewModel @Inject constructor(
    private val getAnswerListApi: GetAnswerListApi,
    private val setAnswerRecommendApi: SetAnswerRecommendApi,
    private val pagingRepository: QuestionAnsPagingRepository
): BaseViewModel(), QuestionAnswerEventHandler {
    private val _answerEventHandler = SingleLiveEvent<QuestionAnswerSideEffects>()
    val answerEventHandler: LiveData<QuestionAnswerSideEffects> get() = _answerEventHandler

    private val _answerList = MutableLiveData<UiState<MutableList<AnswerContentUiModel>>>(UiState.Loading)
    val answerList:LiveData<UiState<MutableList<AnswerContentUiModel>>> get() = _answerList

    // 답변 내용 불러오기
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

    // 페이징 데이터 요청 및 캐시
    fun getAnswerContent(): LiveData<PagingData<AnswerContentUiModel>>? {
        val contentValue = answerList.value?.successOrNull()
        if (contentValue != null){
            return pagingRepository
                .getAnsItemsByPaging(contentValue)
                .cachedIn(baseViewModelScope)
        }
        return null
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