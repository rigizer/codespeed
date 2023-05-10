package com.d208.codespeed.binding_adapters

import android.annotation.SuppressLint
import android.util.Log
import android.view.View
import androidx.databinding.BindingAdapter
import androidx.recyclerview.widget.LinearSmoothScroller
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.SmoothScroller
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.base.successOrNull
import com.d208.codespeed.ui.home.BestQuestionUiModel
import com.d208.codespeed.ui.home.HomeAdapter
import com.d208.codespeed.ui.question.answer.AnswerContentUiModel
import com.d208.codespeed.ui.question.answer.QuestionAnsAdapter
import com.d208.codespeed.ui.question.board.QuestionBoardAdapter
import com.d208.codespeed.ui.question.board.QuestionContentUiModel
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
    fun RecyclerView.bindQuestionBoardList(data: UiState<List<QuestionContentUiModel>>) {
        val bindAdapter = this.adapter
        if(bindAdapter is QuestionBoardAdapter){
            bindAdapter.submitList(data.successOrNull())
        }

        val smoothScroller: SmoothScroller by lazy { object :
            LinearSmoothScroller(context){
                override fun getVerticalSnapPreference() = SNAP_TO_START
            }
        }
        smoothScroller.targetPosition = 0
        layoutManager?.startSmoothScroll(smoothScroller)
    }

    @BindingAdapter("questionAnsList")
    @JvmStatic
    fun RecyclerView.bindQuestionAnsList(data: UiState<List<AnswerContentUiModel>>) {
        val bindAdapter = this.adapter
        if(bindAdapter is QuestionAnsAdapter){
            bindAdapter.submitList(data.successOrNull())
        }
    }
}