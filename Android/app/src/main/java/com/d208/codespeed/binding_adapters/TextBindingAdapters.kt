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
    @BindingAdapter("changeTextSettings")
    fun TextView.bindChangeTextSettings(result: Boolean){
        // 닉네임 중복 검사 결과에 따른 텍스트 색상 및 내용 변경
        when(result){
            true -> {
                // 사용 불가능한 닉네임
                setTextColor(
                    ContextCompat.getColor(
                        context,
                        R.color.sunset
                    )
                )
                text =context.resources.getString(
                    R.string.title_nickname_impossible
                )
            }
            false -> {
                // 사용 가능한 닉네임
                setTextColor(
                    ContextCompat.getColor(
                        context,
                        R.color.emerald_400
                    )
                )
                text = context.resources.getString(
                    R.string.title_nickname_possible
                )
            }
        }
    }
}