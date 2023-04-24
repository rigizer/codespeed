package com.d208.codespeed.ui.question.board.bottomsheet

sealed class SortBottomsheetSideEffects{
    object RecommendSort: SortBottomsheetSideEffects()
    object DateSort: SortBottomsheetSideEffects()
    object CommentSort: SortBottomsheetSideEffects()
}
