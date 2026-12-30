package com.Famdiba1.Huqsoz.core.navigation

sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    data class Game(val boardIndex: Int, val attempt: Int) : Screen
    data class Result(val outcomeId: Long) : Screen
    data object Chapters : Screen
    data object Rules : Screen
    data object Stats : Screen
    data object Settings : Screen
}
