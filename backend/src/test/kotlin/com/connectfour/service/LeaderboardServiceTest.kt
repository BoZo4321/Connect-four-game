package com.connectfour.service

import com.connectfour.model.GameResultType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.BDDMockito.given

class LeaderboardServiceTest : ServiceTestBase() {

    private lateinit var service: LeaderboardService

    @BeforeEach
    fun setUp() {
        service = LeaderboardService(repository)
    }

    @Test
    fun playerOneWinIncrementsWinsAndLosses() {
        given(repository.findAll()).willReturn(listOf(
            gameEntity(result = GameResultType.PLAYER_ONE_WIN)
        ))

        val leaderboard = service.getLeaderboard()
        val alice = leaderboard.first { it.playerName == "Alice" }
        val bob = leaderboard.first { it.playerName == "Bob" }

        assertEquals(1, alice.wins)
        assertEquals(0, alice.losses)
        assertEquals(0, bob.wins)
        assertEquals(1, bob.losses)
    }

    @Test
    fun drawIncrementsDrawsForBothPlayers() {
        given(repository.findAll()).willReturn(listOf(
            gameEntity(result = GameResultType.DRAW, winnerName = null)
        ))

        val leaderboard = service.getLeaderboard()
        val alice = leaderboard.first { it.playerName == "Alice" }
        val bob = leaderboard.first { it.playerName == "Bob" }

        assertEquals(1, alice.draws)
        assertEquals(1, bob.draws)
    }

    @Test
    fun leaderboardIsSortedByWinsDescending() {
        given(repository.findAll()).willReturn(listOf(
            gameEntity(playerOneName = "Alice", playerTwoName = "Bob", result = GameResultType.PLAYER_ONE_WIN),
            gameEntity(playerOneName = "Alice", playerTwoName = "Bob", result = GameResultType.PLAYER_ONE_WIN),
            gameEntity(playerOneName = "Bob", playerTwoName = "Alice", result = GameResultType.PLAYER_ONE_WIN)
        ))

        val leaderboard = service.getLeaderboard()

        assertEquals("Alice", leaderboard[0].playerName)
        assertEquals("Bob", leaderboard[1].playerName)
    }
}
