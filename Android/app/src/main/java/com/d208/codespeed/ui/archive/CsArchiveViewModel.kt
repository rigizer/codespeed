package com.d208.codespeed.ui.archive

import androidx.cardview.widget.CardView
import androidx.lifecycle.LiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.ui.base.BaseViewModel

class CsArchiveViewModel: BaseViewModel(), CsArchiveStartEventHandler, CsArchiveEventHandler {

    private val _csArchiveStartSideEffects = SingleLiveEvent<CsArchiveStartSideEffects>()
    val csArchiveStartSideEffects: LiveData<CsArchiveStartSideEffects> get() = _csArchiveStartSideEffects

    override fun cardViewClickEvent(cardView: CardView, category: String) {
        _csArchiveStartSideEffects.postValue(CsArchiveStartSideEffects.CardViewClickEvent(cardView, category))
    }

    override fun navigateCsArchiveFragment(category: String) {
        _csArchiveStartSideEffects.postValue(CsArchiveStartSideEffects.NavigateCsArchiveFragment(category))
    }

    private var _selectedCardView = SingleLiveEvent<CardView>()
    val selectedCardView: LiveData<CardView> get() = _selectedCardView

    fun setSelectedCardView(cardView: CardView) {
        _selectedCardView.postValue(cardView)
    }

    private var _selectedCategory = SingleLiveEvent<String>()
    val selectedCategory: LiveData<String> get() = _selectedCategory

    fun setSelectedCategory(category: String) {
        _selectedCategory.postValue(category)
    }
}