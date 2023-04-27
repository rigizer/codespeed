package com.d208.codespeed.ui.archive

import androidx.cardview.widget.CardView

sealed class CsArchiveStartSideEffects {
    class CardViewClickEvent(val cardView: CardView, val category: String) : CsArchiveStartSideEffects()
    class NavigateCsArchiveFragment(val category: String): CsArchiveStartSideEffects()
}