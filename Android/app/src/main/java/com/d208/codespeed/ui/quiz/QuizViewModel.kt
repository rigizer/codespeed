package com.d208.codespeed.ui.quiz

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
import kotlinx.coroutines.*
import javax.inject.Inject

private const val TAG = "QuizViewModel_코드스피드"

@HiltViewModel
class QuizViewModel @Inject constructor(
    private val getQuizListUseCase: GetQuizListUseCase
) : BaseViewModel(), QuizEventHandler {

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

    // 레벨업 여부
    private val _levelUp = MutableLiveData(false)
    val levelUp: LiveData<Boolean> get() = _levelUp

    // 타이머 시작
    private val _timerEvent = SingleLiveEvent<Boolean>()
    val timerEvent: LiveData<Boolean> get() = _timerEvent

    // 퀴즈 문제 받기
    fun getQuizListData() = baseViewModelScope.launch {
        _quizList.postValue(UiState.Loading)
        showLoading()
        getQuizListUseCase()
            .onSuccess {
                _quizList.postValue(UiState.Success(it.map { data -> data.toUi() }))
                dismissLoading()
                _timerEvent.postValue(true)
            }
            .onError {
                dismissLoading()
                setError(1)
                _timerEvent.postValue(false)
            }
    }

    // 타이머 시간 갱신
    fun setTimerCount(time: Long) {
        _timerCount.value = time.toInt()
    }

    // 퀴즈 O,X 버튼 클릭
    fun choiceAnswer(solve: Int) = baseViewModelScope.launch {
        val data = _quizList.value!!.successOrNull()?.get(_quizIndex.value!!)!! // 현재 질문에 대한 정보
        _solveList.add(SolveUiModel(data.questionId, solve)) // 사용자 답변 리스트에 현재 답변 추기
        _correct.value = solve == data.answer // 정답 여부 체크
        _quizStatus.postValue("answer") // 화면 해설 화면으로 전환
        _quizAnswer.postValue(data.answer) // 현재 문제 정답 갱신
        _explanation.postValue(data.explanation) // 현재 문제 해설 갱신
        _levelUp.postValue(false) // 레벨업 여부 갱신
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

        CoroutineScope(Dispatchers.Main).launch {

            withContext(Dispatchers.Main){
                _quizResult.postValue(
                    UiState.Success(
                        QuizResultUiModel(
                            7,
                            80,
                            1,
                            0,
                            listOf(100, 200, 300, 400, 500),
                            "응애 삐약이"
                        )
                    )
                )
                delay(1000)
            }

            withContext(Dispatchers.Main){
                _quizResult.postValue(
                    UiState.Success(
                        QuizResultUiModel(
                            7,
                            20,
                            2,
                            80,
                            listOf(100, 200, 300, 400, 500),
                            "응아 삐약이"
                        )
                    )
                )
                delay(1000)
            }

            withContext(Dispatchers.Main){
                _quizResult.postValue(
                    UiState.Success(
                        QuizResultUiModel(
                            7,
                            200,
                            5,
                            20,
                            listOf(100, 200, 300, 400, 500),
                            "헬로 삐약이"
                        )
                    )
                )
            }

        }

//        _quizResult.postValue(
//            UiState.Success(
//                QuizResultUiModel(
//                    7,
//                    80,
//                    2,
//                    10,
//                    listOf(100, 200, 300, 400, 500),
//                    "삐약 삐약이"
//                )
//            )
//        )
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
    override fun navigateQuizFragment() =
        _quizStartSideEffect.postValue(QuizStartSideEffects.NavigateQuizFragment)

    // 퀴즈 결과 화면으로 이동
    override fun navigateQuizFinishFragment() =
        _quizSideEffect.postValue(QuizSideEffects.NavigateQuizFinishFragment)

    // 홈 화면으로 이동
    override fun navigateHomeFragment() =
        _quizFinishSideEffect.postValue(QuizFinishSideEffects.NavigateHomeFragment)

    override fun clickYes() = _quizSideEffect.postValue(QuizSideEffects.NavigateQuizFinishFragment)
//        _quizSideEffect.postValue(QuizSideEffects.ClickYesButton)

    override fun clickNo() = _quizSideEffect.postValue(QuizSideEffects.ClickNoButton)

    override fun nextQuestion() { // 다음 문제로 넘어가고 10문제 다 풀면 결과 페이지로 이동
        if (_quizIndex.value == 9) _quizSideEffect.postValue(QuizSideEffects.NavigateQuizFinishFragment)
        else _quizSideEffect.postValue(QuizSideEffects.ClickNextButton)
    }
}