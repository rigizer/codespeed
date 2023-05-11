package com.d208.codespeed.ui.mypage.itvhistory

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.data.remote.InternalServerErrorException
import com.d208.codespeed.data.remote.ServerNotFoundException
import com.d208.codespeed.domain.model.interview.InterviewExampleAnswerDomainModel
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.onSuccess
import com.d208.codespeed.domain.usecase.interview.GetInterviewExampleAnswerUseCase
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "ItvHistoryAnswerVm_코스"
@HiltViewModel
class InterviewHistoryAnswerViewModel @Inject constructor(
    private val getInterviewExampleAnswerUseCase: GetInterviewExampleAnswerUseCase
): BaseViewModel() {
    private val _interviewExampleAnswer = MutableLiveData<UiState<InterviewExampleAnswerDomainModel>>(UiState.Loading)
    val interviewExampleAnswer: LiveData<UiState<InterviewExampleAnswerDomainModel>>
    get() = _interviewExampleAnswer

    fun getInterviewExampleAnswer(interviewId: Int) {
        baseViewModelScope.launch {
            _interviewExampleAnswer.postValue(UiState.Loading)
            showLoading()

            getInterviewExampleAnswerUseCase(interviewId)
                .onSuccess {
                    _interviewExampleAnswer.postValue(UiState.Success(it))
                    dismissLoading()
                }
                .onError { e ->
                    dismissLoading()
                    when(e) {
                        is ServerNotFoundException -> Log.e(TAG, "checkAppState: 서버 찾지 못함")
                        is InternalServerErrorException -> Log.e(TAG, "checkAppState: 서버 내부 오류")
                        else -> catchError(e)
                    }
                }
        }
    }
}