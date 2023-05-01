package com.d208.codespeed.binding_adapters

import android.graphics.Color
import android.util.Log
import android.view.View
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import com.d208.codespeed.R
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.base.successOrNull
import com.d208.codespeed.ui.home.HomeUserInfoUiModel
import com.d208.codespeed.util.TextUtills

// 텍스트 관련 바인딩
object TextBindingAdapters{
    @JvmStatic
    @BindingAdapter("app:homeUserInfo")
    fun TextView.bindHomeUserInfo(result:UiState<HomeUserInfoUiModel>){
        text = when(result){
            is UiState.Success ->
                TextUtills.setSpannableText(
                    result.data.nickname,
                    "${result.data.grade}  ${result.data.nickname}${resources.getString(R.string.content_sir)}",
                    Color.parseColor("#FFFFFF"))
            else -> {
                resources.getString(R.string.content_welcome_user_info)
            }
        }
    }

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