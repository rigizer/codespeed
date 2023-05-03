package com.d208.codespeed.ui.question.detail

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState
import kotlinx.coroutines.launch

class QuestionDetailViewModel: BaseViewModel(), QuestionDetailHandler {
    private val _questionDetailSideEffect = SingleLiveEvent<QuestionDetailSideEffects>()
    val questionDetailSideEffect: LiveData<QuestionDetailSideEffects> get() = _questionDetailSideEffect

    private val _questionCommentItem = MutableLiveData<UiState<QuestionCommentItem>>(UiState.Loading)
    val questionCommentItem: LiveData<UiState<QuestionCommentItem>> get() = _questionCommentItem

    private val _questionId = MutableLiveData<Int>()
    val questionId: LiveData<Int> get() = _questionId

    fun getCommentItem(){
        baseViewModelScope.launch {
            showLoading()
            _questionCommentItem.postValue(
                UiState.Success(
                    QuestionCommentItem(
                        null,
                        "승우",
                        true,
                        100,
                        "TCP는 연결형 서비스를 지원하는 전송계층 프로토콜이고, UDP는 비연결형 서비스를 지원하는 전송계층 프로토콜이다.\n" +
                                "\n" +
                                "TCP는 신뢰성 있는 데이터 전달 방식과 흐름제어 및 혼잡제어를 제공하여 신뢰성이 중요한 서비스에서, UDP는 속도가 빨라서 연속성이 중요한 서비스에 사용한다."
                    )
                )
            )
            dismissLoading()
        }
    }

    fun setQuestionId(id: Int){
        _questionId.postValue(id)
    }

    override fun bookMarkClickEvent() {
        _questionDetailSideEffect.postValue(
            QuestionDetailSideEffects.BookMarkClick
        )
    }

    override fun recommendClickEvent() {
        _questionDetailSideEffect.postValue(
            QuestionDetailSideEffects.RecommendClick
        )
    }

    override fun commentClickEvent() {
        _questionDetailSideEffect.postValue(
            QuestionDetailSideEffects.CommentClick
        )
    }
}