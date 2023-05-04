package com.d208.codespeed.ui.interview

import android.annotation.SuppressLint
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.domain.model.interview.InterviewQuestionDomainModel
import com.d208.codespeed.domain.model.interview.VoiceModel
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.onSuccess
import com.d208.codespeed.domain.usecase.interview.GetInterviewQuestionUseCase
import com.d208.codespeed.domain.usecase.interview.GetVoiceUseCase
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "InterviewViewModel_코드스피드"
@HiltViewModel
@SuppressLint("LongLogTag")
class InterviewViewModel @Inject constructor(
    private val getInterviewQuestionUseCase: GetInterviewQuestionUseCase,
    private val getVoiceUseCase: GetVoiceUseCase
) : BaseViewModel() {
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

    // questions : 면접 문제 - C언어와 C++언어의 차이점을 설명하세요
    // questionsId : 면접 문제 id - 46
    val questions = arrayListOf<String>()
    val questionsId = arrayListOf<Int>()

    private val _interviewQuestions = MutableLiveData<UiState<List<InterviewQuestionDomainModel>>>(UiState.Loading)
    val interviewQuestions: LiveData<UiState<List<InterviewQuestionDomainModel>>> get() = _interviewQuestions

    fun getInterviewQuestions() = baseViewModelScope.launch {
        _interviewQuestions.postValue(UiState.Loading)
        showLoading()

        getInterviewQuestionUseCase()
            .onSuccess {
                _interviewQuestions.postValue(UiState.Success(it))
                dismissLoading()
            }
            .onError {
                dismissLoading()
                setError(2)
            }
    }

    // TTS 음성 파일 Url
    private val _voice = MutableLiveData<UiState<VoiceModel>>(UiState.Loading)
    val voice: LiveData<UiState<VoiceModel>> get() = _voice

    // 사용자 모의 면접 문제 답변 리스트
    private val _answerList = mutableListOf<InterViewAnswerUiModel>()
    val answerList: MutableList<InterViewAnswerUiModel> get() = _answerList

    fun getVoice() = baseViewModelScope.launch {
        _voice.postValue(UiState.Loading)
        showLoading()

        getVoiceUseCase(questions[questionNum])
            .onSuccess {
                _voice.postValue(UiState.Success(it))
                dismissLoading()
            }
            .onError {
                dismissLoading()
                setError(1)
            }
    }

    fun addAnswerData(data: InterViewAnswerUiModel){
        _answerList.add(data)
        Log.d(TAG, "addAnswerData: $_answerList")
    }

    init {
        _isAnswerMode.postValue(false)
    }
}
