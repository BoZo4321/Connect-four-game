package com.connectfour.game

data class GameConfig(
    val rows: Int = 6,
    val cols: Int = 7,
    val winLength: Int = 4
)
