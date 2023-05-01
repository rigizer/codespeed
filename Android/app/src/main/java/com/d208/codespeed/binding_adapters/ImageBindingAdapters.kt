package com.d208.codespeed.binding_adapters

import android.widget.ImageView
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.d208.codespeed.R
import com.d208.codespeed.binding_adapters.ImageBindingAdapters.bindHomeLevelImage
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.base.successOrNull
import java.io.File
import com.d208.codespeed.ui.home.HomeUserInfoUiModel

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
    @BindingAdapter("profileImgByFile")
    fun ImageView.bindProfileImageViewByFile(state: UiState<File?>) {
        // Glide를 통한 이미지 적용
        when(state){
            is UiState.Success -> {
                val file = state.successOrNull()
                Glide.with(context)
                    .load(file)
                    .placeholder(R.drawable.ic_profile_default)
                    .circleCrop()
                    .into(this)
            }
            else -> {
                Glide.with(context)
                    .load(R.drawable.ic_profile_default)
                    .circleCrop()
                    .into(this)
            }
        }

    }

    @JvmStatic
    @BindingAdapter("app:homeLevelImage")
    fun ImageView.bindHomeLevelImage(result: UiState<HomeUserInfoUiModel>) {
        when (result) {
            is UiState.Success ->
                when(result.data.level){
                    1 ->  Glide.with(this.context).load(R.drawable.ic_bbiyak_level_1).into(this)
                    2 ->  Glide.with(this.context).load(R.drawable.ic_bbiyak_level_2).into(this)
                    3 ->  Glide.with(this.context).load(R.drawable.ic_bbiyak_level_3).into(this)
                    4 ->  Glide.with(this.context).load(R.drawable.ic_bbiyak_level_4).into(this)
                }
            else -> Glide.with(this.context).load(R.drawable.ic_bbiyak_level_1).into(this)
        }
    }

    @JvmStatic
    @BindingAdapter("app:profileImage")
    fun ImageView.bindProfileImage(result: UiState<HomeUserInfoUiModel>){
        when(result){
            is UiState.Success -> Glide.with(this.context).load(result.data.profileImage).circleCrop().into(this)
            else -> Glide.with(this.context).load(R.drawable.ic_profile_default).into(this)
        }
    }
}
