package com.d208.codespeed.ui.interview

import android.annotation.SuppressLint
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.data.remote.TokenExpiredException
import com.d208.codespeed.domain.model.interview.InterviewQuestionDomainModel
import com.d208.codespeed.domain.model.interview.VoiceModel
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.onSuccess
import com.d208.codespeed.domain.usecase.interview.GetInterviewQuestionUseCase
import com.d208.codespeed.domain.usecase.interview.GetInterviewResultUseCase
import com.d208.codespeed.domain.usecase.interview.GetVoiceUseCase
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.base.successOrNull
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

private const val TAG = "InterviewViewModel_코드스피드"

@HiltViewModel
@SuppressLint("LongLogTag")
class InterviewViewModel @Inject constructor(
    private val getVoiceUseCase: GetVoiceUseCase,
    private val getInterviewQuestionUseCase: GetInterviewQuestionUseCase,
    private val getInterviewResultUseCase: GetInterviewResultUseCase
) : BaseViewModel(), InterviewEventHandler {

    private var _isAnswerMode = MutableLiveData<Boolean>()
    val isAnswerMode: LiveData<Boolean> get() = _isAnswerMode

    fun setInterviewMode(isAnswerMode: Boolean) {
        _isAnswerMode.postValue(isAnswerMode)
    }

    private var _questionNum: Int = 0
    val questionNum: Int get() = _questionNum

    fun setQuestionNum() {
        _questionNum += 1
    }

    fun resetQuestionNum() {
        _questionNum = 0
    }

    // questions : 면접 문제 - C언어와 C++언어의 차이점을 설명하세요
    // questionsId : 면접 문제 id - 46
    val questions = arrayListOf<String>()
    val questionsId = arrayListOf<Int>()

    private val _interviewQuestions = SingleLiveEvent<UiState<List<InterviewQuestionDomainModel>>>()
    val interviewQuestions: LiveData<UiState<List<InterviewQuestionDomainModel>>> get() = _interviewQuestions

    fun getInterviewQuestions() = baseViewModelScope.launch {
        _interviewQuestions.postValue(UiState.Loading)
        showLoading()

        getInterviewQuestionUseCase()
            .onSuccess {
                _interviewQuestions.postValue(UiState.Success(it))
                dismissLoading()
            }
            .onError { e ->
                dismissLoading()
                when (e) {
                    is TokenExpiredException -> catchError(e)
                    else -> setError(2)
                }
            }
    }

    // TTS 음성 파일 Url
    private val _voice = SingleLiveEvent<UiState<VoiceModel>>()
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
    private val _interviewResultList =
        MutableLiveData<UiState<List<InterviewResultUiModel>>>(UiState.Loading)
    val interviewResultList: LiveData<UiState<List<InterviewResultUiModel>>> get() = _interviewResultList

    // 면접 결과 데이터 수신 boolean
    private val _resultChanged = MutableLiveData(false)
    val resultChanged: LiveData<Boolean> get() = _resultChanged

    // 면접 결과 상세 화면 데이터
    private val _interviewDetailData = MutableLiveData<InterviewDetailUiModel>()
    val interviewDetailData: LiveData<InterviewDetailUiModel> get() = _interviewDetailData

    init {
//        _isAnswerMode.postValue(false)
        _resultChanged.postValue(false)
        _firstResult.value = InterviewResultUiModel(1, "true", true)
        _secondResult.value = InterviewResultUiModel(2, "true", false)
        _thirdResult.value = InterviewResultUiModel(3, "true", true)
        _interviewDetailData.postValue(InterviewDetailUiModel("", "", false))
    }

    fun getVoice() = baseViewModelScope.launch {
        _voice.postValue(UiState.Loading)
        showLoading()

        getVoiceUseCase(questions[questionNum])
            .onSuccess {
                _voice.postValue(UiState.Success(it))
                dismissLoading()
            }
            .onError { e ->
                dismissLoading()
                when (e) {
                    is TokenExpiredException -> catchError(e)
                    else -> setError(1)
                }
            }
    }


    fun addAnswerData(data: InterviewAnswerUiModel) {
        _answerList.add(data)
    }


    fun getInterviewResultData() = baseViewModelScope.launch {
        _interviewResultList.postValue(UiState.Loading)
        _resultChanged.postValue(false)
        showLoading()
        getInterviewResultUseCase(_answerList.map { it.toDomain() }.toMutableList())
            .onSuccess {

                withContext(Dispatchers.IO) {
                    _interviewResultList.postValue(UiState.Success(it.map { data -> data.toUi() }))
                }

                withContext(Dispatchers.Main) {
                    _firstResult.postValue(_interviewResultList.value!!.successOrNull()!![0])
                    _secondResult.postValue(_interviewResultList.value!!.successOrNull()!![1])
                    _thirdResult.value = _interviewResultList.value!!.successOrNull()!![2]
                    _resultChanged.postValue(true)
                    dismissLoading()
                }
            }
            .onError { e ->
                dismissLoading()
                when (e) {
                    is TokenExpiredException -> catchError(e)
                    else -> setError(3)
                }
            }
    }

    override fun navigateFirstDetailFragment() {
        _interviewSideEffects.postValue(InterviewSideEffects.NavigateFirstDetailFragment)
        _interviewDetailData.postValue(
            InterviewDetailUiModel(
                questions[0],
                _interviewResultList.value!!.successOrNull()!![0].solution,
                _interviewResultList.value!!.successOrNull()!![0].answer
            )
        )
    }

    override fun navigateSecondDetailFragment() {
        _interviewSideEffects.postValue(InterviewSideEffects.NavigateSecondDetailFragment)
        _interviewDetailData.postValue(
            InterviewDetailUiModel(
                questions[1],
                _interviewResultList.value!!.successOrNull()!![1].solution,
                _interviewResultList.value!!.successOrNull()!![1].answer
            )
        )
    }

    override fun navigateThirdDetailFragment() {
        _interviewSideEffects.postValue(InterviewSideEffects.NavigateThirdDetailFragment)
        _interviewDetailData.postValue(
            InterviewDetailUiModel(
                questions[2],
                _interviewResultList.value!!.successOrNull()!![2].solution,
                _interviewResultList.value!!.successOrNull()!![2].answer
            )
        )
    }

    override fun navigateHomeFragment() =
        _interviewSideEffects.postValue(InterviewSideEffects.NavigateHomerFragment)

}
