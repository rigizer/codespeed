package com.d208.codespeed.ui.question.answer

import androidx.lifecycle.LiveData
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.liveData
import javax.inject.Inject

class QuestionAnsPagingRepository @Inject constructor(

) {
    fun getAnsItemsByPaging(
        list: List<AnswerContentUiModel>
    ): LiveData<PagingData<AnswerContentUiModel>> {
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = { QuestionAnsPagingSource(list) }
        ).liveData
    }
}