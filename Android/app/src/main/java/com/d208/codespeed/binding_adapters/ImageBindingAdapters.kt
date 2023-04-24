package com.d208.codespeed.binding_adapters

import android.widget.ImageView
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.d208.codespeed.R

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
    @BindingAdapter("profileImgByUrl")
    fun ImageView.bindProfileImgByUrl(url: String?) {
        // Glide를 통한 질문게시판 프로필 이미지 적용
        Glide.with(this.context)
            .load(url)
            .placeholder(R.drawable.ic_profile_default)
            .circleCrop()
            .into(this)
    }
}
