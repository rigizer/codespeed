package com.d208.codespeed.ui.question.answer

import androidx.paging.PagingSource
import androidx.paging.PagingState

class QuestionAnsPagingSource(
    private val list: List<AnswerContentUiModel>
): PagingSource<Int, AnswerContentUiModel>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, AnswerContentUiModel> {
        val page = params.key?: 0

        return LoadResult.Page(
            data = list,
            prevKey = if (page == 0) null else page-1,
            nextKey = if (list.count() == 20) page+1 else null
        )
    }

    override fun getRefreshKey(state: PagingState<Int, AnswerContentUiModel>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }
}