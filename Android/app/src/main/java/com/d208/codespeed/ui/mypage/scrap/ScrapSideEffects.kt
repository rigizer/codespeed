package com.d208.codespeed.ui.mypage.scrap

sealed class ScrapSideEffects {
    class ListItemClick(
        val contentUiModel: ScrapContentUiModel
    ): ScrapSideEffects()
}