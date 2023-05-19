package com.d208.codespeed.util.extension

import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.RelativeSizeSpan
import android.Manifest
import android.app.Service
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.app.ActivityCompat
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Long타입의 변수를 MM:SS로 변경(분, 초)
 * */
fun Long.toMinute() : String{
    val simpleDateFormat = SimpleDateFormat("mm:ss",Locale.KOREA)
    return simpleDateFormat.format(this)
}

/**
 * Long타입의 변수를 YYYY.MM.DD로 변경(년월일)
 * */
fun Long.toDate() : String{
    val simpleDateFormat = SimpleDateFormat("yyyy.MM.dd", Locale.KOREA)
    return simpleDateFormat.format(this)
}