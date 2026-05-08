package com.connectfour.storage

import com.connectfour.game.*
import kotlinx.browser.localStorage

object LocalStorageService {

    private const val GAME_KEY = "cf.savedGame"

    fun saveConfig(config: GameConfig) {
        localStorage.setItem("cf.rows", config.rows.toString())
        localStorage.setItem("cf.cols", config.cols.toString())
        localStorage.setItem("cf.winLength", config.winLength.toString())
    }

    fun loadConfig(): GameConfig = GameConfig(
        rows = localStorage.getItem("cf.rows")?.toIntOrNull() ?: 6,
        cols = localStorage.getItem("cf.cols")?.toIntOrNull() ?: 7,
        winLength = localStorage.getItem("cf.winLength")?.toIntOrNull() ?: 4
    )

    fun savePlayerNames(p1: String, p2: String) {
        localStorage.setItem("cf.p1Name", p1)
        localStorage.setItem("cf.p2Name", p2)
    }

    fun loadPlayerNames(): Pair<String, String> =
        Pair(
            localStorage.getItem("cf.p1Name") ?: "Player 1",
            localStorage.getItem("cf.p2Name") ?: "Player 2"
        )

    fun saveGamePlayerNames(p1: String, p2: String) {
        localStorage.setItem("cf.game.p1Name", p1)
        localStorage.setItem("cf.game.p2Name", p2)
    }

    fun loadGamePlayerNames(): Pair<String, String>? {
        val p1 = localStorage.getItem("cf.game.p1Name") ?: return null
        val p2 = localStorage.getItem("cf.game.p2Name") ?: return null
        return Pair(p1, p2)
    }

    fun hasSavedGame(): Boolean = localStorage.getItem(GAME_KEY) != null

    fun clearGame() {
        localStorage.removeItem(GAME_KEY)
        localStorage.removeItem("cf.game.p1Name")
        localStorage.removeItem("cf.game.p2Name")
    }

    fun saveGame(state: GameState) {
        val board = state.board.flatten().joinToString(",") {
            when (it) { Player.RED -> "R"; Player.YELLOW -> "Y"; else -> "0" }
        }
        val result = when (val r = state.result) {
            is GameResult.Ongoing -> "O"
            is GameResult.Draw -> "D"
            is GameResult.Win -> "W:${r.player.name}:${r.winningCells.joinToString("|") { "${it.first},${it.second}" }}"
        }
        val serialized = listOf(
            "${state.config.rows},${state.config.cols},${state.config.winLength}",
            state.currentPlayer.name,
            board,
            result
        ).joinToString(";")
        localStorage.setItem(GAME_KEY, serialized)
    }

    fun loadGame(): GameState? {
        return try {
        val s = localStorage.getItem(GAME_KEY) ?: return null
        val parts = s.split(";")
        if (parts.size != 4) return null

        val cfg = parts[0].split(",")
        val config = GameConfig(cfg[0].toInt(), cfg[1].toInt(), cfg[2].toInt())
        val currentPlayer = Player.valueOf(parts[1])

        val cells = parts[2].split(",")
        val board = List(config.rows) { row ->
            List(config.cols) { col ->
                when (cells[row * config.cols + col]) {
                    "R" -> Player.RED
                    "Y" -> Player.YELLOW
                    else -> null
                }
            }
        }

        val result: GameResult = when {
            parts[3] == "O" -> GameResult.Ongoing
            parts[3] == "D" -> GameResult.Draw
            parts[3].startsWith("W:") -> {
                val wp = parts[3].removePrefix("W:").split(":")
                val winner = Player.valueOf(wp[0])
                val winCells = if (wp.size > 1 && wp[1].isNotEmpty())
                    wp[1].split("|").map { rc -> val (r, c) = rc.split(","); Pair(r.toInt(), c.toInt()) }
                else emptyList()
                GameResult.Win(winner, winCells)
            }
            else -> return null
        }

        GameState(config, board, currentPlayer, result)
        } catch (e: Exception) {
            null
        }
    }
}
