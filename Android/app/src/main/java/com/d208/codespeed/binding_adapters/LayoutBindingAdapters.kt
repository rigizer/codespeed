package com.d208.codespeed.binding_adapters

import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.databinding.BindingAdapter

object LayoutBindingAdapters {
    @JvmStatic
    @BindingAdapter("answerVisibility")
    fun ConstraintLayout.bindAnswerVisibility(bestAnswer: Boolean){
        // 질문상세의 베스트 답변이 있을경우 보여주기
        visibility = if (bestAnswer){
            View.VISIBLE
        } else{
            View.GONE
        }
    }

    @JvmStatic
    @BindingAdapter("noAnswerVisibility")
    fun ConstraintLayout.bindNoAnswerVisibility(bestAnswer: Boolean){
        // 질문상세의 베스트 답변이 없을경우 보여주기
        visibility = if (bestAnswer){
            View.GONE
        } else{
            View.VISIBLE
        }
    }
}