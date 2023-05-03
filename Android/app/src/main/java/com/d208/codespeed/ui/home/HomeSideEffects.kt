package com.d208.codespeed.ui.home


sealed class HomeSideEffects{
    class ShowToast(val content : String) : HomeSideEffects()
    object NavigateInterViewFragment : HomeSideEffects()
    object NavigateMyPageMainFragment : HomeSideEffects()
    object NavigateQuestionBoardFragment : HomeSideEffects()
    object NavigateQuizStartFragment : HomeSideEffects()
    object NavigateCsArchiveStartFragment : HomeSideEffects()
}
