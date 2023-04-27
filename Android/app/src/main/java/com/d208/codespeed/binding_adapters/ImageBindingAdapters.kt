package com.d208.codespeed.binding_adapters

import android.view.View
import android.widget.ImageView
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.d208.codespeed.R

// 이미지 관련 데이터 바인딩
private const val TAG = "ImageBindingAdapters_코드스피드"

object ImageBindingAdapters {
    @JvmStatic
    @BindingAdapter("imgByUrl")
    fun ImageView.bindImageViewByUrl(url: String?) {
        // Glide를 통한 이미지 적용
        Glide.with(this.context)
            .load(url)
            .into(this)
    }

    @JvmStatic
    @BindingAdapter("app:quizQuestionVisible")
    fun View.bindQuizQuestionImageVisible(status: String) {
        visibility = if (status == "question") View.VISIBLE else View.INVISIBLE
    }

    @JvmStatic
    @BindingAdapter("app:quizAnswerVisible")
    fun View.bindQuizAnswerImageVisible(status: String) {
        visibility = if (status == "answer") View.VISIBLE else View.INVISIBLE
    }

    @JvmStatic
    @BindingAdapter("app:answerImage")
    fun ImageView.bindAnswerImage(answer: Boolean) {
        if(answer) Glide.with(context).load(R.drawable.ic_bbiyak_smile).into(this)
        else Glide.with(context).load(R.drawable.ic_bbiyak_cry).into(this)
    }
}
