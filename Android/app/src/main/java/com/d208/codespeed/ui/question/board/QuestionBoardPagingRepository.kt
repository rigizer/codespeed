package com.d208.codespeed.ui.question.board

import androidx.lifecycle.LiveData
import androidx.paging.*
import com.d208.codespeed.domain.usecase.question.GetQuestionListApi
import javax.inject.Inject

class QuestionBoardPagingRepository @Inject constructor() {
    fun getQuestionItemsByPaging(
        viewModel: QuestionBoardViewModel,
        getQuestionListApi: GetQuestionListApi,
        order:Int,
        categoryId: String
    ): LiveData<PagingData<QuestionContentUiModel>> {
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = {
                QuestionBoardPagingSource(viewModel, getQuestionListApi, order, categoryId)
            }
        ).liveData
    }
}