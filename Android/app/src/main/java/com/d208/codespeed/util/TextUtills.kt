package com.d208.codespeed.util

import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.util.Log

object TextUtills {
    //textview 특정 text 컬러나 스타일 바꾸기
    fun setSpannableText(text: String, content: String,color:Int): SpannableString {
        val spannableString = SpannableString(content)
        val start: Int = content.indexOf(text)
        val end = start + text.length
        spannableString.apply {
            setSpan(
                ForegroundColorSpan(color),
                start,
                end,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
//            setSpan(StyleSpan(Typeface.BOLD), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        return spannableString
    }
}
