package com.connectfour.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class GameEngineBoardTest : GameEngineTestBase() {

    @Test
    fun pieceFallsToBottomRow() {
        val state = playMoves(3)
        assertEquals(Player.RED, state.board[5][3])
    }

    @Test
    fun secondPieceStacksOnFirst() {
        val state = playMoves(3, 3)
        assertEquals(Player.RED, state.board[5][3])
        assertEquals(Player.YELLOW, state.board[4][3])
    }

    @Test
    fun playersAlternateAfterEachDrop() {
        assertEquals(Player.YELLOW, playMoves(0).currentPlayer)
        assertEquals(Player.RED, playMoves(0, 1).currentPlayer)
    }

    @Test
    fun dropIntoFullColumnIsIgnored() {
        var state = GameEngine.newGame(config)
        repeat(config.rows) { state = GameEngine.dropPiece(state, 0) }
        val boardSnapshot = state.board
        assertEquals(boardSnapshot, GameEngine.dropPiece(state, 0).board)
    }

    @Test
    fun dropOutOfBoundsIsIgnored() {
        val state = GameEngine.newGame(config)
        assertEquals(state.board, GameEngine.dropPiece(state, -1).board)
        assertEquals(state.board, GameEngine.dropPiece(state, config.cols).board)
    }

    @Test
    fun noMoveAfterGameEnds() {
        val state = playMoves(0, 0, 1, 1, 2, 2, 3)
        assertIs<GameResult.Win>(state.result)
        val boardSnapshot = state.board
        assertEquals(boardSnapshot, GameEngine.dropPiece(state, 4).board)
    }
}
