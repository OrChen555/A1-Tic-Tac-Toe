# SPEC — A1 Tic Tac Toe

## What we are building
A Tic Tac Toe game for Android, built with Jetpack Compose and Material 3. Two players share one device and take turns tapping cells on a 3×3 board.

## Rules and behavior
- **X** always moves first, then **O**, alternating.
- A status line always shows whose turn it is (e.g. "Turn: X").
- Tapping an empty cell places the current player's mark. Tapping a filled cell, or any cell after the game has ended, does nothing.
- After every move the app checks for a winner (3 in a row, column, or diagonal) or a draw (board full, no winner).
- When the game ends, the status shows the result: **"X wins"**, **"O wins"**, or **"Draw"**, and a **Play again** button appears.
- **Play again** clears the board and starts a new game with X to move.
- Rotating the phone mid-game must **not** reset the board, the current turn, or the result.

## Out of scope
- Playing against the computer, online play, scores across games, settings, sounds.
- Keeping the game after Android kills the app in the background (process death). Only rotation is required.

## Technical approach
- Single Activity, UI in Compose with Material 3 only (no XML layouts).
- Game state (board, current player, result) is held in a `ViewModel` so it survives rotation. The lecturer confirmed a ViewModel is allowed for A1.
- UDF: the ViewModel exposes one read-only state, and the UI sends every tap through one `onEvent` function.
- Win/draw logic is kept in plain Kotlin, separate from the UI, with unit tests.

## Done when
- All behaviors above work on an emulator or device, including rotation mid-game.
- `./gradlew assembleDebug` and `./gradlew test` succeed.
- Repo has `README.md` (how to run + link to a 1–3 min screen recording), `CLAUDE.md`, `REVIEW_LOG.md` (≥4 agent mistakes: the brief asks for 3, Lecture 1 says 4), and a git tag `a1` on the submitted commit.
