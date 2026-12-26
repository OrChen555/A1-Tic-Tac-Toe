package com.orchen.tictactoe.ui

import com.orchen.tictactoe.game.GameResult
import com.orchen.tictactoe.game.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GameViewModelTest {

    private val viewModel = GameViewModel()

    // Taps the given cells in order (X, O, X, ... take turns automatically).
    private fun clicks(vararg cells: Int) {
        for (cell in cells) {
            viewModel.onEvent(GameEvent.CellClicked(cell))
        }
    }

    private val state: GameUiState
        get() = viewModel.uiState.value

    @Test
    fun `starts with an empty board, X to move, still playing`() {
        assertEquals(GameUiState(), state)
        assertEquals(List(9) { null }, state.board)
        assertEquals(Player.X, state.currentPlayer)
        assertEquals(GameResult.Playing, state.result)
    }

    @Test
    fun `first tap places X and the turn passes to O`() {
        clicks(4)
        assertEquals(Player.X, state.board[4])
        assertEquals(Player.O, state.currentPlayer)
    }

    @Test
    fun `players alternate X, O, X`() {
        clicks(0, 1, 2)
        assertEquals(Player.X, state.board[0])
        assertEquals(Player.O, state.board[1])
        assertEquals(Player.X, state.board[2])
        assertEquals(Player.O, state.currentPlayer)
    }

    @Test
    fun `tap on a filled cell changes nothing`() {
        clicks(4)
        val before = state
        clicks(4) // O tries the same cell
        assertEquals(before, state)
    }

    @Test
    fun `X completes the top row and wins`() {
        clicks(0, 3, 1, 4, 2) // X: 0, 1, 2   O: 3, 4
        assertEquals(GameResult.Win(Player.X), state.result)
    }

    @Test
    fun `taps after a win are ignored`() {
        clicks(0, 3, 1, 4, 2) // X wins
        val before = state
        clicks(5)
        assertEquals(before, state)
        assertNull(state.board[5])
    }

    @Test
    fun `full board with no line is a draw`() {
        // Ends as:  X O X
        //           X O O
        //           O X X
        clicks(0, 1, 2, 4, 7, 5, 3, 6, 8)
        assertEquals(GameResult.Draw, state.result)
    }

    @Test
    fun `play again goes back to the starting state`() {
        clicks(0, 3, 1, 4, 2) // X wins
        viewModel.onEvent(GameEvent.PlayAgain)
        assertEquals(GameUiState(), state)
    }
}
