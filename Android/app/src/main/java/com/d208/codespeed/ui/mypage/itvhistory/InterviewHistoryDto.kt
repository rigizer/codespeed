package com.d208.codespeed.ui.mypage.itvhistory

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

data class InterviewHistoryDto (
    val scoreList: ArrayList<Int>,
    val resultList: ArrayList<InterviewResult>
)

@Parcelize
data class InterviewResult(
    val questionId: Int,
    val result: Boolean
): Parcelable
