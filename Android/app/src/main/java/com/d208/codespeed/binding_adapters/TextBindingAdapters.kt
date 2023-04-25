package com.d208.codespeed.binding_adapters

import android.view.View
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import com.d208.codespeed.R
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.base.successOrNull

// 텍스트 관련 바인딩
object TextBindingAdapters{
    @JvmStatic
    @BindingAdapter("UiStateIntByText")
    fun TextView.bindUiStateIntByText(uiState: UiState<Int>?){
        // UiState의 int를 text로 변환
        val result = uiState?.successOrNull()
        if (result != null){
            this.text = result.toString()
        }
    }
}