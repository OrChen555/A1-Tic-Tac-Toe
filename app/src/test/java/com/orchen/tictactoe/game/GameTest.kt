package com.orchen.tictactoe.game

import org.junit.Assert.assertEquals
import org.junit.Test

class GameTest {

    // Builds a board from 3 readable rows: 'X', 'O', or '.' for an empty cell.
    private fun board(vararg rows: String): List<Player?> {
        val cells = rows.joinToString("")
        require(cells.length == 9) { "A board needs exactly 9 cells" }
        return cells.map { cell ->
            when (cell) {
                'X' -> Player.X
                'O' -> Player.O
                else -> null
            }
        }
    }

    // --- Game still going ---

    @Test
    fun `empty board is still playing`() {
        val b = board("...", "...", "...")
        assertEquals(GameResult.Playing, resultOf(b))
    }

    @Test
    fun `partly filled board with no line is still playing`() {
        val b = board("XO.", ".X.", "..O")
        assertEquals(GameResult.Playing, resultOf(b))
    }

    // --- Rows ---

    @Test
    fun `X wins with the top row`() {
        val b = board("XXX", "OO.", "...")
        assertEquals(GameResult.Win(Player.X), resultOf(b))
    }

    @Test
    fun `X wins with the middle row`() {
        val b = board("OO.", "XXX", "...")
        assertEquals(GameResult.Win(Player.X), resultOf(b))
    }

    @Test
    fun `X wins with the bottom row`() {
        val b = board("OO.", "...", "XXX")
        assertEquals(GameResult.Win(Player.X), resultOf(b))
    }

    // --- Columns ---

    @Test
    fun `O wins with the left column`() {
        val b = board("OX.", "OX.", "O..")
        assertEquals(GameResult.Win(Player.O), resultOf(b))
    }

    @Test
    fun `O wins with the middle column`() {
        val b = board("XO.", "XO.", ".O.")
        assertEquals(GameResult.Win(Player.O), resultOf(b))
    }

    @Test
    fun `O wins with the right column`() {
        val b = board("X.O", "X.O", "..O")
        assertEquals(GameResult.Win(Player.O), resultOf(b))
    }

    // --- Diagonals ---

    @Test
    fun `X wins with the diagonal from top-left`() {
        val b = board("X.O", ".XO", "..X")
        assertEquals(GameResult.Win(Player.X), resultOf(b))
    }

    @Test
    fun `O wins with the diagonal from top-right`() {
        val b = board("X.O", "XO.", "O..")
        assertEquals(GameResult.Win(Player.O), resultOf(b))
    }

    // --- Full board ---

    @Test
    fun `full board with no line is a draw`() {
        val b = board("XOX", "XOO", "OXX")
        assertEquals(GameResult.Draw, resultOf(b))
    }

    @Test
    fun `full board where the last move made a line is a win, not a draw`() {
        val b = board("XOX", "OXO", "OXX")
        assertEquals(GameResult.Win(Player.X), resultOf(b))
    }

    // --- Players ---

    @Test
    fun `next player alternates between X and O`() {
        assertEquals(Player.O, Player.X.next())
        assertEquals(Player.X, Player.O.next())
    }
}
