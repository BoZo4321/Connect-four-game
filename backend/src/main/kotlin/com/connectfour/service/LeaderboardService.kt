package com.connectfour.service

import com.connectfour.dto.LeaderboardEntryResponse
import com.connectfour.model.GameResultType
import com.connectfour.repository.GameResultRepository
import org.springframework.stereotype.Service

@Service
class LeaderboardService(
    private val repository: GameResultRepository
) {
    fun getLeaderboard(): List<LeaderboardEntryResponse> {
        val stats = mutableMapOf<String, PlayerStats>()

        repository.findAll().forEach { game ->
            val p1 = game.playerOneName.trim()
            val p2 = game.playerTwoName.trim()

            stats.getOrPut(p1) { PlayerStats(p1) }
            stats.getOrPut(p2) { PlayerStats(p2) }

            when (game.result) {
                GameResultType.PLAYER_ONE_WIN -> { stats[p1]!!.wins++; stats[p2]!!.losses++ }
                GameResultType.PLAYER_TWO_WIN -> { stats[p2]!!.wins++; stats[p1]!!.losses++ }
                GameResultType.DRAW           -> { stats[p1]!!.draws++; stats[p2]!!.draws++ }
            }
        }

        return stats.values
            .map { it.toResponse() }
            .sortedWith(
                compareByDescending<LeaderboardEntryResponse> { it.wins }
                    .thenByDescending { it.winRate }
                    .thenBy { it.playerName }
            )
    }
}

private data class PlayerStats(
    val playerName: String,
    var wins: Int = 0,
    var losses: Int = 0,
    var draws: Int = 0
) {
    fun toResponse(): LeaderboardEntryResponse {
        val total = wins + losses + draws
        return LeaderboardEntryResponse(
            playerName = playerName,
            wins = wins,
            losses = losses,
            draws = draws,
            totalGames = total,
            winRate = if (total == 0) 0.0 else wins.toDouble() / total * 100
        )
    }
}
