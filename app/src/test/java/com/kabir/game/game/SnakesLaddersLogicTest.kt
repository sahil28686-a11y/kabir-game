package com.kabir.game.game

import org.junit.Assert.assertEquals
import org.junit.Test

class SnakesLaddersLogicTest {

    @Test
    fun normalMove_movesByDiceAmount() {
        assertEquals(5, SnakesLaddersLogic.resolveMove(from = 0, diceRoll = 5))
    }

    @Test
    fun landingOnLadderBottom_climbsToTop() {
        // 4 -> 14 is a ladder
        assertEquals(14, SnakesLaddersLogic.resolveMove(from = 3, diceRoll = 1))
    }

    @Test
    fun landingOnSnakeHead_slidesToTail() {
        // 17 -> 7 is a snake
        assertEquals(7, SnakesLaddersLogic.resolveMove(from = 15, diceRoll = 2))
    }

    @Test
    fun overshootPast100_staysInPlace() {
        assertEquals(98, SnakesLaddersLogic.resolveMove(from = 98, diceRoll = 4))
    }

    @Test
    fun exactLandingOn100_wins() {
        assertEquals(100, SnakesLaddersLogic.resolveMove(from = 96, diceRoll = 4))
    }

    @Test
    fun landingOn80LadderReaches100_wins() {
        // 80 -> 100 is a ladder
        assertEquals(100, SnakesLaddersLogic.resolveMove(from = 77, diceRoll = 3))
    }

    @Test
    fun rollOf6_meansExtraTurn() {
        assertEquals(true, SnakesLaddersLogic.grantsExtraTurn(6))
        assertEquals(false, SnakesLaddersLogic.grantsExtraTurn(5))
        assertEquals(false, SnakesLaddersLogic.grantsExtraTurn(1))
    }

    @Test
    fun isWinningPosition_only100() {
        assertEquals(true, SnakesLaddersLogic.isWinningPosition(100))
        assertEquals(false, SnakesLaddersLogic.isWinningPosition(99))
        assertEquals(false, SnakesLaddersLogic.isWinningPosition(0))
    }
}
