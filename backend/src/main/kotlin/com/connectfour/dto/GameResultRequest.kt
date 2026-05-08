package com.connectfour.dto

import com.connectfour.model.GameResultType

data class GameResultRequest(
    val playerOneName: String,
    val playerTwoName: String,
    val winnerName: String?,
    val result: GameResultType,
    val rows: Int,
    val columns: Int,
    val winCondition: Int,
    val movesCount: Int
)
