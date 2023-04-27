package com.d208.codespeed.ui.interview

import android.annotation.SuppressLint
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.data.remote.InternalServerErrorException
import com.d208.codespeed.data.remote.ServerNotFoundException
import com.d208.codespeed.domain.model.interview.VoiceModel
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.onSuccess
import com.d208.codespeed.domain.usecase.interview.GetVoiceUseCase
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "InterviewViewModel_코드스피드"

@HiltViewModel
@SuppressLint("LongLogTag")
class InterviewViewModel @Inject constructor(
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

    var questions = arrayListOf<String>(
        "HTTP의 메소드 중 GET과 POST를 비교해서 설명하세요",
        "SQL과 NoSQL의 차이점을 설명하세요",
        "데드락의 발생 조건을 설명하세요"
    )

    init {
        _isAnswerMode.postValue(false)
    }

    // 에러가 발생하였을 때 재요청 하는 함수 LiveData
    private val _errorFunction = MutableLiveData<Int>(-1)
    val errorFunction: LiveData<Int> get() = _errorFunction

    // TTS 음성 파일 Url
    private val _voice = MutableLiveData<UiState<VoiceModel>>(UiState.Loading)
    val voice: LiveData<UiState<VoiceModel>> get() = _voice

    fun getVoice() = baseViewModelScope.launch {
        _voice.postValue(UiState.Loading)
        showLoading()
        getVoiceUseCase(questions[questionNum])
            .onSuccess {
                _voice.postValue(UiState.Success(it))
                dismissLoading()
                _errorFunction.postValue(-1)
            }
            .onError { e ->
                catchError(e)
                dismissLoading()
                _errorFunction.postValue(0)
            }
    }

}