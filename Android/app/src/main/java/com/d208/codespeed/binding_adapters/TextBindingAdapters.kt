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
import com.d208.codespeed.ui.home.HomeUserInfoUiModel
import com.d208.codespeed.ui.mypage.MyPageUiModel
import com.d208.codespeed.ui.quiz.QuizResultUiModel
import com.d208.codespeed.ui.quiz.QuizUiModel
import com.d208.codespeed.ui.quiz.ScoreUiModel
import com.d208.codespeed.util.TextUtills
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// 텍스트 관련 바인딩
object TextBindingAdapters{
    @JvmStatic
    @BindingAdapter("UiStateIntByText")
    fun TextView.bindUiStateIntByText(uiState: UiState<Int>?) {
        // UiState의 int를 text로 변환
        val result = uiState?.successOrNull()
        if (result != null) {
            this.text = result.toString()
        }
    }

    @JvmStatic
    @BindingAdapter("app:homeUserInfo")
    fun TextView.bindHomeUserInfo(result: UiState<HomeUserInfoUiModel>) {
        text = when (result) {
            is UiState.Success ->
                TextUtills.setSpannableText(
                    result.data.nickname,
                    "${result.data.grade}  ${result.data.nickname}${resources.getString(R.string.content_sir)}",
                    Color.parseColor("#FFFFFF")
                )
            is UiState.Error -> {
                resources.getString(R.string.content_welcome_user_info)
            }
            is UiState.Loading -> {
                ""
            }
        }
    }

    @JvmStatic
    @BindingAdapter("changeTextSettings")
    fun TextView.bindChangeTextSettings(result: Boolean) {
        // 닉네임 중복 검사 결과에 따른 텍스트 색상 및 내용 변경
        when (result) {
            true -> {
                // 사용 불가능한 닉네임
                setTextColor(
                    ContextCompat.getColor(
                        context,
                        R.color.sunset
                    )
                )
                text = context.resources.getString(
                    R.string.title_nickname_impossible
                )
            }
            false -> {
                // 사용 가능한 닉네임
                setTextColor(
                    ContextCompat.getColor(
                        context,
                        R.color.emerald_400
                    )
                )
                text = context.resources.getString(
                    R.string.title_nickname_possible
                )
            }
        }
    }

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
    fun TextView.bindQuizFinishText(data: UiState<ScoreUiModel>) {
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
                    for (i in 1..result.increaseExp) {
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

    @JvmStatic
    @BindingAdapter("app:myPageNickname")
    fun TextView.bindMyPageNickname(result: UiState<MyPageUiModel>) {
        text = when (result) {
            is UiState.Success -> result.data.nickname
            else -> ""
        }
    }

    @JvmStatic
    @BindingAdapter("app:myPageLevel")
    fun TextView.bindMyPageLevel(result: UiState<MyPageUiModel>) {
        text = when (result) {
            is UiState.Success -> result.data.level
            else -> ""
        }
    }

    @JvmStatic
    @BindingAdapter("app:myPageNextLevel")
    fun TextView.bindMyPageNextLevel(result: UiState<MyPageUiModel>) {
        text = when (result) {
            is UiState.Success -> "${result.data.nextLevel}까지"
            else -> ""
        }
    }

    @JvmStatic
    @BindingAdapter("app:myPageRemainingExp")
    fun TextView.bindMyPageRemainingExp(result: UiState<MyPageUiModel>) {
        text = when (result) {
            is UiState.Success -> "-${result.data.expRemainingNextLevel}"
            else -> ""
        }
    }

    @JvmStatic
    @BindingAdapter("app:quizLevelInfo", "app:levelUp")
    fun TextView.bindQuizLevelInfo(
        result: UiState<QuizResultUiModel>,
        isLevelUp: UiState<Boolean>
    ) {
        when (isLevelUp) {
            is UiState.Success -> {
                if (isLevelUp.data) {
                    text = ""
                    CoroutineScope(Dispatchers.Main).launch {
                        delay(2500)
                        text = when (result) {
                            is UiState.Success -> {
                                val grade = when (result.successOrNull()!!.level.plus(1)) {
                                    1 -> "응애 삐약이"
                                    2 -> "코린이 삐약이"
                                    3 -> "똘똘이 삐약이"
                                    4 -> "학사모 삐약이"
                                    else -> "개발자 삐약이"
                                }
                                TextUtills.setSpannableText(
                                    grade,
                                    "축하합니다!\n${grade}로\n레벨업 하셨어요.",
                                    Color.parseColor("#50C878")
                                )
                            }
                            else -> {
                                ""
                            }
                        }
                    }
                } else {
                    text = when (result) {
                        is UiState.Success -> {
                            val grade = when (result.successOrNull()!!.level) {
                                1 -> "응애 삐약이"
                                2 -> "코린이 삐약이"
                                3 -> "똘똘이 삐약이"
                                4 -> "학사모 삐약이"
                                else -> "개발자 삐약이"
                            }
                            TextUtills.setSpannableText(
                                grade,
                                "현재 레벨은\n${grade}에요.",
                                Color.parseColor("#50C878")
                            )
                        }
                        else -> {
                            ""
                        }
                    }
                }
            }
            else -> {
                text = ""
            }
        }
    }
}