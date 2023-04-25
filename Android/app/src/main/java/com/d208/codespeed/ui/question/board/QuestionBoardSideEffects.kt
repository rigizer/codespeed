package com.d208.codespeed.ui.question.board

sealed class QuestionBoardSideEffects {
    object NetworkChipClick: QuestionBoardSideEffects()
    object OperatingSystemChipClick: QuestionBoardSideEffects()
    object DatabaseChipClick: QuestionBoardSideEffects()
    object DataStructureChipClick: QuestionBoardSideEffects()
    object LanguageChipClick: QuestionBoardSideEffects()
    object DesignPatternChipClick: QuestionBoardSideEffects()

    object SortClick: QuestionBoardSideEffects()
    object WriteFabClick: QuestionBoardSideEffects()

    class ListItemClick(
        val questionItemContent: QuestionItemContent
        ): QuestionBoardSideEffects()
}