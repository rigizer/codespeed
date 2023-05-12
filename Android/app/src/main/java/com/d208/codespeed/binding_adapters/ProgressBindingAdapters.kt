package com.d208.codespeed.binding_adapters

import android.content.res.ColorStateList
import android.graphics.Color
import android.util.Log
import android.view.View
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import com.akexorcist.roundcornerprogressbar.TextRoundCornerProgressBar
import com.d208.codespeed.R
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.quiz.QuizResultUiModel
import com.google.android.material.progressindicator.CircularProgressIndicator
import kotlinx.coroutines.*
import kotlin.math.max

object ProgressBindingAdapters {
    @JvmStatic
    @BindingAdapter("app:quizTimer")
    fun CircularProgressIndicator.bindQuizTimer(time: Long) {
        if (time <= 10) {
            setIndicatorColor(ContextCompat.getColor(this.context, R.color.sunset))
        } else setIndicatorColor(ContextCompat.getColor(this.context, R.color.emerald_400))
    }

    @JvmStatic
    @BindingAdapter("app:expProgress")
    fun TextRoundCornerProgressBar.bindExpProgress(result: UiState<QuizResultUiModel>) {
        when (result) {
            is UiState.Success -> {
                var level = result.data.level // 현재 레벨
                if (level == 5) { // 레벨 5가 되면 경험치 그래프 invisible
                    visibility = View.INVISIBLE
                } else {

                    setMax(result.data.expList[level - 1])

                    if (!result.data.isInitExp) {
                        disableAnimation()
                        setProgressText("${result.data.increaseScore} / ${getMax().toInt()}")
                    }
                    else enableAnimation()

                    visibility = View.VISIBLE

                    if (result.data.increaseScore < result.data.expList[level-1] / 3) setTextProgressColor(ContextCompat.getColor(this.context,R.color.black))
                    else setTextProgressColor(ContextCompat.getColor(this.context,R.color.white))
                    setProgress(result.data.increaseScore)

                    setOnProgressChangedListener { view, progress, isPrimaryProgress, isSecondaryProgress ->
                        setProgressText("${progress.toInt()} / ${getMax().toInt()}")
                    }
                }
            }
            else -> {}
        }
    }
}