package com.d208.codespeed.binding_adapters

import android.text.InputFilter
import android.view.View
import androidx.databinding.BindingAdapter
import com.google.android.material.textfield.TextInputEditText
import java.util.regex.Pattern

object EditTextBindingAdapters {
    @JvmStatic
    @BindingAdapter("limitNickname")
    fun TextInputEditText.bindLimitNickname(te: TextInputEditText){
        // 닉네임 유효성검사, 최대 글자 수 제한
        te.filters = arrayOf( InputFilter { source, _, _, _, _, _ ->
            val pattern = Pattern.compile("^[ㄱ-ㅣ가-힣a-zA-Z0-9]*$")
            val matcher = pattern.matcher(source)


            if (!matcher.matches()){
                return@InputFilter ""
            }
            return@InputFilter source
        }, InputFilter.LengthFilter(8))
    }
}