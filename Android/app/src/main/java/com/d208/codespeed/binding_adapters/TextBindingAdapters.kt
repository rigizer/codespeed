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