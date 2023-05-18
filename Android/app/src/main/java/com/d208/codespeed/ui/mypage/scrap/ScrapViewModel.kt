package com.d208.codespeed.ui.mypage.scrap

import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.domain.usecase.question.GetScrapApi
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.question.BoardData
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ScrapViewModel @Inject constructor(
    private val getScrapApi: GetScrapApi,
    private val scrapRepository: ScrapPagingRepository
): BaseViewModel(), ScrapEventHandler {
    private val _scrapSideEffect = SingleLiveEvent<ScrapSideEffects>()
    val scrapSideEffect: LiveData<ScrapSideEffects> get() = _scrapSideEffect

    // 기술면접 예상질문 chip 상태 초기화
    fun getBoardData(): BoardData {
        return BoardData(
            mutableMapOf(
                "네트워크" to false,
                "운영체제" to false,
                "데이터베이스" to false,
                "자료구조" to false,
                "프로그래밍언어" to false,
                "디자인패턴" to false
            ),
            0
        )
    }

    fun getScrapContent(): LiveData<PagingData<ScrapContentUiModel>>{
        return scrapRepository
            .getScrapItemsByPaging(this, getScrapApi)
            .cachedIn(viewModelScope)
    }

    override fun listItemClickEvent(contentUiModel: ScrapContentUiModel) {
        _scrapSideEffect.postValue(
            ScrapSideEffects.ListItemClick(contentUiModel)
        )
    }
}