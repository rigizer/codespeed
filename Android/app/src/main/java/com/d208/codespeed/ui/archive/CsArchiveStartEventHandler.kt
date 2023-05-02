package com.d208.codespeed.ui.archive

import androidx.cardview.widget.CardView

interface CsArchiveStartEventHandler {
    fun cardViewClickEvent(cardView: CardView, category: String)
    fun navigateCsArchiveFragment(category: String)
}