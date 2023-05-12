package com.d208.codespeed.ui.question

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class BoardData(
    val chipsClickState: MutableMap<String, Boolean>,
    val listOrderNum : Int
): Parcelable
