package com.d208.codespeed.ui.quiz

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.onSuccess
import com.d208.codespeed.domain.usecase.quiz.GetQuizListUseCase
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.base.successOrNull
import com.d208.codespeed.ui.quiz.sideeffects.QuizFinishSideEffects
import com.d208.codespeed.ui.quiz.sideeffects.QuizSideEffects
import com.d208.codespeed.ui.quiz.sideeffects.QuizStartSideEffects
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "QuizViewModel_코드스피드"
@HiltViewModel
class QuizViewModel @Inject constructor(
    private val getQuizListUseCase: GetQuizListUseCase
) : BaseViewModel(),QuizEventHandler {

    private val _quizStartSideEffect = SingleLiveEvent<QuizStartSideEffects>()
    val quizStartSideEffects: LiveData<QuizStartSideEffects> get() = _quizStartSideEffect

    private val _quizSideEffect = SingleLiveEvent<QuizSideEffects>()
    val quizSideEffects: LiveData<QuizSideEffects> get() = _quizSideEffect

    private val _quizFinishSideEffect = SingleLiveEvent<QuizFinishSideEffects>()
    val quizFinishSideEffect: LiveData<QuizFinishSideEffects> get() = _quizFinishSideEffect

    //현재 어떤 상태인지 (질문 or 정답)
    private val _quizStatus = MutableLiveData("question")
    val quizStatus: LiveData<String> get() = _quizStatus

    // 사용자의 퀴즈 답변 리스트
    private val _solveList = mutableListOf<SolveUiModel>()
    val solveList: MutableList<SolveUiModel> get() = _solveList

    // 퀴즈 문제 정보 리스트
    private val _quizList = MutableLiveData<UiState<List<QuizUiModel>>>(UiState.Loading)
    val quizList: LiveData<UiState<List<QuizUiModel>>> get() = _quizList

    // 현재 문제 index
    private val _quizIndex = MutableLiveData(0)
    val quizIndex: LiveData<Int> get() = _quizIndex

    // 현재 문제 진행도
    private val _quizProgress = MutableLiveData("1/10")
    val quizProgress: LiveData<String> get() = _quizProgress

    // 현재 문제 정답
    private val _quizAnswer = MutableLiveData(0)
    val quizAnswer: LiveData<Int> get() = _quizAnswer

    // 정답 여부
    private val _correct = MutableLiveData(false)
    val correct: LiveData<Boolean> get() = _correct

    // 현재 문제 해설
    private val _explanation = MutableLiveData("")
    val explanation: LiveData<String> get() = _explanation

    // 남은 시간
    private val _timerCount = MutableLiveData(60)
    val timerCount: LiveData<Int> get() = _timerCount

    // 퀴즈 결과
    private val _quizResult = MutableLiveData<UiState<QuizResultUiModel>>(UiState.Loading)
    val quizResult: LiveData<UiState<QuizResultUiModel>> get() = _quizResult

    private val _errorFunction = MutableLiveData(-1)
    val errorFunction: LiveData<Int> get() = _errorFunction

    // 퀴즈 문제 받기
    fun getQuizListData() = baseViewModelScope.launch {
        _quizList.postValue(UiState.Loading)

//        getQuizListUseCase()
//            .onSuccess {
//                _quizList.postValue(UiState.Success(it.map {data -> data.toUi()}))
//                _errorFunction.postValue(-1)
//            }
//            .onError {
//                _errorFunction.postValue(1)
//            }
        _quizList.postValue(
            UiState.Success(listOf(
                QuizUiModel(1,"HTTP의 GET과 POST를 비교해서 설명하세요. 주소창에 naver.com을 치면 일어나는 일을 설명하세요.", 2,"HTTP 메소드 중 데이터가 Body에 담기는 방식은 POST이다.\nGET 방식은 데이터가 Header의 url에 담긴다."),
                QuizUiModel(2,"TCP와 UDP의 차이점을 설명하세요.", 1,"23"),
                QuizUiModel(3,"HTTP와 HTTPS의 차이점을 설명하세요.", 1,"23"),
                QuizUiModel(4,"주소창에 naver.com을 치면 일어나는 일을 설명하세요.", 1,"23"),
                QuizUiModel(5,"쿠키와 세션의 차이점을 설명하세요.", 1,"23"),
                QuizUiModel(6,"REST와 REST API, RESTFUL에 대해 설명하세요.", 1,"23"),
                QuizUiModel(7," DNS와 DNS 서버에 대해 설명하세요.", 1,"23"),
                QuizUiModel(8,"URI와 URL과 URN의 차이점을 설명하세요.", 1,"23"),
                QuizUiModel(9,"OSI 7계층에 대해 설명하세요.", 1,"23"),
                QuizUiModel(10,"프록시 서버에 대해 설명하세요.", 1,"23"),
            ))
        )
    }

    // 타이머 시간 갱신
    fun setTimerCount(time : Long){
        _timerCount.value = time.toInt()
    }

    // 퀴즈 O,X 버튼 클릭
    fun choiceAnswer(solve:Int) = baseViewModelScope.launch {
        val data = _quizList.value!!.successOrNull()?.get(_quizIndex.value!!)!! // 현재 질문에 대한 정보
        _solveList.add(SolveUiModel(data.questionId,solve)) // 사용자 답변 리스트에 현재 답변 추기
        _correct.value = solve == data.answer // 정답 여부 체크
        _quizStatus.postValue("answer") // 화면 해설 화면으로 전환
        _quizAnswer.postValue(data.answer) // 현재 문제 정답 갱신
        _explanation.postValue(data.explanation) // 현재 문제 해설 갱신
    }

    // 다음 퀴즈 문제
    fun nextQuiz() = baseViewModelScope.launch {
        _quizStatus.postValue("question") // 화면 해설 화면으로 전환
        _quizIndex.value = _quizIndex.value?.plus(1) // 다음 문제로 인덱스 세팅
        _quizProgress.postValue("${_quizIndex.value?.plus(1)}/10") // 다음 진행도로 인덱스 세팅
    }

    // 퀴즈 결과 받기
    fun getQuizResultData() = baseViewModelScope.launch {
        _quizResult.postValue(UiState.Loading)
//        solveData: List<SolveUiModel>
        _quizResult.postValue(UiState.Success(QuizResultUiModel(7,80)))
    }

    // 퀴즈 정보 및 사용자 답변 초기화
    fun initInfo() {
        _quizStatus.postValue("question")
        _quizIndex.postValue(0)
        _quizAnswer.postValue(0)
        _quizProgress.postValue("1/10")
        _solveList.clear()
        _correct.postValue(false)
        _explanation.postValue("")
        _quizList.postValue(UiState.Loading)
        _timerCount.postValue(60)
    }

    // 퀴즈 화면으로 이동
    override fun navigateQuizFragment() = _quizStartSideEffect.postValue(QuizStartSideEffects.NavigateQuizFragment)

    // 퀴즈 결과 화면으로 이동
    override fun navigateQuizFinishFragment() = _quizSideEffect.postValue(QuizSideEffects.NavigateQuizFinishFragment)

    // 홈 화면으로 이동
    override fun navigateHomeFragment() = _quizFinishSideEffect.postValue(QuizFinishSideEffects.NavigateHomeFragment)

    override fun clickYes() = _quizSideEffect.postValue(QuizSideEffects.NavigateQuizFinishFragment)
//        _quizSideEffect.postValue(QuizSideEffects.ClickYesButton)

    override fun clickNo() = _quizSideEffect.postValue(QuizSideEffects.ClickNoButton)

    override fun nextQuestion() { // 다음 문제로 넘어가고 10문제 다 풀면 결과 페이지로 이동
        if(_quizIndex.value == 9) _quizSideEffect.postValue(QuizSideEffects.NavigateQuizFinishFragment)
        else _quizSideEffect.postValue(QuizSideEffects.ClickNextButton)
    }
}