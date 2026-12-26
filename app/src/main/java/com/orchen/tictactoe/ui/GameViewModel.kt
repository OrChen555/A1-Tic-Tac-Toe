package com.orchen.tictactoe.ui

import androidx.lifecycle.ViewModel
import com.orchen.tictactoe.game.GameResult
import com.orchen.tictactoe.game.Player
import com.orchen.tictactoe.game.resultOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Everything the game screen shows, in one immutable object. */
data class GameUiState(
    val board: List<Player?> = List(9) { null },
    val currentPlayer: Player = Player.X,
    val result: GameResult = GameResult.Playing,
)

/** The only things the user can do on the game screen. */
sealed interface GameEvent {
    data class CellClicked(val index: Int) : GameEvent
    data object PlayAgain : GameEvent
}

/**
 * Holds the game state so it survives rotation.
 * One state comes out (uiState), one door leads in (onEvent).
 */
class GameViewModel : ViewModel() {

    // Private: only this class can change the state.
    private val _uiState = MutableStateFlow(GameUiState())

    // Read-only: the screen can watch it, but not change it.
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    fun onEvent(event: GameEvent) {
        when (event) {
            is GameEvent.CellClicked -> play(event.index)
            GameEvent.PlayAgain -> _uiState.value = GameUiState()
        }
    }

    private fun play(index: Int) {
        _uiState.update { state ->
            // Ignore the tap if the game is over or the cell is taken.
            if (state.result != GameResult.Playing || state.board[index] != null) {
                return@update state
            }

            // A new board with the current player's mark (we never change the old list).
            val newBoard = state.board.mapIndexed { i, cell ->
                if (i == index) state.currentPlayer else cell
            }
            val newResult = resultOf(newBoard)

            state.copy(
                board = newBoard,
                result = newResult,
                // Switch turns only while the game is still going.
                currentPlayer = if (newResult == GameResult.Playing) {
                    state.currentPlayer.next()
                } else {
                    state.currentPlayer
                },
            )
        }
    }
}
