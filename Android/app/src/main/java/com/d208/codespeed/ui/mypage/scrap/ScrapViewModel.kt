package com.d208.codespeed.ui.mypage.scrap

import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.domain.usecase.question.GetScrapApi
import com.d208.codespeed.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ScrapViewModel @Inject constructor(
    private val getScrapApi: GetScrapApi,
    private val scrapRepository: ScrapPagingRepository
): BaseViewModel(), ScrapEventHandler {
    private val _scrapSideEffect = SingleLiveEvent<ScrapSideEffects>()
    val scrapSideEffect: LiveData<ScrapSideEffects> get() = _scrapSideEffect

    fun getScrapContent(): LiveData<PagingData<ScrapContentUiModel>>{
        return scrapRepository
            .getScrapItemsByPaging(getScrapApi)
            .cachedIn(viewModelScope)
    }

    override fun listItemClickEvent(contentUiModel: ScrapContentUiModel) {
        _scrapSideEffect.postValue(
            ScrapSideEffects.ListItemClick(contentUiModel)
        )
    }
}