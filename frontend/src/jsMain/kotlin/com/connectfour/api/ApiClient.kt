package com.connectfour.api

import org.w3c.xhr.XMLHttpRequest

private const val BASE_URL = "http://localhost:8081"

data class LeaderboardEntry(
    val playerName: String,
    val wins: Int,
    val losses: Int,
    val draws: Int,
    val totalGames: Int,
    val winRate: Double
)

object ApiClient {

    fun saveGame(
        playerOneName: String,
        playerTwoName: String,
        winnerName: String?,
        result: String,
        rows: Int,
        cols: Int,
        winCondition: Int,
        movesCount: Int,
        onSuccess: () -> Unit = {},
        onError: () -> Unit = {}
    ) {
        val winnerJson = if (winnerName != null) "\"${winnerName.escapeJson()}\"" else "null"
        val body = """{"playerOneName":"${playerOneName.escapeJson()}","playerTwoName":"${playerTwoName.escapeJson()}","winnerName":$winnerJson,"result":"$result","rows":$rows,"columns":$cols,"winCondition":$winCondition,"movesCount":$movesCount}"""

        val xhr = XMLHttpRequest()
        xhr.open("POST", "$BASE_URL/api/games")
        xhr.setRequestHeader("Content-Type", "application/json")
        xhr.onload = { if (xhr.status.toInt() in 200..299) onSuccess() else onError() }
        xhr.onerror = { onError() }
        xhr.send(body)
    }

    fun getLeaderboard(
        onSuccess: (List<LeaderboardEntry>) -> Unit,
        onError: () -> Unit = {}
    ) {
        val xhr = XMLHttpRequest()
        xhr.open("GET", "$BASE_URL/api/leaderboard")
        xhr.onload = {
            if (xhr.status.toInt() == 200) {
                onSuccess(parseLeaderboard(xhr.responseText))
            } else {
                onError()
            }
        }
        xhr.onerror = { onError() }
        xhr.send()
    }

    private fun parseLeaderboard(json: String): List<LeaderboardEntry> = try {
        val arr = kotlin.js.JSON.parse<Array<dynamic>>(json)
        arr.map { obj ->
            LeaderboardEntry(
                playerName = obj.playerName as String,
                wins = (obj.wins as Number).toInt(),
                losses = (obj.losses as Number).toInt(),
                draws = (obj.draws as Number).toInt(),
                totalGames = (obj.totalGames as Number).toInt(),
                winRate = (obj.winRate as Number).toDouble()
            )
        }.toList()
    } catch (e: Exception) {
        emptyList()
    }

    private fun String.escapeJson() = replace("\\", "\\\\").replace("\"", "\\\"")
}
