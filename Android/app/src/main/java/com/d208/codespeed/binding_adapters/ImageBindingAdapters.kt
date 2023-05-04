package com.d208.codespeed.binding_adapters

import android.net.Uri
import android.view.View
import android.widget.ImageView
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.d208.codespeed.R
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.base.successOrNull
import java.io.File
import com.d208.codespeed.ui.home.HomeUserInfoUiModel
import com.d208.codespeed.ui.mypage.MyPageUiModel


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
    @BindingAdapter("profileImgByUrl", "profileImgByFile")
    fun ImageView.bindProfileImageViewByUrlOrFile(
        url: String?,
        file: File?
    ) {
        // 회원 정보 수정의 프로필 이미지 변경
        if (url != null){
            Glide.with(context)
                .load(url)
                .placeholder(R.drawable.ic_profile_default)
                .circleCrop()
                .into(this)
        } else{
            Glide.with(context)
                .load(file)
                .placeholder(R.drawable.ic_profile_default)
                .circleCrop()
                .into(this)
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
                    5 ->  Glide.with(this.context).load(R.drawable.ic_bbiyak_level_5).into(this)
                }
            is UiState.Loading -> {}
            else -> Glide.with(this.context).load(R.drawable.ic_bbiyak_level_1).into(this)
        }
    }

    @JvmStatic
    @BindingAdapter("app:profileImage")
    fun ImageView.bindProfileImage(result: UiState<HomeUserInfoUiModel>){
        when(result){
            is UiState.Success -> Glide.with(this.context).load(result.data.profileImage).circleCrop().into(this)
            is UiState.Error -> Glide.with(this.context).load(R.drawable.ic_profile_default).into(this)
            else -> {}
        }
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

    @JvmStatic
    @BindingAdapter("app:myPageProfileImage")
    fun ImageView.bindMyPageProfileImage(result: UiState<MyPageUiModel>){
        when(result){
            is UiState.Success -> Glide.with(this.context).load(result.data.profileImage).circleCrop().into(this)
            is UiState.Error -> Glide.with(this.context).load(R.drawable.ic_profile_default).into(this)
            else -> {}
        }
    }
}
