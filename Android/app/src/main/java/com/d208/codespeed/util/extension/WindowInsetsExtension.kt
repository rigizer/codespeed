package com.d208.codespeed.util.extension

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.View
import androidx.core.graphics.ColorUtils
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.doOnAttach

// 이 값보다 밝은 배경에서는 검은 아이콘이 흰 아이콘보다 잘 보임 (WCAG 명도 대비 기준)
private const val LIGHT_BACKGROUND_LUMINANCE = 0.179

/**
 * 시스템 바, 카메라 구멍, 키보드에 내용이 가리지 않도록 안쪽 여백 추가
 * 배경은 여백까지 그려지므로 시스템 바 뒤로 이어짐
 * */
fun View.applySystemBarInsets() {
    val left = paddingLeft
    val top = paddingTop
    val right = paddingRight
    val bottom = paddingBottom

    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val bars = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout() or
                    WindowInsetsCompat.Type.ime()
        )
        view.setPadding(left + bars.left, top + bars.top, right + bars.right, bottom + bars.bottom)
        insets
    }
    doOnAttach { ViewCompat.requestApplyInsets(it) }
}

/**
 * 창 배경과 시스템 바 아이콘 색을 화면 배경에 맞춤
 * (큰 화면에서는 화면 좌우의 남는 영역에 창 배경이 보임)
 * */
fun Activity.matchSystemBarsTo(screen: View) {
    val color = (screen.background as? ColorDrawable)?.color ?: Color.WHITE
    val isLight = ColorUtils.calculateLuminance(color) > LIGHT_BACKGROUND_LUMINANCE

    window.setBackgroundDrawable(ColorDrawable(color))
    WindowCompat.getInsetsController(window, screen).apply {
        isAppearanceLightStatusBars = isLight
        isAppearanceLightNavigationBars = isLight
    }
}
