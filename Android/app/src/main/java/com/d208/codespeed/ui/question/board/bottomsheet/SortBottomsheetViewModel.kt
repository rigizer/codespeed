package com.d208.codespeed.ui.question.board.bottomsheet

import androidx.lifecycle.LiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.ui.base.BaseViewModel

class SortBottomsheetViewModel: BaseViewModel(), SortBottomsheetEventHandler {
    private val _bottomSheetSideEffect = SingleLiveEvent<SortBottomsheetSideEffects>()
    val bottomSheetSideEffect: LiveData<SortBottomsheetSideEffects> = _bottomSheetSideEffect

    override fun recommendClickEvent() {
        _bottomSheetSideEffect.postValue(
            SortBottomsheetSideEffects.RecommendSort
        )
    }

    override fun dateClickEvent() {
        _bottomSheetSideEffect.postValue(
            SortBottomsheetSideEffects.DateSort
        )
    }

    override fun commentClickEvent() {
        _bottomSheetSideEffect.postValue(
            SortBottomsheetSideEffects.CommentSort
        )
    }
}