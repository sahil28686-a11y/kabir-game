package com.kabir.game.nav

object Routes {
    const val MAIN_MENU = "main_menu"
    const val PLAYER_SETUP = "player_setup/{game}"
    const val SNAKES_LADDERS = "snakes_ladders"
    const val TIC_TAC_TOE = "tic_tac_toe"
    const val WINNER = "winner/{game}"

    fun playerSetup(game: String) = "player_setup/$game"
    fun winner(game: String) = "winner/$game"

    const val GAME_SL = "sl"
    const val GAME_TTT = "ttt"
}
