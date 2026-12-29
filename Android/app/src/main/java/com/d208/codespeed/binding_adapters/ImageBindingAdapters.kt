package com.d208.codespeed.binding_adapters

import android.view.View
import android.widget.ImageView
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.d208.codespeed.R
import com.d208.codespeed.ui.base.UiState
import java.io.File
import com.d208.codespeed.ui.home.HomeUserInfoUiModel
import com.d208.codespeed.ui.interview.InterviewDetailUiModel
import com.d208.codespeed.ui.mypage.MyPageUiModel
import com.d208.codespeed.ui.quiz.QuizResultUiModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


// 카카오 프로필처럼 http로 내려오는 이미지 주소를 https로 변경 (평문 HTTP 차단 대응)
private fun String?.toHttpsUrl(): String? =
    if (this != null && startsWith("http://")) "https://" + removePrefix("http://") else this

// 이미지 관련 데이터 바인딩
object ImageBindingAdapters {
    @JvmStatic
    @BindingAdapter("imgByUrl")
    fun ImageView.bindImageViewByUrl(url: String?) {
        // Glide를 통한 이미지 적용
        Glide.with(this.context)
            .load(url.toHttpsUrl())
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
                .load(url.toHttpsUrl())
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
            is UiState.Success -> Glide.with(this.context).load(result.data.profileImage.toHttpsUrl()).placeholder(R.drawable.ic_profile_default).circleCrop().into(this)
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
    fun ImageView.bindMyPageProfileImage(result: UiState<MyPageUiModel>?){
        when(result){
            is UiState.Success -> Glide.with(this.context).load(result.data.profileImage.toHttpsUrl()).placeholder(R.drawable.ic_profile_default).circleCrop().into(this)
            is UiState.Error -> Glide.with(this.context).load(R.drawable.ic_profile_default).into(this)
            else -> {}
        }
    }

    @JvmStatic
    @BindingAdapter("profileImgOnlyUrl")
    fun ImageView.bindProfileImgOnlyUrl(url: String?) {
        // Glide를 통한 질문게시판 프로필 이미지 적용
        Glide.with(this.context)
            .load(url.toHttpsUrl())
            .placeholder(R.drawable.ic_profile_default)
            .circleCrop()
            .into(this)
    }

    @JvmStatic
    @BindingAdapter("bookmarkImage")
    fun ImageView.bindBookmarkImage(isClicked: Boolean){
        // 질문 상세 북마크
        if (!isClicked){
            setImageResource(R.drawable.ic_bookmark_no_click)
        } else{
            setImageResource(R.drawable.ic_bookmark_click)
        }
    }

    @JvmStatic
    @BindingAdapter("recommendImage")
    fun ImageView.bindRecommendImage(isClicked: Boolean){
        // 질문 상세 추천해요
        if (!isClicked){
            setImageResource(R.drawable.ic_recommend_no_click)
        } else{
            setImageResource(R.drawable.ic_recommend_click)
        }
    }

    @JvmStatic
    @BindingAdapter("app:interviewDetailImage")
    fun ImageView.bindInterviewDetailImage(result: InterviewDetailUiModel){
        if(result.answer) Glide.with(this.context).load(R.drawable.ic_bbiyak_smile).into(this)
        else Glide.with(this.context).load(R.drawable.ic_bbiyak_cry).into(this)
    }

    @JvmStatic
    @BindingAdapter("app:quizLevelImage","app:levelUp")
    fun ImageView.bindQuizLevelImage(result: UiState<QuizResultUiModel>,isLevelUp: UiState<Boolean>) {
        when (result) {
            is UiState.Success -> {
                if (isLevelUp is UiState.Success && isLevelUp.data) {
                    CoroutineScope(Dispatchers.Main).launch {
                        visibility = View.INVISIBLE
                        when(result.data.level){
                            1 ->  Glide.with(this@bindQuizLevelImage.context).load(R.drawable.ic_bbiyak_level_1).into(this@bindQuizLevelImage)
                            2 ->  Glide.with(this@bindQuizLevelImage.context).load(R.drawable.ic_bbiyak_level_2).into(this@bindQuizLevelImage)
                            3 ->  Glide.with(this@bindQuizLevelImage.context).load(R.drawable.ic_bbiyak_level_3).into(this@bindQuizLevelImage)
                            4 ->  Glide.with(this@bindQuizLevelImage.context).load(R.drawable.ic_bbiyak_level_4).into(this@bindQuizLevelImage)
                            5 ->  Glide.with(this@bindQuizLevelImage.context).load(R.drawable.ic_bbiyak_level_5).into(this@bindQuizLevelImage)
                        }
                        delay(2500)
                        visibility = View.VISIBLE
                    }
                }else{
                    when(result.data.level){
                        1 ->  Glide.with(this.context).load(R.drawable.ic_bbiyak_level_1).into(this)
                        2 ->  Glide.with(this.context).load(R.drawable.ic_bbiyak_level_2).into(this)
                        3 ->  Glide.with(this.context).load(R.drawable.ic_bbiyak_level_3).into(this)
                        4 ->  Glide.with(this.context).load(R.drawable.ic_bbiyak_level_4).into(this)
                        5 ->  Glide.with(this.context).load(R.drawable.ic_bbiyak_level_5).into(this)
                    }
                }
            }
            is UiState.Loading -> {}
            else -> Glide.with(this.context).load(R.drawable.ic_bbiyak_level_1).into(this)
        }
    }

    @JvmStatic
    @BindingAdapter("app:interviewHistoryAnswerImage")
    fun ImageView.bindInterviewHistoryAnswerImage(result: Boolean){
        if (result) {
            setImageResource(R.drawable.ic_bbiyak_smile)
        } else {
            setImageResource(R.drawable.ic_bbiyak_cry)
        }
    }
}
