package com.d208.codespeed.binding_adapters

import androidx.databinding.BindingAdapter
import com.d208.codespeed.ui.base.CustomInterviewResult
import com.d208.codespeed.ui.interview.InterviewResultUiModel

object CustomViewAdapters {
    @JvmStatic
    @BindingAdapter("app:answerResult")
    fun CustomInterviewResult.bindAnswerResult(result: InterviewResultUiModel) {
        setAttrs(result.answer)
    }
}