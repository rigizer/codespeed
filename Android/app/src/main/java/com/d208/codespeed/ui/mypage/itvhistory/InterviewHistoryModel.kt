package com.d208.codespeed.ui.mypage.itvhistory

import android.os.Parcelable
import androidx.annotation.Keep
import com.d208.codespeed.domain.model.interview.InterviewHistoryDomainModel
import com.d208.codespeed.domain.model.interview.Results
import kotlinx.parcelize.Parcelize

data class InterviewHistoryModel (
    val createdAt: Long,
    val scoreList: ArrayList<Int>,
    val resultList: ArrayList<InterviewResultModel>
)

@Keep
@Parcelize
data class InterviewResultModel(
    val questionId: Int,
    val result: Boolean
): Parcelable

fun InterviewHistoryDomainModel.toUIModel() = InterviewHistoryModel(
    createdAt = this.createdAt,
    scoreList = this.scoreList,
    resultList = getInterviewResultModel(this.resultList)
)

fun getInterviewResultModel(resultList: ArrayList<Results>): ArrayList<InterviewResultModel> {
    val res = arrayListOf<InterviewResultModel>()
    resultList.map { it ->
        res.add(InterviewResultModel(it.questionId, it.result))
    }
    return res
}
