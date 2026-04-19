package com.kabir.game.viewmodel

import androidx.lifecycle.ViewModel
import com.kabir.game.game.TicTacToeLogic
import com.kabir.game.model.Player
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class TicTacToeState(
    val board: List<Int?> = List(9) { null },
    val currentPlayerIndex: Int = 0,
    val winner: Player? = null,
    val isDraw: Boolean = false,
    val winningLine: List<Int>? = null,
)

class TicTacToeViewModel(
    private val player1: Player,
    private val player2: Player,
) : ViewModel() {

    private val _state = MutableStateFlow(TicTacToeState())
    val state: StateFlow<TicTacToeState> = _state.asStateFlow()

    fun tapCell(index: Int) {
        val s = _state.value
        if (s.winner != null || s.isDraw) return
        if (s.board[index] != null) return

        val newBoard = s.board.toMutableList().apply { this[index] = s.currentPlayerIndex }
        val winningLine = TicTacToeLogic.checkWinningLine(newBoard)
        val winner = winningLine?.let { if (s.currentPlayerIndex == 0) player1 else player2 }
        val isDraw = winner == null && TicTacToeLogic.isDraw(newBoard)

        _state.value = s.copy(
            board = newBoard,
            currentPlayerIndex = if (winner != null || isDraw) s.currentPlayerIndex else 1 - s.currentPlayerIndex,
            winner = winner,
            isDraw = isDraw,
            winningLine = winningLine,
        )
    }

    fun reset() { _state.value = TicTacToeState() }

    fun playerAt(index: Int): Player = if (index == 0) player1 else player2
}
