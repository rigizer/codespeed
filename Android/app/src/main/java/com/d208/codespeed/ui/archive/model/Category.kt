package com.d208.codespeed.ui.archive.model

enum class Category(val id: Int, val categoryName: String) {
    NW(1, "네트워크"),
    OS(2, "운영체제"),
    DB(3, "데이터베이스"),
    DS(4, "자료구조"),
    PL(5, "프로그래밍언어"),
    DP(6, "디자인패턴")
}