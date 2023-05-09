package com.d208.codespeed.binding_adapters

import android.view.View
import androidx.databinding.BindingAdapter
import com.d208.codespeed.ui.base.CustomInterviewResult
import com.d208.codespeed.ui.interview.InterviewResultUiModel

object CustomViewAdapters {
    @JvmStatic
    @BindingAdapter("app:answerResult", "app:isUpdate")
    fun CustomInterviewResult.bindAnswerResult(result: InterviewResultUiModel, isUpdate: Boolean) {
        visibility = if (isUpdate) {
            setAttrs(result.answer)
            View.VISIBLE
        } else View.INVISIBLE
    }
}