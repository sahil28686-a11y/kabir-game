package com.kabir.game.game

object TicTacToeLogic {

    private val winningLines = listOf(
        listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),   // rows
        listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),   // columns
        listOf(0, 4, 8), listOf(2, 4, 6),                     // diagonals
    )

    fun checkWinningLine(board: List<Int?>): List<Int>? {
        for (line in winningLines) {
            val (a, b, c) = line
            val v = board[a]
            if (v != null && v == board[b] && v == board[c]) {
                return line
            }
        }
        return null
    }

    fun isDraw(board: List<Int?>): Boolean {
        return board.all { it != null } && checkWinningLine(board) == null
    }
}
