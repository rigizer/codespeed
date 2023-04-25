package com.d208.codespeed.binding_adapters

import androidx.databinding.BindingAdapter
import androidx.recyclerview.widget.RecyclerView
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.base.successOrNull
import com.d208.codespeed.ui.home.HomeAdapter
import com.d208.codespeed.ui.home.HomeUiModel
import com.d208.codespeed.ui.question.answer.QuestionAnsAdapter
import com.d208.codespeed.ui.question.answer.QuestionAnsItem
import com.d208.codespeed.ui.question.board.QuestionBoardAdapter
import com.d208.codespeed.ui.question.board.QuestionItemContent

// 리사이클러뷰의 데이터 바인딩
object RecyclerViewBindingAdapters {
    @BindingAdapter("homes")
    @JvmStatic
    fun RecyclerView.bindDataList(data: UiState<List<HomeUiModel>>) {
        val bindAdapter = this.adapter
        if(bindAdapter is HomeAdapter){
            bindAdapter.submitList(data.successOrNull())
        }
    }

    @BindingAdapter("questionBoardList")
    @JvmStatic
    fun RecyclerView.bindQuestionBoardList(data: UiState<List<QuestionItemContent>>) {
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