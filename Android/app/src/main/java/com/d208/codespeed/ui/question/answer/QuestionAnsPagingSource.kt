package com.d208.codespeed.ui.question.answer

import android.annotation.SuppressLint
import android.util.Log
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.d208.codespeed.data.remote.InternalServerErrorException
import com.d208.codespeed.data.remote.ServerNotFoundException
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.onSuccess
import com.d208.codespeed.domain.usecase.question.GetAnswerListApi
import com.d208.codespeed.ui.question.board.toUi

private const val TAG = "코스_QuestionAnsPagingSource"

@SuppressLint("LongLogTag")
class QuestionAnsPagingSource(
    private val getAnswerListApi: GetAnswerListApi,
    private val questionId: Int
): PagingSource<Int, AnswerContentUiModel>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, AnswerContentUiModel> {
        val page = params.key?: 0
        return try {
            var list = mutableListOf<AnswerContentUiModel>()

            getAnswerListApi(questionId, page, 20)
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
        }catch (e: java.lang.Exception){
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, AnswerContentUiModel>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }
}