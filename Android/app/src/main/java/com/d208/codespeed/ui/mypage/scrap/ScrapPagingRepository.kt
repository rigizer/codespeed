package com.d208.codespeed.ui.mypage.scrap

import androidx.lifecycle.LiveData
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.liveData
import com.d208.codespeed.domain.usecase.question.GetScrapApi
import javax.inject.Inject

class ScrapPagingRepository @Inject constructor() {
    fun getScrapItemsByPaging(
        viewModel: ScrapViewModel,
        getScrapApi: GetScrapApi
    ): LiveData<PagingData<ScrapContentUiModel>>{
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = {
                ScrapPagingSource(viewModel, getScrapApi)
            }
        ).liveData
    }
}