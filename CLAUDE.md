# CLAUDE.md — Project rules for the agent

This is a university assignment (A1 Tic Tac Toe). `a1-llms.txt` is the brief and `SPEC.md` is what we are building. If anything here conflicts with the brief, the brief wins.

## Stack
- Kotlin, Android, **Jetpack Compose** with **Material 3** only.
- Single Activity (`ComponentActivity` + `setContent`).
- Gradle Kotlin DSL; must build with `./gradlew assembleDebug`.

## Must
- Build all UI as `@Composable` functions using Material 3 components (`androidx.compose.material3`).
- Keep game state (board, current player, result) in a `ViewModel` so it **survives rotation**. Never hold game state only in `remember { }` inside a composable.
- Keep win/draw logic in plain Kotlin (no Android or Compose imports) so it is easy to read and explain.
- Keep the code simple and in the style taught in class: small composables, state hoisting, UI reads state and sends events up.
- Show whose turn it is, the result when the game ends (X wins / O wins / Draw), and a **Play again** button.

## Must not
- **No XML layouts**, no `View`-based UI, no Fragments.
- No Material 2 (`androidx.compose.material`) components.
- No extra libraries (DI frameworks, navigation, databases, networking) unless we ask for them.
- No features outside `SPEC.md` (AI opponent, scores, online play, settings).
- Do not handle rotation by locking orientation or adding `android:configChanges` to the manifest.
- Do not commit secrets (`google-services.json`, keys, `local.properties`).
- Do not commit, push, or tag unless we ask.

## Working style
- Make small, focused changes and explain what you changed and why — we must be able to explain every line.
- When unsure about a requirement, ask instead of guessing.
