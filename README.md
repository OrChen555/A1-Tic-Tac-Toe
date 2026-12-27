# Tic Tac Toe

A two-player Tic Tac Toe game for one Android device, built with Kotlin, Jetpack Compose and Material 3.
Assignment A1, Mobile Application Development, Colman College.

- X moves first, then the players alternate. The screen always shows whose turn it is.
- When the game ends it shows "X wins", "O wins" or "Draw", and a **Play again** button.
- Rotating the phone mid-game keeps the board, the turn and the result.

## Demo video

TODO: add the link to the 1-3 minute screen recording.

## Run

**Android Studio:** File → Open the project folder, wait for the Gradle sync, choose an emulator or device (Android 7.0 / API 24 or newer), then press Run.

**Terminal**, with an emulator or device connected:

```
./gradlew installDebug
```

Then open **Tic Tac Toe** on the device.

## Test

```
./gradlew test
```

## Code

| File | What it does |
| --- | --- |
| `game/Game.kt` | Win and draw rules in plain Kotlin |
| `ui/GameViewModel.kt` | Holds the game state and handles events |
| `ui/GameScreen.kt` | The Compose UI |
| `MainActivity.kt` | Starts the app and shows the game screen |

State goes down from the ViewModel to the UI, and events go back up through `onEvent`.
