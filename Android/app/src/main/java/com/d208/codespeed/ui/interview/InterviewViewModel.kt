package com.d208.codespeed.ui.interview

import android.annotation.SuppressLint
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.domain.model.interview.VoiceModel
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.onSuccess
import com.d208.codespeed.domain.usecase.interview.GetInterviewResultUseCase
import com.d208.codespeed.domain.usecase.interview.GetVoiceUseCase
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.base.successOrNull
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

private const val TAG = "InterviewViewModel_코드스피드"
@HiltViewModel
@SuppressLint("LongLogTag")
class InterviewViewModel @Inject constructor(
    private val getVoiceUseCase: GetVoiceUseCase,
    private val getInterviewResultUseCase: GetInterviewResultUseCase
) : BaseViewModel(), InterviewEventHandler {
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

    // TTS 음성 파일 Url
    private val _voice = MutableLiveData<UiState<VoiceModel>>(UiState.Loading)
    val voice: LiveData<UiState<VoiceModel>> get() = _voice

    // 사용자 모의 면접 문제 답변 리스트
    private val _answerList = mutableListOf<InterviewAnswerUiModel>()
    val answerList: MutableList<InterviewAnswerUiModel> get() = _answerList

    // 뷰 모델 이벤트
    private val _interviewSideEffects = SingleLiveEvent<InterviewSideEffects>()
    val interviewSideEffects: LiveData<InterviewSideEffects> get() = _interviewSideEffects

    // 첫 번째 결과
    private val _firstResult = MutableLiveData<InterviewResultUiModel>()
    val firstResult: LiveData<InterviewResultUiModel> get() = _firstResult

    // 두 번째 결과
    private val _secondResult = MutableLiveData<InterviewResultUiModel>()
    val secondResult: LiveData<InterviewResultUiModel> get() = _secondResult

    // 세 번째 결과
    private val _thirdResult = MutableLiveData<InterviewResultUiModel>()
    val thirdResult: LiveData<InterviewResultUiModel> get() = _thirdResult

    // 면접 결과 리스트
    private val _interviewResultList = MutableLiveData<UiState<List<InterviewResultUiModel>>>(UiState.Loading)
    val interviewResultList: LiveData<UiState<List<InterviewResultUiModel>>> get() = _interviewResultList

    init {
        _firstResult.value = InterviewResultUiModel(1,"true",true)
        _secondResult.value = InterviewResultUiModel(2,"true",false)
        _thirdResult.value = InterviewResultUiModel(3,"true",true)
    }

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
    
    fun addAnswerData(data: InterviewAnswerUiModel){
        _answerList.add(data)
        Log.d(TAG, "addAnswerData: $_answerList")
    }

    fun getInterviewResultData() = baseViewModelScope.launch{
        _interviewResultList.postValue(UiState.Loading)
        showLoading()

        getInterviewResultUseCase(_answerList.map { it.toDomain() }.toMutableList())
            .onSuccess {

                withContext(Dispatchers.IO){
                    _interviewResultList.postValue(UiState.Success(it.map { data -> data.toUi() }))
                }

                withContext(Dispatchers.IO){
                    _firstResult.postValue(_interviewResultList.value!!.successOrNull()!![0])
                    _secondResult.postValue(_interviewResultList.value!!.successOrNull()!![0])
                    _thirdResult.postValue(_interviewResultList.value!!.successOrNull()!![0])
                }

                dismissLoading()
            }
            .onError {
                dismissLoading()
                setError(2)
            }
    }

    override fun clickAnswerResult(questionId: Int) = _interviewSideEffects.postValue(InterviewSideEffects.ClickAnswerResult(questionId))
    override fun navigateHomeFragment() = _interviewSideEffects.postValue(InterviewSideEffects.NavigateHomerFragment)

}