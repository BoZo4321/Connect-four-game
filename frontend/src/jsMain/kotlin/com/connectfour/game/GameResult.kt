package com.connectfour.game

sealed class GameResult {
    object Ongoing : GameResult()
    object Draw : GameResult()
    data class Win(val player: Player, val winningCells: List<Pair<Int, Int>>) : GameResult()
}
