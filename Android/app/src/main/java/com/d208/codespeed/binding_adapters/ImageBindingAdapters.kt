package com.d208.codespeed.binding_adapters

import android.net.Uri
import android.widget.ImageView
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.d208.codespeed.R
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.base.successOrNull
import java.io.File

// 이미지 관련 데이터 바인딩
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
    @BindingAdapter("profileImgByUri")
    fun ImageView.bindProfileImageViewByUri(state: UiState<File?>) {
        // Glide를 통한 이미지 적용
        val file = state.successOrNull()
        Glide.with(this.context)
            .load(file)
            .placeholder(R.drawable.ic_profile_default)
            .circleCrop()
            .into(this)
    }
}
