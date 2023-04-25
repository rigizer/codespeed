package com.d208.codespeed.ui.question.board

interface QuestionBoardEventHandler {
    fun networkChipClickEvent()
    fun operatingSystemChipClickEvent()
    fun databaseChipClickEvent()
    fun dataStructureChipClickEvent()
    fun languageChipClickEvent()
    fun designPatternClickEvent()

    fun sortClickEvent()
    fun fabClickEvent()

    fun listItemClickEvent(questionItemContent: QuestionItemContent)
}