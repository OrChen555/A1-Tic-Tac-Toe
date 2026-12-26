package com.orchen.tictactoe.game

// The rules of Tic Tac Toe, in plain Kotlin (no Android or Compose imports).
//
// The board is a List<Player?> with 9 cells. null means the cell is empty.
// Cell numbers:
//   0 | 1 | 2
//   3 | 4 | 5
//   6 | 7 | 8

enum class Player {
    X, O;

    fun next(): Player = when (this) {
        X -> O
        O -> X
    }
}

sealed interface GameResult {
    data object Playing : GameResult
    data class Win(val player: Player) : GameResult
    data object Draw : GameResult
}

private val winningLines = listOf(
    listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8), // rows
    listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8), // columns
    listOf(0, 4, 8), listOf(2, 4, 6),                  // diagonals
)

/** The player who owns all 3 cells of a line, or null if nobody does. */
fun winnerOf(board: List<Player?>): Player? {
    for (line in winningLines) {
        val first = board[line[0]]
        if (first != null && board[line[1]] == first && board[line[2]] == first) {
            return first
        }
    }
    return null
}

/** Win if someone has a line, Draw if the board is full, otherwise Playing. */
fun resultOf(board: List<Player?>): GameResult {
    val winner = winnerOf(board)
    return when {
        winner != null -> GameResult.Win(winner)
        board.all { it != null } -> GameResult.Draw
        else -> GameResult.Playing
    }
}
