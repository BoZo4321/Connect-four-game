package com.connectfour.game

data class GameState(
    val config: GameConfig = GameConfig(),
    val board: List<List<Player?>> = List(GameConfig().rows) { List(GameConfig().cols) { null } },
    val currentPlayer: Player = Player.RED,
    val result: GameResult = GameResult.Ongoing
)
