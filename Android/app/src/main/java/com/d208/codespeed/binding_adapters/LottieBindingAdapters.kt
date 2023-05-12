package com.d208.codespeed.binding_adapters

import android.view.View
import androidx.databinding.BindingAdapter
import com.airbnb.lottie.LottieAnimationView
import com.d208.codespeed.ui.base.UiState

object LottieBindingAdapters {
    @JvmStatic
    @BindingAdapter("app:showLevelUp")
    fun LottieAnimationView.bindShowLevelUp(isLevelUp: UiState<Boolean>){
        when(isLevelUp){
            is UiState.Success -> {
                if (isLevelUp.data){
                    visibility = View.VISIBLE
                    playAnimation()
                }else{
                    visibility = View.INVISIBLE
                    cancelAnimation()
                }
            }
            else -> {visibility = View.INVISIBLE}
        }
    }
}