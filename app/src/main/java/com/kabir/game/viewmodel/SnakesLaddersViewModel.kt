package com.kabir.game.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kabir.game.game.SnakesLaddersLogic
import com.kabir.game.model.Player
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

data class SnakesLaddersState(
    val player1Position: Int = 0,
    val player2Position: Int = 0,
    val currentPlayerIndex: Int = 0,
    val lastDiceRoll: Int? = null,
    val isRolling: Boolean = false,
    val isMoving: Boolean = false,
    val winner: Player? = null,
)

class SnakesLaddersViewModel(
    private val player1: Player,
    private val player2: Player,
) : ViewModel() {

    private val _state = MutableStateFlow(SnakesLaddersState())
    val state: StateFlow<SnakesLaddersState> = _state.asStateFlow()

    fun rollDice() {
        val current = _state.value
        if (current.isRolling || current.isMoving || current.winner != null) return

        viewModelScope.launch {
            _state.value = current.copy(isRolling = true, lastDiceRoll = null)
            delay(500)
            val roll = Random.nextInt(1, 7)
            _state.value = _state.value.copy(isRolling = false, lastDiceRoll = roll, isMoving = true)
            delay(200)
            applyMove(roll)
            _state.value = _state.value.copy(isMoving = false)

            val winner = computeWinner()
            if (winner != null) {
                _state.value = _state.value.copy(winner = winner)
                return@launch
            }
            if (!SnakesLaddersLogic.grantsExtraTurn(roll)) {
                _state.value = _state.value.copy(
                    currentPlayerIndex = 1 - _state.value.currentPlayerIndex
                )
            }
        }
    }

    private fun applyMove(roll: Int) {
        val s = _state.value
        _state.value = if (s.currentPlayerIndex == 0) {
            s.copy(player1Position = SnakesLaddersLogic.resolveMove(s.player1Position, roll))
        } else {
            s.copy(player2Position = SnakesLaddersLogic.resolveMove(s.player2Position, roll))
        }
    }

    private fun computeWinner(): Player? {
        val s = _state.value
        return when {
            SnakesLaddersLogic.isWinningPosition(s.player1Position) -> player1
            SnakesLaddersLogic.isWinningPosition(s.player2Position) -> player2
            else -> null
        }
    }

    fun reset() { _state.value = SnakesLaddersState() }

    fun playerAt(index: Int): Player = if (index == 0) player1 else player2
}
