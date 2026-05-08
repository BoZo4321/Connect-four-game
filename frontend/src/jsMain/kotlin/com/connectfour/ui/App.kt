package com.connectfour.ui

import androidx.compose.runtime.*
import com.connectfour.api.ApiClient
import com.connectfour.game.GameConfig
import com.connectfour.game.GameEngine
import com.connectfour.game.GameResult
import com.connectfour.game.GameState
import com.connectfour.game.Player
import com.connectfour.storage.LocalStorageService
import org.jetbrains.compose.web.dom.Div

@Composable
fun App() {
    var currentView by remember { mutableStateOf(AppView.MENU) }
    var gameState by remember {
        mutableStateOf(LocalStorageService.loadGame() ?: GameEngine.newGame(LocalStorageService.loadConfig()))
    }
    var hasSavedGame by remember { mutableStateOf(LocalStorageService.hasSavedGame()) }
    var settingsFromGame by remember { mutableStateOf(false) }

    val savedNames = remember { LocalStorageService.loadPlayerNames() }
    var playerOneName by remember { mutableStateOf(savedNames.first) }
    var playerTwoName by remember { mutableStateOf(savedNames.second) }
    var movesCount by remember { mutableStateOf(0) }
    var gameSaved by remember { mutableStateOf(false) }
    var moveHistory by remember { mutableStateOf(emptyList<GameState>()) }

    fun startGame(config: GameConfig) {
        LocalStorageService.saveConfig(config)
        LocalStorageService.clearGame()
        gameState = GameEngine.newGame(config)
        hasSavedGame = false
        movesCount = 0
        gameSaved = false
        moveHistory = emptyList()
        currentView = AppView.GAME
    }

    fun openSettings(fromGame: Boolean) {
        settingsFromGame = fromGame
        currentView = AppView.SETTINGS
    }

    fun backFromSettings() {
        currentView = if (settingsFromGame) AppView.GAME else AppView.MENU
    }

    fun saveResult() {
        val result = gameState.result
        val resultType = when {
            result is GameResult.Win && result.player == Player.RED -> "PLAYER_ONE_WIN"
            result is GameResult.Win && result.player == Player.YELLOW -> "PLAYER_TWO_WIN"
            else -> "DRAW"
        }
        val winnerName = when (result) {
            is GameResult.Win -> if (result.player == Player.RED) playerOneName else playerTwoName
            else -> null
        }
        ApiClient.saveGame(
            playerOneName = playerOneName,
            playerTwoName = playerTwoName,
            winnerName = winnerName,
            result = resultType,
            rows = gameState.config.rows,
            cols = gameState.config.cols,
            winCondition = gameState.config.winLength,
            movesCount = movesCount,
            onSuccess = { gameSaved = true }
        )
    }

    ViewContainer("menu", currentView == AppView.MENU) {
        MenuView(
            hasSavedGame = hasSavedGame,
            config = gameState.config,
            playerOneName = playerOneName,
            playerTwoName = playerTwoName,
            onPlayerOneNameChange = { playerOneName = it; LocalStorageService.savePlayerNames(it, playerTwoName) },
            onPlayerTwoNameChange = { playerTwoName = it; LocalStorageService.savePlayerNames(playerOneName, it) },
            onResume = {
                LocalStorageService.loadGamePlayerNames()?.let { (p1, p2) ->
                    playerOneName = p1
                    playerTwoName = p2
                }
                currentView = AppView.GAME
            },
            onStart = { startGame(gameState.config) },
            onSettings = { openSettings(false) },
            onLeaderboard = { currentView = AppView.LEADERBOARD }
        )
    }

    ViewContainer("settings", currentView == AppView.SETTINGS) {
        SettingsView(
            current = gameState.config,
            onBack = ::backFromSettings,
            onApply = { newConfig -> startGame(newConfig) }
        )
    }

    ViewContainer("game", currentView == AppView.GAME) {
        GameView(
            gameState = gameState,
            playerOneName = playerOneName,
            playerTwoName = playerTwoName,
            gameSaved = gameSaved,
            onDrop = { col ->
                moveHistory = moveHistory + gameState
                gameState = GameEngine.dropPiece(gameState, col)
                movesCount++
                if (gameState.result is GameResult.Ongoing) {
                    LocalStorageService.saveGame(gameState)
                    LocalStorageService.saveGamePlayerNames(playerOneName, playerTwoName)
                    hasSavedGame = true
                } else {
                    LocalStorageService.clearGame()
                    hasSavedGame = false
                }
            },
            canUndo = moveHistory.isNotEmpty() && gameState.result is GameResult.Ongoing,
            onUndo = {
                val prev = moveHistory.last()
                moveHistory = moveHistory.dropLast(1)
                gameState = prev
                movesCount--
                if (moveHistory.isEmpty()) {
                    LocalStorageService.clearGame()
                    hasSavedGame = false
                } else {
                    LocalStorageService.saveGame(prev)
                    hasSavedGame = true
                }
            },
            onNewGame = { startGame(gameState.config) },
            onSettings = { openSettings(true) },
            onMenu = { currentView = AppView.MENU },
            onSaveResult = ::saveResult
        )
    }

    ViewContainer("leaderboard", currentView == AppView.LEADERBOARD) {
        LeaderboardView(isActive = currentView == AppView.LEADERBOARD, onBack = { currentView = AppView.MENU })
    }
}

@Composable
private fun ViewContainer(name: String, active: Boolean, content: @Composable () -> Unit) {
    Div({
        classes("view")
        if (active) classes("active")
        id("view-$name")
    }) {
        content()
    }
}
