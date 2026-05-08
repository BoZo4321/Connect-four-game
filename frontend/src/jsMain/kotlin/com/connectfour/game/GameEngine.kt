package com.connectfour.game

object GameEngine {

    fun newGame(config: GameConfig = GameConfig()): GameState =
        GameState(
            config = config,
            board = List(config.rows) { List(config.cols) { null } }
        )

    fun dropPiece(state: GameState, col: Int): GameState {
        if (state.result !is GameResult.Ongoing) return state
        if (col !in 0 until state.config.cols) return state

        val row = findEmptyRow(state.board, col, state.config.rows) ?: return state

        val newBoard = state.board.mapIndexed { r, rowList ->
            if (r == row) rowList.mapIndexed { c, cell -> if (c == col) state.currentPlayer else cell }
            else rowList
        }

        val result = checkResult(newBoard, row, col, state.currentPlayer, state.config)
        val nextPlayer = if (state.currentPlayer == Player.RED) Player.YELLOW else Player.RED

        return state.copy(
            board = newBoard,
            currentPlayer = if (result is GameResult.Ongoing) nextPlayer else state.currentPlayer,
            result = result
        )
    }

    private fun findEmptyRow(board: List<List<Player?>>, col: Int, rows: Int): Int? {
        for (row in rows - 1 downTo 0) {
            if (board[row][col] == null) return row
        }
        return null
    }

    private fun checkResult(
        board: List<List<Player?>>,
        row: Int,
        col: Int,
        player: Player,
        config: GameConfig
    ): GameResult {
        val directions = listOf(
            Pair(0, 1),
            Pair(1, 0),
            Pair(1, 1),
            Pair(1, -1)
        )

        for ((dr, dc) in directions) {
            val cells = collectLine(board, row, col, dr, dc, config)
            if (cells.size >= config.winLength) {
                return GameResult.Win(player, cells)
            }
        }

        val isDraw = board.all { rowList -> rowList.all { it != null } }
        return if (isDraw) GameResult.Draw else GameResult.Ongoing
    }

    private fun collectLine(
        board: List<List<Player?>>,
        row: Int,
        col: Int,
        dr: Int,
        dc: Int,
        config: GameConfig
    ): List<Pair<Int, Int>> {
        val player = board[row][col] ?: return emptyList()
        val cells = mutableListOf(Pair(row, col))

        for (dir in listOf(1, -1)) {
            var r = row + dr * dir
            var c = col + dc * dir
            while (r in 0 until config.rows && c in 0 until config.cols && board[r][c] == player) {
                cells.add(Pair(r, c))
                r += dr * dir
                c += dc * dir
            }
        }

        return cells
    }
}
