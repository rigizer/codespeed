package com.d208.codespeed.binding_adapters

import androidx.databinding.BindingAdapter
import androidx.recyclerview.widget.RecyclerView
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.base.successOrNull
import com.d208.codespeed.ui.home.HomeAdapter
import com.d208.codespeed.ui.home.HomeUiModel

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
}