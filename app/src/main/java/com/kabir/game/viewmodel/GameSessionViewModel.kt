package com.kabir.game.viewmodel

import androidx.lifecycle.ViewModel
import com.kabir.game.model.Player
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GameSessionViewModel : ViewModel() {

    private val _player1 = MutableStateFlow<Player?>(null)
    val player1: StateFlow<Player?> = _player1.asStateFlow()

    private val _player2 = MutableStateFlow<Player?>(null)
    val player2: StateFlow<Player?> = _player2.asStateFlow()

    private val _lastWinner = MutableStateFlow<Player?>(null)
    val lastWinner: StateFlow<Player?> = _lastWinner.asStateFlow()

    private val _lastDraw = MutableStateFlow(false)
    val lastDraw: StateFlow<Boolean> = _lastDraw.asStateFlow()

    fun setPlayer1(player: Player) { _player1.value = player }
    fun setPlayer2(player: Player) { _player2.value = player }

    fun setResult(winner: Player?, isDraw: Boolean) {
        _lastWinner.value = winner
        _lastDraw.value = isDraw
    }

    fun clear() {
        _player1.value = null
        _player2.value = null
        _lastWinner.value = null
        _lastDraw.value = false
    }

    fun bothReady(): Boolean = _player1.value != null && _player2.value != null
}
