package com.connectfour.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class GameEngineInitTest : GameEngineTestBase() {

    @Test
    fun newGameBoardIsEmpty() {
        val state = GameEngine.newGame(config)
        assertTrue(state.board.all { row -> row.all { it == null } })
    }

    @Test
    fun newGameFirstPlayerIsRed() {
        assertEquals(Player.RED, GameEngine.newGame(config).currentPlayer)
    }

    @Test
    fun newGameResultIsOngoing() {
        assertIs<GameResult.Ongoing>(GameEngine.newGame(config).result)
    }
}
