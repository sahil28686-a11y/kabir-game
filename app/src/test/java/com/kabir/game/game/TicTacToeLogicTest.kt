package com.kabir.game.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TicTacToeLogicTest {

    @Test
    fun emptyBoard_noWinner() {
        val board = listOf(null, null, null, null, null, null, null, null, null)
        assertNull(TicTacToeLogic.checkWinningLine(board))
    }

    @Test
    fun topRowAllPlayer0_winsWithLine012() {
        val board = listOf(0, 0, 0, null, null, null, null, null, null)
        assertEquals(listOf(0, 1, 2), TicTacToeLogic.checkWinningLine(board))
    }

    @Test
    fun middleRowAllPlayer1_winsWithLine345() {
        val board = listOf(null, null, null, 1, 1, 1, null, null, null)
        assertEquals(listOf(3, 4, 5), TicTacToeLogic.checkWinningLine(board))
    }

    @Test
    fun leftColumnAllPlayer0_winsWithLine036() {
        val board = listOf(0, null, null, 0, null, null, 0, null, null)
        assertEquals(listOf(0, 3, 6), TicTacToeLogic.checkWinningLine(board))
    }

    @Test
    fun diagonalTopLeftAllPlayer1_winsWithLine048() {
        val board = listOf(1, null, null, null, 1, null, null, null, 1)
        assertEquals(listOf(0, 4, 8), TicTacToeLogic.checkWinningLine(board))
    }

    @Test
    fun diagonalTopRightAllPlayer0_winsWithLine246() {
        val board = listOf(null, null, 0, null, 0, null, 0, null, null)
        assertEquals(listOf(2, 4, 6), TicTacToeLogic.checkWinningLine(board))
    }

    @Test
    fun mixedLineInRow_noWinner() {
        val board = listOf(0, 1, 0, null, null, null, null, null, null)
        assertNull(TicTacToeLogic.checkWinningLine(board))
    }

    @Test
    fun fullBoardNoWinner_isDraw() {
        val board = listOf(0, 1, 0, 0, 1, 1, 1, 0, 0)
        assertNull(TicTacToeLogic.checkWinningLine(board))
        assertEquals(true, TicTacToeLogic.isDraw(board))
    }

    @Test
    fun partialBoard_notDraw() {
        val board = listOf(0, 1, null, null, null, null, null, null, null)
        assertEquals(false, TicTacToeLogic.isDraw(board))
    }
}
