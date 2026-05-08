package com.connectfour.game

abstract class GameEngineTestBase {

    protected val config = GameConfig(rows = 6, cols = 7, winLength = 4)

    protected fun playMoves(vararg cols: Int, cfg: GameConfig = config): GameState {
        var state = GameEngine.newGame(cfg)
        for (col in cols) state = GameEngine.dropPiece(state, col)
        return state
    }
}
