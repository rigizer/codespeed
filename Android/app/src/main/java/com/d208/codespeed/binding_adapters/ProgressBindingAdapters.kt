package com.d208.codespeed.binding_adapters

import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import com.d208.codespeed.R
import com.google.android.material.progressindicator.CircularProgressIndicator

object ProgressBindingAdapters {
    @JvmStatic
    @BindingAdapter("app:quizTimer")
    fun CircularProgressIndicator.bindQuizTimer(time: Int) {
        if (time <= 10) {
            setIndicatorColor(ContextCompat.getColor(this.context, R.color.sunset))
        }else setIndicatorColor(ContextCompat.getColor(this.context, R.color.emerald_400))
    }
}