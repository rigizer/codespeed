package com.d208.codespeed.ui.question.detail

import android.annotation.SuppressLint
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.data.remote.InternalServerErrorException
import com.d208.codespeed.data.remote.ServerNotFoundException
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.onSuccess
import com.d208.codespeed.domain.usecase.question.GetBestAnswerApi
import com.d208.codespeed.domain.usecase.question.GetQuestionDetailApi
import com.d208.codespeed.domain.usecase.question.SetBookmarkApi
import com.d208.codespeed.domain.usecase.question.SetQuestionRecommendApi
import com.d208.codespeed.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "코스_QuestionDetailViewModel"

@SuppressLint("LongLogTag")
@HiltViewModel
class QuestionDetailViewModel @Inject constructor(
    private val questionDetailApi: GetQuestionDetailApi,
    private val setBookmarkApi: SetBookmarkApi,
    private val setRecommendApi: SetQuestionRecommendApi,
    private val getBestAnswerApi: GetBestAnswerApi
): BaseViewModel(), QuestionDetailHandler {
    private val _questionDetailSideEffect = SingleLiveEvent<QuestionDetailSideEffects>()
    val questionDetailSideEffect: LiveData<QuestionDetailSideEffects> get() = _questionDetailSideEffect

    private val _questionContent = MutableLiveData<QuestionDetailUiModel>()
    val questionContent: LiveData<QuestionDetailUiModel> get() = _questionContent

    private val _bestAnswer = MutableLiveData<BestAnswerUiModel?>()
    val bestAnswer: LiveData<BestAnswerUiModel?> get() = _bestAnswer

    private val _questionId = MutableLiveData<Int>()
    val questionId: LiveData<Int> get() = _questionId

    private val _bookmarkState = MutableLiveData<Boolean>()
    val bookmarkState: LiveData<Boolean> get() = _bookmarkState

    private val _recommendState = MutableLiveData<Boolean>()
    val recommendState: LiveData<Boolean> get() = _recommendState

    private val _recommendCnt = MutableLiveData<Int>()
    val recommendCnt: LiveData<Int> get() = _recommendCnt

    private val _bestAnswerState = MutableLiveData<Boolean>()
    val bestAnswerState: LiveData<Boolean> get() = _bestAnswerState

    // 질문 내용 불러오기
    fun getQuestionDetail(id: Int){
        baseViewModelScope.launch {
            showLoading()
            questionDetailApi(id)
                .onSuccess {
                    setQuestionContent(it.toUI())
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

    private fun setQuestionContent(detail: QuestionDetailUiModel){
        _questionContent.postValue(detail)
    }

    // 북마크 클릭 서버 통신
    fun setBookmark(id: Int){
        baseViewModelScope.launch {
            setBookmarkApi(id)
                .onSuccess {
                    setBookmarkState(it)
                }.onError { e ->
                    when (e) {
                        is ServerNotFoundException -> Log.e(TAG, "checkAppState: 서버 찾지 못함")
                        is InternalServerErrorException -> Log.e(TAG, "checkAppState: 서버 내부 오류")
                        else -> catchError(e)
                    }
                }
        }
    }

    fun setBookmarkState(isClicked: Boolean){
        _bookmarkState.postValue(isClicked)
    }

    // 추천해요 클릭 서버 통신
    fun setRecommend(id: Int){
        baseViewModelScope.launch {
            setRecommendApi(id)
                .onSuccess {
                    setRecommendState(it)
                    setRecommendCntText(it)
                }.onError { e ->
                    when (e) {
                        is ServerNotFoundException -> Log.e(TAG, "checkAppState: 서버 찾지 못함")
                        is InternalServerErrorException -> Log.e(TAG, "checkAppState: 서버 내부 오류")
                        else -> catchError(e)
                    }
                }
        }
    }

    fun setRecommendState(isClicked: Boolean){
        _recommendState.postValue(isClicked)
    }

    fun setRecommendCnt(cnt: Int){
        _recommendCnt.postValue(cnt)
    }

    private fun setRecommendCntText(recommend: Boolean){
        if (!recommend){
            setRecommendCnt(_recommendCnt.value!!-1)
        } else{
            setRecommendCnt(_recommendCnt.value!!+1)
        }
    }

    // 베스트 답변 불러오기
    fun getBestAnswer(questionId: Int){
        baseViewModelScope.launch {
            getBestAnswerApi(questionId)
                .onSuccess {
                    setBestAnswer(it?.toUi())
                    setBestAnswerState(it?.toUi())
                }.onError { e ->
                    when (e) {
                        is ServerNotFoundException -> Log.e(TAG, "checkAppState: 서버 찾지 못함")
                        is InternalServerErrorException -> Log.e(TAG, "checkAppState: 서버 내부 오류")
                        else -> catchError(e)
                    }
                }
        }
    }

    private fun setBestAnswer(bestAnswer: BestAnswerUiModel?){
        if (bestAnswer != null){
            _bestAnswer.postValue(bestAnswer)
        }
    }

    private fun setBestAnswerState(bestAnswer: BestAnswerUiModel?){
        if (bestAnswer != null){
            _bestAnswerState.postValue(true)
        } else{
            _bestAnswerState.postValue(false)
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