package com.d208.codespeed.binding_adapters

import android.view.View
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import com.akexorcist.roundcornerprogressbar.RoundCornerProgressBar
import com.akexorcist.roundcornerprogressbar.TextRoundCornerProgressBar
import com.akexorcist.roundcornerprogressbar.common.BaseRoundCornerProgressBar
import com.d208.codespeed.R
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.quiz.QuizResultUiModel
import com.google.android.material.progressindicator.CircularProgressIndicator
import kotlinx.coroutines.*

object ProgressBindingAdapters {
    @JvmStatic
    @BindingAdapter("app:quizTimer")
    fun CircularProgressIndicator.bindQuizTimer(time: Int) {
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
                if(level == 5){ // 레벨 5가 되면 경험치 그래프 invisible
                    visibility = View.INVISIBLE
                }else{
                    setMax(result.data.expList[level-1])
                    visibility = View.VISIBLE
                    if (result.data.currentExp == 0) { // 0일 때는 애니메이션 false
                        setProgress(result.data.increaseScore)
                    }else{
                        setProgress(getProgress() + result.data.increaseScore)
                    }

                    setOnProgressChangedListener{view, progress, isPrimaryProgress, isSecondaryProgress ->
                        setProgressText("${progress.toInt()} / ${getMax().toInt()}")
                        if (progress == getMax()){
                            setProgress(0)
                            setProgressText("${progress.toInt()} / ${getMax().toInt()}")
                        }
                    }
                }
//                min = result.data.currentExp.toFloat() // 시작 경험치
//                progress = min + result.data.increaseScore.toFloat() // 경험치 증가량
//                max = result.data.expList[level - 1].toFloat() // 최대 경험치
//                progressFromPrevious = min != 0.0f
//                Log.d("코드스피드", "bindExpProgress: $min $progress $max $progressFromPrevious")
//                progressAnimate()
            }
            else -> {}
        }
    }
}