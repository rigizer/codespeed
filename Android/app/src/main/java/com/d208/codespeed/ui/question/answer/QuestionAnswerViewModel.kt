package com.d208.codespeed.ui.question.answer

import android.annotation.SuppressLint
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.data.remote.TokenExpiredException
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.usecase.question.GetAnswerListApi
import com.d208.codespeed.domain.usecase.question.SetAnswerRecommendApi
import com.d208.codespeed.ui.base.BaseViewModel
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

    // 페이징 데이터 요청 및 캐시
    fun getAnswerContent(
        questionId: Int
    ): LiveData<PagingData<AnswerContentUiModel>> {
        return pagingRepository
            .getAnsItemsByPaging(this, getAnswerListApi, questionId)
            .cachedIn(baseViewModelScope)
    }

    // 추천해요 클릭 서버 통신
    fun setAnswerRecommend(id: Int){
        baseViewModelScope.launch {
            setAnswerRecommendApi(id)
                .onError { e ->
                    when(e){
                        is TokenExpiredException -> catchError(e)
                        else -> setError(2)
                    }
                }
        }
    }

    override fun writeAnsFabClickEvent() {
        _answerEventHandler.postValue(
            QuestionAnswerSideEffects.WriteAnsFabClick
        )
    }
}