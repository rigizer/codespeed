package com.d208.codespeed.ui.question

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ChipClickState(
    val chipsClickState: MutableMap<String, Boolean>
): Parcelable
