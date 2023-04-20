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
    fun TextView.bindChangeTextSettings(state: UiState<Int>){
        // 닉네임 중복 검사 결과에 따른 텍스트 색상 및 내용 변경
        when(state.successOrNull()){
            0 -> {
                // 확인 버튼 누르기 전
                this.visibility = View.INVISIBLE
            }
            1 -> {
                // 사용 불가능한 닉네임
                this.visibility = View.VISIBLE

                this.setTextColor(
                    ContextCompat.getColor(
                        context,
                        R.color.sunset
                    )
                )
                this.text = resources.getString(
                    R.string.title_nickname_impossible
                )
            }
            2 -> {
                // 사용 가능한 닉네임
                this.visibility = View.VISIBLE

                this.setTextColor(
                    ContextCompat.getColor(
                        context,
                        R.color.emerald_400
                    )
                )
                this.text = resources.getString(
                    R.string.title_nickname_possible
                )
            }
        }
    }

}