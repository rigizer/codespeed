package com.d208.codespeed.ui.interview

import androidx.lifecycle.LiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.ui.base.BaseViewModel

private const val TAG = "InterviewViewModel_코드스피드"
class InterviewViewModel: BaseViewModel() {
    private var _isAnswerMode = SingleLiveEvent<Boolean>()
    val isAnswerMode: LiveData<Boolean> get() = _isAnswerMode

    fun setInterviewMode(isAnswerMode: Boolean) {
        _isAnswerMode.postValue(isAnswerMode)
    }

    private var _questionNum: Int = 0
    val questionNum: Int get() = _questionNum

    fun setQuestionNum() {
        _questionNum += 1
    }

    var questions = arrayListOf<String>("HTTP의 메소드 중 GET과 POST를 비교해서 설명하세요", "SQL과 NoSQL의 차이점을 설명하세요", "데드락의 발생 조건을 설명하세요")

    init {
        _isAnswerMode.postValue(false)
    }
}