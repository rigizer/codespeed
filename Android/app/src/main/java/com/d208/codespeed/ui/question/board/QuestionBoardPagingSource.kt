package com.d208.codespeed.ui.question.board

import android.annotation.SuppressLint
import android.util.Log
import androidx.paging.*
import com.d208.codespeed.data.remote.InternalServerErrorException
import com.d208.codespeed.data.remote.ServerNotFoundException
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.onSuccess
import com.d208.codespeed.domain.usecase.question.GetQuestionListApi

private const val TAG = "코스_QuestionBoardPagingSour"

@SuppressLint("LongLogTag")
class QuestionBoardPagingSource(
    private val getQuestionListApi: GetQuestionListApi,
    private val order:Int,
    private val categoryId: String
): PagingSource<Int, QuestionContentUiModel>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, QuestionContentUiModel> {
        val page = params.key ?: 0
        return try {
            var list = mutableListOf<QuestionContentUiModel>()

            getQuestionListApi(page, 20, order, categoryId)
                .onSuccess {
                    list = it.toUi().content!!.toMutableList()
                }.onError { e ->
                    when (e) {
                        is ServerNotFoundException -> Log.e(TAG, "checkAppState: 서버 찾지 못함")
                        is InternalServerErrorException -> Log.e(TAG, "checkAppState: 서버 내부 오류")
                        else -> Log.e(TAG, "checkAppState: 알 수 없는 오류")
                    }
                }

            LoadResult.Page(
                data = list,
                prevKey = if (page == 0) null else page-1,
                nextKey = if (list.count() == 20) page+1 else null
            )
        } catch (e: java.lang.Exception){
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, QuestionContentUiModel>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }
}