package com.connectfour.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class GameEngineWinTest : GameEngineTestBase() {

    @Test
    fun horizontalWin() {
        val state = playMoves(0, 0, 1, 1, 2, 2, 3)
        val result = state.result
        assertIs<GameResult.Win>(result)
        assertEquals(Player.RED, result.player)
    }

    @Test
    fun verticalWin() {
        val state = playMoves(0, 1, 0, 1, 0, 1, 0)
        val result = state.result
        assertIs<GameResult.Win>(result)
        assertEquals(Player.RED, result.player)
    }

    @Test
    fun diagonalDownRightWin() {
        val cfg = GameConfig(rows = 4, cols = 4, winLength = 4)
        val state = playMoves(3, 2, 2, 1, 3, 1, 1, 0, 3, 0, 2, 0, 0, cfg = cfg)
        val result = state.result
        assertIs<GameResult.Win>(result)
        assertEquals(Player.RED, result.player)
    }

    @Test
    fun diagonalDownLeftWin() {
        val cfg = GameConfig(rows = 4, cols = 4, winLength = 4)
        val state = playMoves(0, 1, 1, 2, 0, 2, 2, 3, 0, 3, 1, 3, 3, cfg = cfg)
        val result = state.result
        assertIs<GameResult.Win>(result)
        assertEquals(Player.RED, result.player)
    }

    @Test
    fun drawWhenBoardFull() {
        val cfg = GameConfig(rows = 2, cols = 2, winLength = 5)
        val state = playMoves(0, 1, 0, 1, cfg = cfg)
        assertIs<GameResult.Draw>(state.result)
    }

    @Test
    fun winningCellsAreCorrect() {
        val state = playMoves(0, 0, 1, 1, 2, 2, 3)
        val result = state.result
        assertIs<GameResult.Win>(result)
        assertEquals(
            setOf(Pair(5, 0), Pair(5, 1), Pair(5, 2), Pair(5, 3)),
            result.winningCells.toSet()
        )
    }
}
