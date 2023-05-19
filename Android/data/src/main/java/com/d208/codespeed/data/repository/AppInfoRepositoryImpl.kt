package com.d208.codespeed.data.repository

import com.d208.codespeed.data.preferences.AppInfoSharedPreference
import com.d208.codespeed.domain.repository.AppInfoRepository
import javax.inject.Inject

internal class AppInfoRepositoryImpl @Inject constructor(
    private val appInfoSharedPreference: AppInfoSharedPreference
): AppInfoRepository {
    override fun setIsFirstAccess(value: Boolean) {
        appInfoSharedPreference.isFirstAccess = value
    }

    override fun getIsFirstAccess(): Boolean {
        return appInfoSharedPreference.isFirstAccess
    }
}