package com.kabir.game.game

object SnakesLaddersLogic {

    private val ladders = mapOf(
        1 to 38, 4 to 14, 9 to 31, 21 to 42, 28 to 84,
        36 to 44, 51 to 67, 71 to 91, 80 to 100,
    )

    private val snakes = mapOf(
        17 to 7, 54 to 34, 62 to 19, 64 to 60,
        87 to 24, 93 to 73, 95 to 75, 98 to 79,
    )

    val jumps: Map<Int, Int> = ladders + snakes

    fun resolveMove(from: Int, diceRoll: Int): Int {
        val target = from + diceRoll
        if (target > 100) return from
        return jumps[target] ?: target
    }

    fun grantsExtraTurn(diceRoll: Int): Boolean = diceRoll == 6

    fun isWinningPosition(position: Int): Boolean = position == 100
}
