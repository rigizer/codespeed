package com.d208.codespeed.binding_adapters

import android.annotation.SuppressLint
import android.util.Log
import android.view.View
import androidx.databinding.BindingAdapter
import androidx.recyclerview.widget.RecyclerView
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.base.successOrNull
import com.d208.codespeed.ui.home.BestQuestionUiModel
import com.d208.codespeed.ui.home.HomeAdapter
import com.d208.codespeed.ui.question.answer.QuestionAnsAdapter
import com.d208.codespeed.ui.question.answer.QuestionAnsItem
import com.d208.codespeed.ui.question.board.ContentUiModel
import com.d208.codespeed.ui.question.board.QuestionBoardAdapter
import com.d208.codespeed.ui.question.board.QuestionBoardUiModel
import com.d208.codespeed.ui.question.board.QuestionItemContent
import com.facebook.shimmer.ShimmerFrameLayout

// 리사이클러뷰의 데이터 바인딩
private const val TAG = "RecyclerViewBindingAdapters_코드스피드"

object RecyclerViewBindingAdapters {
    @SuppressLint("LongLogTag")
    @BindingAdapter("homes")
    @JvmStatic
    fun RecyclerView.bindDataList(data: UiState<List<BestQuestionUiModel>>) {
        val bindAdapter = this.adapter
        if (bindAdapter is HomeAdapter) {
            bindAdapter.submitList(data.successOrNull())
        }
    }

    @BindingAdapter("shimmer")
    @JvmStatic
    fun ShimmerFrameLayout.bindData(data: UiState<List<*>>) {
        when (data) {
            is UiState.Success -> {
                this.stopShimmer()
                this.visibility = View.INVISIBLE
            }
            else -> {
                this.startShimmer()
                this.visibility = View.VISIBLE
            }
        }
    }

    @BindingAdapter("questionBoardList")
    @JvmStatic
    fun RecyclerView.bindQuestionBoardList(data: UiState<List<ContentUiModel>>) {
        val bindAdapter = this.adapter
        if(bindAdapter is QuestionBoardAdapter){
            bindAdapter.submitList(data.successOrNull())
        }
    }

    @BindingAdapter("questionAnsList")
    @JvmStatic
    fun RecyclerView.bindQuestionAnsList(data: UiState<List<QuestionAnsItem>>) {
        val bindAdapter = this.adapter
        if(bindAdapter is QuestionAnsAdapter){
            bindAdapter.submitList(data.successOrNull())
        }
    }
}