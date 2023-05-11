package com.d208.codespeed.ui.mypage.itvhistory

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.data.remote.InternalServerErrorException
import com.d208.codespeed.data.remote.ServerNotFoundException
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.onSuccess
import com.d208.codespeed.domain.usecase.interview.GetInterviewHistoryUseCase
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "ItvHistoryVM_코스"
@HiltViewModel
class InterviewHistoryViewModel @Inject constructor(
    private val getInterviewHistoryUseCase: GetInterviewHistoryUseCase
): BaseViewModel(), InterviewHistoryEventHandler {
    private val _interviewHistoryModels = MutableLiveData<UiState<List<InterviewHistoryModel>>>(UiState.Loading)
    val interviewHistoryModels: LiveData<UiState<List<InterviewHistoryModel>>>
    get() = _interviewHistoryModels

    fun getInterviewHistory(page: Int, rowPerPage: Int) {
        baseViewModelScope.launch {
            _interviewHistoryModels.postValue(UiState.Loading)
            showLoading()

            getInterviewHistoryUseCase(page, rowPerPage)
                .onSuccess {
                    _interviewHistoryModels.postValue(UiState.Success(it.map { res -> res.toUIModel() }))
                    dismissLoading()
                }
                .onError { e ->
                    dismissLoading()
                    when (e) {
                        is ServerNotFoundException -> Log.e(TAG, "checkAppState: 서버 찾지 못함")
                        is InternalServerErrorException -> Log.e(TAG, "checkAppState: 서버 내부 오류")
                        else -> catchError(e)
                    }
                }
        }
    }

    private val _interviewHistorySideEffects = SingleLiveEvent<InterviewHistorySideEffects>()
    val interviewHistorySideEffects: LiveData<InterviewHistorySideEffects> get() = _interviewHistorySideEffects

    override fun navigateInterviewHistoryAnswerFragment(interviewResultModel: InterviewResultModel) {
        _interviewHistorySideEffects.postValue(InterviewHistorySideEffects.NavigateInterviewHistoryAnswerFragment(interviewResultModel))
    }
}