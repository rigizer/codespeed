package com.d208.codespeed.ui.question.answer

import androidx.lifecycle.LiveData
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.liveData
import com.d208.codespeed.domain.usecase.question.GetAnswerListApi
import javax.inject.Inject

class QuestionAnsPagingRepository @Inject constructor() {
    fun getAnsItemsByPaging(
        viewModel: QuestionAnswerViewModel,
        getAnswerListApi: GetAnswerListApi,
        questionId: Int
    ): LiveData<PagingData<AnswerContentUiModel>> {
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = {
                QuestionAnsPagingSource(viewModel, getAnswerListApi, questionId)
            }
        ).liveData
    }
}