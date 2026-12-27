package com.orchen.tictactoe.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.orchen.tictactoe.R
import com.orchen.tictactoe.game.GameResult
import com.orchen.tictactoe.game.Player
import com.orchen.tictactoe.ui.theme.TicTacToeTheme

private const val BOARD_SIZE = 3

/** The only composable that knows the ViewModel: state goes down, events come back up. */
@Composable
fun GameRoute(
    modifier: Modifier = Modifier,
    viewModel: GameViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    GameScreen(
        state = state,
        onEvent = viewModel::onEvent,
        modifier = modifier,
    )
}

/** The whole game screen. Stateless: it draws the state it gets and reports every tap. */
@Composable
fun GameScreen(
    state: GameUiState,
    onEvent: (GameEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        // Scrolls when the content is taller than the screen (landscape).
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
    ) {
        StatusText(result = state.result, currentPlayer = state.currentPlayer)
        Board(
            board = state.board,
            onCellClick = { index -> onEvent(GameEvent.CellClicked(index)) },
        )
        if (state.result != GameResult.Playing) {
            PlayAgainButton(onClick = { onEvent(GameEvent.PlayAgain) })
        }
    }
}

/** Whose turn it is, or how the game ended. */
@Composable
fun StatusText(
    result: GameResult,
    currentPlayer: Player,
    modifier: Modifier = Modifier,
) {
    val text = when (result) {
        GameResult.Playing -> stringResource(R.string.turn, currentPlayer.name)
        is GameResult.Win -> stringResource(R.string.wins, result.player.name)
        GameResult.Draw -> stringResource(R.string.draw)
    }
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.headlineMedium,
    )
}

/** The 3x3 grid. Cells are numbered 0..8, row by row, as in Game.kt. */
@Composable
fun Board(
    board: List<Player?>,
    onCellClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (row in 0 until BOARD_SIZE) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (column in 0 until BOARD_SIZE) {
                    val index = row * BOARD_SIZE + column
                    Cell(
                        mark = board[index],
                        onClick = { onCellClick(index) },
                    )
                }
            }
        }
    }
}

/** One square. It always reports the tap: the ViewModel decides if the move is legal. */
@Composable
fun Cell(
    mark: Player?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.size(80.dp),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = mark?.name ?: "",
                style = MaterialTheme.typography.headlineLarge,
            )
        }
    }
}

@Composable
fun PlayAgainButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(onClick = onClick, modifier = modifier) {
        Text(text = stringResource(R.string.play_again))
    }
}

// --- Previews (fake states, no ViewModel) ---

private val midGameBoard = listOf(
    Player.X, Player.O, null,
    null, Player.X, null,
    null, null, null,
)

private val xWinsBoard = listOf(
    Player.X, Player.X, Player.X,
    Player.O, Player.O, null,
    null, null, null,
)

private val drawBoard = listOf(
    Player.X, Player.O, Player.X,
    Player.X, Player.O, Player.O,
    Player.O, Player.X, Player.X,
)

@Preview(name = "Empty board")
@Composable
private fun GameScreenEmptyPreview() {
    TicTacToeTheme {
        Surface {
            GameScreen(state = GameUiState(), onEvent = {})
        }
    }
}

@Preview(name = "Mid-game, dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun GameScreenMidGameDarkPreview() {
    TicTacToeTheme {
        Surface {
            GameScreen(
                state = GameUiState(board = midGameBoard, currentPlayer = Player.O),
                onEvent = {},
            )
        }
    }
}

@Preview(name = "X wins")
@Composable
private fun GameScreenWinPreview() {
    TicTacToeTheme {
        Surface {
            GameScreen(
                state = GameUiState(board = xWinsBoard, result = GameResult.Win(Player.X)),
                onEvent = {},
            )
        }
    }
}

@Preview(name = "Draw")
@Composable
private fun GameScreenDrawPreview() {
    TicTacToeTheme {
        Surface {
            GameScreen(
                state = GameUiState(board = drawBoard, result = GameResult.Draw),
                onEvent = {},
            )
        }
    }
}

@Preview
@Composable
private fun StatusTextPreview() {
    TicTacToeTheme {
        Surface {
            StatusText(result = GameResult.Playing, currentPlayer = Player.X)
        }
    }
}

@Preview
@Composable
private fun BoardPreview() {
    TicTacToeTheme {
        Surface {
            Board(board = midGameBoard, onCellClick = {})
        }
    }
}

@Preview
@Composable
private fun CellPreview() {
    TicTacToeTheme {
        Surface {
            Cell(mark = Player.X, onClick = {})
        }
    }
}

@Preview
@Composable
private fun PlayAgainButtonPreview() {
    TicTacToeTheme {
        Surface {
            PlayAgainButton(onClick = {})
        }
    }
}
