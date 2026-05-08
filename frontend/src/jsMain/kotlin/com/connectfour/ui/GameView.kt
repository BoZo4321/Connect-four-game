package com.connectfour.ui

import androidx.compose.runtime.*
import com.connectfour.game.GameResult
import com.connectfour.game.GameState
import com.connectfour.game.Player
import kotlinx.browser.window
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.*

private const val C1 = "#ff731a"
private const val C2 = "#ec00c6"

private fun playerColor(player: Player) = if (player == Player.RED) C1 else C2
private fun playerName(player: Player, p1: String, p2: String) =
    if (player == Player.RED) p1 else p2

@Composable
fun GameView(
    gameState: GameState,
    playerOneName: String,
    playerTwoName: String,
    gameSaved: Boolean,
    canUndo: Boolean,
    onDrop: (Int) -> Unit,
    onUndo: () -> Unit,
    onNewGame: () -> Unit,
    onSettings: () -> Unit,
    onMenu: () -> Unit,
    onSaveResult: () -> Unit
) {
    val config = gameState.config
    val board = gameState.board
    val result = gameState.result
    val isOver = result !is GameResult.Ongoing

    val winningCells = (result as? GameResult.Win)?.winningCells?.toSet() ?: emptySet()

    var lastCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var hovCol by remember { mutableStateOf<Int?>(null) }
    var windowWidth by remember { mutableStateOf(window.innerWidth) }
    var windowHeight by remember { mutableStateOf(window.innerHeight) }

    DisposableEffect(Unit) {
        val handler: (org.w3c.dom.events.Event) -> Unit = {
            windowWidth = window.innerWidth
            windowHeight = window.innerHeight
        }
        window.addEventListener("resize", handler)
        onDispose { window.removeEventListener("resize", handler) }
    }

    // Reset, when a new game starts
    if (board.all { row -> row.all { it == null } }) lastCell = null

    val cs: Int = run {
        val w = (minOf(windowWidth, 720) - 44) / config.cols
        val h = (windowHeight - 210) / config.rows
        maxOf(28, minOf(72, w, h))
    }
    val boardW = config.cols * cs + (config.cols - 1) * 4

    fun handleDrop(col: Int) {
        if (isOver || board[0][col] != null) return
        val row = (config.rows - 1 downTo 0).firstOrNull { board[it][col] == null } ?: return
        lastCell = Pair(row, col)
        onDrop(col)
    }

    Div({
        style {
            display(DisplayStyle.Flex)
            flexDirection(FlexDirection.Column)
            property("align-items", "center")
            property("gap", "10px")
            width(100.percent)
        }
    }) {
        Div({
            classes("slide-down")
            style {
                display(DisplayStyle.Flex)
                property("justify-content", "space-between")
                property("align-items", "center")
                property("flex-wrap", "wrap")
                property("gap", "6px")
                width(100.percent)
                property("max-width", "${boardW + 24}px")
                property("padding-top", "4px")
            }
        }) {
            Div({ style { display(DisplayStyle.Flex); property("gap", "6px") } }) {
                Button({ classes("btn", "btn-sm"); onClick { onMenu() } }) { Text("← Menu") }
                Button({
                    classes("btn", "btn-sm")
                    if (!canUndo) attr("disabled", "")
                    onClick { lastCell = null; onUndo() }
                }) { Text("↩ Undo") }
            }
            Span({
                style {
                    property("font-weight", "500")
                    fontSize(14.px)
                    color(Color("#94a3b8"))
                }
            }) { Text("Connect ${config.winLength}") }
            Button({ classes("btn", "btn-sm"); onClick { onNewGame() } }) { Text("↺ New") }
        }

        // Status bar
        val (statusBorder, statusBg) = when (result) {
            is GameResult.Win -> playerColor(result.player) to "${playerColor(result.player)}18"
            else -> "rgba(255,255,255,.1)" to "#1e293b"
        }
        Div({
            classes("slide-down")
            style {
                borderRadius(12.px)
                property("padding", "10px 22px")
                property("text-align", "center")
                property("transition", "all .3s")
                width(100.percent)
                property("max-width", "${boardW + 24}px")
                property("border", "1.5px solid $statusBorder")
                backgroundColor(Color(statusBg))
            }
        }) {
            when (result) {
                is GameResult.Ongoing -> {
                    val pc = playerColor(gameState.currentPlayer)
                    val pn = playerName(gameState.currentPlayer, playerOneName, playerTwoName)
                    Div({ style { display(DisplayStyle.Flex); property("align-items", "center"); property("justify-content", "center"); property("gap", "10px") } }) {
                        Div({ style { width(12.px); height(12.px); borderRadius(50.percent); backgroundColor(Color(pc)); property("box-shadow", "0 0 8px $pc") } }) {}
                        Span({ style { property("font-weight", "500"); fontSize(15.px) } }) { Text("$pn's turn") }
                    }
                }
                is GameResult.Win -> {
                    val pc = playerColor(result.player)
                    val pn = playerName(result.player, playerOneName, playerTwoName)
                    Div({ style { display(DisplayStyle.Flex); property("align-items", "center"); property("justify-content", "center"); property("gap", "10px") } }) {
                        Div({ style { width(14.px); height(14.px); borderRadius(50.percent); backgroundColor(Color(pc)) } }) {}
                        Span({ style { property("font-weight", "500"); fontSize(16.px); color(Color(pc)) } }) { Text("🎉 $pn wins!") }
                    }
                }
                is GameResult.Draw -> {
                    Span({ style { property("font-weight", "500"); fontSize(16.px) } }) { Text("🤝 It's a draw!") }
                }
            }
        }

        // Column indicators
        Div({
            style {
                property("display", "grid")
                property("grid-template-columns", "repeat(${config.cols}, ${cs}px)")
                property("gap", "4px")
                property("margin-bottom", "-6px")
            }
        }) {
            for (col in 0 until config.cols) {
                val isFull = board[0][col] != null
                val isHovered = hovCol == col && !isFull && !isOver
                val pc = playerColor(gameState.currentPlayer)
                Div({
                    style {
                        height(7.px)
                        borderRadius(4.px)
                        backgroundColor(Color(if (isHovered) pc else "transparent"))
                        property("transition", "background .14s")
                    }
                }) {}
            }
        }

        // Board
        Div({
            style {
                backgroundColor(Color("#1e3a8a"))
                borderRadius(14.px)
                padding(6.px)
                property("position", "relative")
                property("box-shadow", "0 10px 40px rgba(0,0,0,.4)")
            }
        }) {
            // Grid of cells
            Div({
                style {
                    property("display", "grid")
                    property("grid-template-columns", "repeat(${config.cols}, ${cs}px)")
                    property("grid-template-rows", "repeat(${config.rows}, ${cs}px)")
                    property("gap", "4px")
                }
            }) {
                for (row in 0 until config.rows) {
                    for (col in 0 until config.cols) {
                        BoardCell(
                            player = board[row][col],
                            isNew = lastCell == Pair(row, col),
                            isWin = Pair(row, col) in winningCells,
                            size = cs
                        )
                    }
                }
            }

            if (!isOver) {
                Div({
                    style {
                        property("position", "absolute")
                        property("inset", "6px")
                        display(DisplayStyle.Flex)
                        property("gap", "4px")
                    }
                }) {
                    for (col in 0 until config.cols) {
                        val isFull = board[0][col] != null
                        Button({
                            classes("col-overlay-btn")
                            if (isFull) attr("disabled", "")
                            attr("aria-label", "Drop in column ${col + 1}")
                            onClick { handleDrop(col) }
                            onMouseEnter { hovCol = col }
                            onMouseLeave { if (hovCol == col) hovCol = null }
                        }) {}
                    }
                }
            }
        }

        // Game-over actions
        if (isOver) {
            Div({
                classes("fade-up")
                style {
                    display(DisplayStyle.Flex)
                    property("gap", "10px")
                    property("flex-wrap", "wrap")
                    property("justify-content", "center")
                    property("margin-top", "4px")
                }
            }) {
                Button({ classes("btn", "btn-primary"); onClick { onNewGame() } }) { Text("Play again") }
                Button({
                    classes("btn", if (gameSaved) "btn-success" else "btn")
                    if (gameSaved) attr("disabled", "")
                    onClick { onSaveResult() }
                }) { Text(if (gameSaved) "✓ Saved" else "💾 Save result") }
                Button({ classes("btn"); onClick { onSettings() } }) { Text("⚙ Settings") }
            }
        }
    }
}

@Composable
private fun BoardCell(player: Player?, isNew: Boolean, isWin: Boolean, size: Int) {
    Div({
        style {
            width(size.px)
            height(size.px)
            borderRadius(50.percent)
            backgroundColor(Color("#0f172a"))
            property("box-shadow", "inset 0 3px 8px rgba(0,0,0,.7)")
            display(DisplayStyle.Flex)
            property("align-items", "center")
            property("justify-content", "center")
            property("overflow", "hidden")
        }
    }) {
        if (player != null) {
            val pc = playerColor(player)
            val shadow = if (isWin)
                "0 0 0 3px white, 0 0 18px $pc"
            else
                "inset 0 -4px 8px rgba(0,0,0,.28), inset 0 3px 7px rgba(255,255,255,.22)"
            Div({
                if (isNew) classes("piece-new")
                if (isWin) classes("piece-win")
                style {
                    property("width", "87%")
                    property("height", "87%")
                    borderRadius(50.percent)
                    backgroundColor(Color(pc))
                    property("box-shadow", shadow)
                }
            }) {}
        }
    }
}
