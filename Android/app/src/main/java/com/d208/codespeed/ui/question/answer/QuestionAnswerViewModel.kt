package com.d208.codespeed.ui.question.answer

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class QuestionAnswerViewModel: BaseViewModel(), QuestionAnswerEventHandler {
    private val _answerEventHandler = SingleLiveEvent<QuestionAnswerSideEffects>()
    val answerEventHandler: LiveData<QuestionAnswerSideEffects> get() = _answerEventHandler

    private val _answerList = MutableLiveData<UiState<MutableList<QuestionAnsItem>>>(UiState.Loading)
    val answerList:LiveData<UiState<MutableList<QuestionAnsItem>>> get() = _answerList

    fun getAnsItemList(){
        baseViewModelScope.launch {
            showLoading()
            _answerList.postValue(
                UiState.Success(
                    mutableListOf(
                        QuestionAnsItem(
                            null,
                            "승우",
                            true,
                            100,
                            "TCP는 연결형 서비스를 지원하는 전송계층 프로토콜이고, UDP는 비연결형 서비스를 지원하는 전송계층 프로토콜이다.\n" +
                                    "\n" +
                                    "TCP는 신뢰성 있는 데이터 전달 방식과 흐름제어 및 혼잡제어를 제공하여 신뢰성이 중요한 서비스에서, UDP는 속도가 빨라서 연속성이 중요한 서비스에 사용한다."
                        ),
                        QuestionAnsItem(
                            null,
                            "승우",
                            true,
                            100,
                            "TCP는 연결형 서비스를 지원하는 전송계층 프로토콜이고, UDP는 비연결형 서비스를 지원하는 전송계층 프로토콜이다.\n" +
                                    "\n" +
                                    "TCP는 신뢰성 있는 데이터 전달 방식과 흐름제어 및 혼잡제어를 제공하여 신뢰성이 중요한 서비스에서, UDP는 속도가 빨라서 연속성이 중요한 서비스에 사용한다."
                        ),
                        QuestionAnsItem(
                            null,
                            "승우",
                            true,
                            100,
                            "TCP는 연결형 서비스를 지원하는 전송계층 프로토콜이고, UDP는 비연결형 서비스를 지원하는 전송계층 프로토콜이다.\n" +
                                    "\n" +
                                    "TCP는 신뢰성 있는 데이터 전달 방식과 흐름제어 및 혼잡제어를 제공하여 신뢰성이 중요한 서비스에서, UDP는 속도가 빨라서 연속성이 중요한 서비스에 사용한다."
                        ),
                        QuestionAnsItem(
                            null,
                            "승우",
                            true,
                            100,
                            "TCP는 연결형 서비스를 지원하는 전송계층 프로토콜이고, UDP는 비연결형 서비스를 지원하는 전송계층 프로토콜이다.\n" +
                                    "\n" +
                                    "TCP는 신뢰성 있는 데이터 전달 방식과 흐름제어 및 혼잡제어를 제공하여 신뢰성이 중요한 서비스에서, UDP는 속도가 빨라서 연속성이 중요한 서비스에 사용한다."
                        ),
                        QuestionAnsItem(
                            null,
                            "승우",
                            true,
                            100,
                            "TCP는 연결형 서비스를 지원하는 전송계층 프로토콜이고, UDP는 비연결형 서비스를 지원하는 전송계층 프로토콜이다.\n" +
                                    "\n" +
                                    "TCP는 신뢰성 있는 데이터 전달 방식과 흐름제어 및 혼잡제어를 제공하여 신뢰성이 중요한 서비스에서, UDP는 속도가 빨라서 연속성이 중요한 서비스에 사용한다."
                        )
                    )
                )
            )
            dismissLoading()
        }
    }

    override fun writeAnsFabClickEvent() {
        _answerEventHandler.postValue(
            QuestionAnswerSideEffects.WriteAnsFabClick
        )
    }
}