package com.d208.codespeed.data.preferences

import android.content.Context

internal class AppInfoSharedPreference(context: Context) {
    private val prefs = context.getSharedPreferences("codespeed_prefs", Context.MODE_PRIVATE)

    var isFirstAccess: Boolean
        get() = prefs.getBoolean("isFirstAccess", true)
        set(value) {
            prefs.edit().putBoolean("isFirstAccess", value).apply()
        }
}