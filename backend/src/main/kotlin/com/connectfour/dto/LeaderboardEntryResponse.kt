package com.connectfour.dto

data class LeaderboardEntryResponse(
    val playerName: String,
    val wins: Int,
    val losses: Int,
    val draws: Int,
    val totalGames: Int,
    val winRate: Double
)
