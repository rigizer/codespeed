package com.d208.codespeed.ui.quiz

interface QuizEventHandler {
    fun navigateQuizFragment()
    fun navigateQuizFinishFragment()
    fun clickYes()
    fun clickNo()
    fun nextQuestion()
}