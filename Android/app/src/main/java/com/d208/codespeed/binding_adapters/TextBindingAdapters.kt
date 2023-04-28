package com.d208.codespeed.binding_adapters

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.graphics.Color
import android.util.Log
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import com.d208.codespeed.R
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.base.successOrNull
import com.d208.codespeed.ui.quiz.QuizResultUiModel
import com.d208.codespeed.ui.quiz.QuizUiModel
import com.d208.codespeed.util.TextUtills
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// 텍스트 관련 바인딩
private const val TAG = "TextBindingAdapters_코드스피드"

@SuppressLint("LongLogTag")
object TextBindingAdapters {
    @JvmStatic
    @BindingAdapter("app:quizList", "app:quizIndex")
    fun TextView.bindQuizText(quizList: UiState<List<QuizUiModel>>, quizIndex: Int) {
        text = when (quizList) {
            is UiState.Success -> quizList.data[quizIndex].question
            else -> resources.getString(R.string.content_quiz_loading)
        }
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
    fun TextView.bindQuizTimeText(time: Int) {
        text = time.toString()
        if (time <= 10) setTextColor(
            ColorStateList.valueOf(
                ContextCompat.getColor(
                    this.context,
                    R.color.sunset
                )
            )
        )
        else setTextColor(
            ColorStateList.valueOf(
                ContextCompat.getColor(
                    this.context,
                    R.color.black
                )
            )
        )
    }

    @SuppressLint("SetTextI18n")
    @JvmStatic
    @BindingAdapter("app:quizFinishText")
    fun TextView.bindQuizFinishText(data: UiState<QuizResultUiModel>) {
        val result = data.successOrNull()

        if (result != null) {
            if (this.id == R.id.tv_quiz_finish_answer_count) {
                text = TextUtills.setSpannableText(
                    "${result.correctCount}",
                    "${resources.getString(R.string.content_quiz_result_count_first)} ${result.correctCount}${
                        resources.getString(
                            R.string.content_quiz_result_count_second
                        )
                    }",
                    Color.parseColor("#50C878")
                )
            } else {
                CoroutineScope(Dispatchers.Main).launch {
                    for (i in 1..result.increaseScore){
                        text = TextUtills.setSpannableText(
                            "${i}점",
                            "${resources.getString(R.string.content_quiz_result_score_first)} ${i}점 ${
                                resources.getString(
                                    R.string.content_quiz_result_score_second
                                )
                            }",
                            Color.parseColor("#50C878")
                        )
                        delay(25)
                    }
                }
            }
        }
    }
}