package com.d208.codespeed.ui.question.board

import androidx.lifecycle.LiveData
import androidx.paging.*
import javax.inject.Inject

class QuestionBoardPagingRepository @Inject constructor(
    //private val list: List<QuestionContentUiModel>
) {
    fun getQuestionItemsByPaging(
        list: List<QuestionContentUiModel>
    ): LiveData<PagingData<QuestionContentUiModel>> {
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = { QuestionBoardPagingSource(list) }
        ).liveData
    }
}