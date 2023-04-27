package com.d208.codespeed.binding_adapters

import android.content.res.ColorStateList
import android.graphics.Color
import android.util.Log
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import com.d208.codespeed.R
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.quiz.QuizUiModel
import com.d208.codespeed.util.TextUtills

// 텍스트 관련 바인딩
private const val TAG = "TextBindingAdapters_코드스피드"
object TextBindingAdapters {
    @JvmStatic
    @BindingAdapter("app:quizList", "app:quizIndex")
    fun TextView.bindQuizText(quizList: UiState<List<QuizUiModel>>, quizIndex: Int) {
        if (quizList is UiState.Success) text = quizList.data[quizIndex].question
    }

    @JvmStatic
    @BindingAdapter("app:quizResultText")
    fun TextView.bindQuizResultText(answer: Int) {
        text = if (answer == 1) TextUtills.setSpannableText(
            resources.getString(R.string.title_yes),
            resources.getString(R.string.content_result_yes),
            Color.parseColor("#50C878")
        )
        else TextUtills.setSpannableText(
            resources.getString(R.string.title_no),
            resources.getString(R.string.content_result_no),
            Color.parseColor("#FF4E4E")
        )
    }

    @JvmStatic
    @BindingAdapter("app:quizTimeText")
    fun TextView.bindQuizTimeText(time:Int){
        text = time.toString()
        if (time <= 10) setTextColor(ColorStateList.valueOf(ContextCompat.getColor(this.context,R.color.sunset)))
        else setTextColor(ColorStateList.valueOf(ContextCompat.getColor(this.context,R.color.black)))
    }
}