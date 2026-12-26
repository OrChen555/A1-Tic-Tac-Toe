# CLAUDE.md — Project rules for the agent

This is a university assignment (A1 Tic Tac Toe). `a1-llms.txt` is the brief and `SPEC.md` is what we are building: read both before you write code. If anything here conflicts with the brief, the brief wins.

## Stack
- Kotlin, Android, **Jetpack Compose** with **Material 3** only. One module: `app`.
- Single Activity (`ComponentActivity` + `setContent`), created from Android Studio's Empty Activity template.
- Gradle Kotlin DSL. Versions only in `gradle/libs.versions.toml`, never in a module build file.
- Allowed extra libraries: `lifecycle-viewmodel-compose` and `lifecycle-runtime-compose`. Nothing else.

## Commands
- `./gradlew assembleDebug`: must pass after every change.
- `./gradlew test`: unit tests for the game rules and the ViewModel.

## Architecture (UDF, Lecture 7)
- `game/Game.kt`: win/draw rules in plain Kotlin, with no Android or Compose imports.
- `ui/GameViewModel.kt`: `GameUiState` (data class), `GameEvent` (sealed), `GameViewModel`.
- `ui/GameScreen.kt`: `GameRoute` (gets the ViewModel), then `GameScreen` and small stateless components.
- No repository, use cases or DI: A1 has one screen and no shared data, so those layers would add files without fixing anything.

## ViewModel rules
- Game state (board, current player, result) lives in `GameViewModel`, so it **survives rotation**. Never hold game state in `remember { }`.
- No `Context`, `View`, resource or Compose type in the ViewModel.
- Mutable state is private (`private val _uiState = MutableStateFlow(...)`). The UI gets a read-only `StateFlow<GameUiState>`.
- One `uiState` out, one `onEvent(event: GameEvent)` in. No other public members.
- The result is a field in `GameUiState`, not an event sent to the UI.

## UI rules
- Build all UI as `@Composable` functions using Material 3 (`androidx.compose.material3`).
- Only `GameRoute` knows the ViewModel. It collects with `collectAsStateWithLifecycle()`, never `collectAsState()`.
- `GameScreen` and the components below it are stateless: values and lambdas in, events out.
- `modifier: Modifier = Modifier` is the first optional parameter of every component.
- Colours and typography come from `MaterialTheme`, never hard-coded.
- Every user-facing string is in `res/values/strings.xml`, read with `stringResource`.
- Modifier order: size, then clickable, then padding. Touch targets are at least 48 dp.
- Small components, each with a `@Preview`.

## Kotlin rules
- No `!!`: handle the null or change the type.
- Models are data classes; states and events are sealed. Use `when` with no `else` on sealed types.
- State holds immutable values (`List`, not `MutableList`): replace, don't mutate.

## Must
- Show whose turn it is, the result when the game ends (X wins / O wins / Draw), and a **Play again** button.
- Keep the code simple and in the style taught in class.

## Never
- XML layouts, `View`-based UI, Fragments, AppCompat, View Binding.
- Material 2 (`androidx.compose.material`) components.
- Hard-coded versions or strings.
- Extra libraries (DI frameworks, navigation, databases, networking) unless we ask for them.
- Features outside `SPEC.md` (AI opponent, scores, online play, settings, sounds).
- Handling rotation by locking orientation or adding `android:configChanges` to the manifest.
- Committing secrets (`google-services.json`, keys, `local.properties`).
- Committing, pushing or tagging unless we ask.

## Done means
- It builds, and you ran it (including a rotation mid-game).
- You listed every file you changed and why, and flagged anything not in `SPEC.md`.

## Working style
- Make small, focused changes, one requirement at a time, and explain what you changed and why: we must be able to explain every line.
- When unsure, ask. Do not guess.
