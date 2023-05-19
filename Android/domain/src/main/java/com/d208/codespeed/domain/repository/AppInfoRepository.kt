package com.d208.codespeed.domain.repository

interface AppInfoRepository {
    fun setIsFirstAccess(value: Boolean)
    fun getIsFirstAccess(): Boolean
}