# PLAN_WORK — A1 Tic Tac Toe

Work plan built from `a1-llms.txt` (the brief), `SPEC.md`, `CLAUDE.md` and lectures 1–7 (the course `llms.txt` files).
If anything here conflicts with the brief, the brief wins.

Grading: app works (60) · code written the way taught in class (25) · SPEC/CLAUDE/REVIEW_LOG (15).
Both partners must be able to explain every line without the agent (otherwise max 50).

Lecture references are written like **[L7 s20]** = Lecture 7, slide 20.

---

## Architecture decision: a ViewModel, UDF style (Lecture 7)

- The game state lives in a **`GameViewModel`**. The lecturer confirmed by email that a ViewModel is allowed for A1 (taught in L7, not required).
- We use the **UDF rung** [L7 s13]: **one state comes out, one door leads in**.
- We skip Layers and Clean (no repository, no use cases, no DI). A1 has one screen and no shared data. "Skip the rung you do not need, and write down why" [L7 s48]: write that reason in `CLAUDE.md`.
- A ViewModel survives rotation, but **not** process death [L7 s18, s24]. The brief only asks for rotation, so we don't use `SavedStateHandle` (optional extra, see Phase 3).

```
GameRoute  ──gets──▶  GameViewModel  ──uses──▶  game/Game.kt (plain Kotlin rules)
   │ collectAsStateWithLifecycle()
   ▼
GameScreen(state, onEvent)   ← stateless; never sees the ViewModel
   ├─ StatusText
   ├─ Board → Cell × 9
   └─ PlayAgainButton
```

---

## How we work with the agent (the course method)
- **Prompt ladder** [L1 s37]: PLAN (plan mode, Shift+Tab, no code) → BUILD one requirement, then `./gradlew assembleDebug` → ITERATE → EXPLAIN ("list every file you changed and why; flag anything not in SPEC.md").
- **Build · Run · Explain** [L1 s41]: build it yourself, cold start, tap everything, **rotate**, press Home and come back, then explain each file out loud with no agent.
- **Read a ViewModel in this order** [L7 s20]: constructor → public members (one `uiState`, one `onEvent`) → imports (no Android/Compose) → bodies.
- **Every mistake you catch** → one `REVIEW_LOG.md` entry + one rule in `CLAUDE.md` [L1 s33].
- Commit after each phase.

---

## Phase 0 — Repo setup (mostly done)
- [x] `a1-llms.txt`, `SPEC.md` (before any code), `CLAUDE.md`, `.gitignore`
- [x] Update `CLAUDE.md` with rules someone can **check** (a rule, not a wish [L7 s56–57]):
  - Stack: versions only in `gradle/libs.versions.toml`, never in module files [L1 s16]
  - Commands: `./gradlew assembleDebug`, `./gradlew test` [L1 s12]
  - Architecture: UDF with one `GameViewModel`; no repository/use cases/DI, because A1 has one screen and no shared data [L7 s48]
  - ViewModel: no `Context`, `View`, resource or Compose type in it [L7 s61 A1]
  - Mutable state is private; the UI gets a read-only `StateFlow` [L7 s61 A2]
  - One `uiState` out, one `onEvent(event)` in [L7 s19–20]
  - The UI collects with `collectAsStateWithLifecycle()`, never `collectAsState()` [L7 s57 D]
  - `GameScreen` gets state and lambdas only and never sees the ViewModel [L7 s29]
  - Kotlin: no `!!`; models are data classes; states and events are sealed [L2 s40]
  - UI: Material 3 only; colours/type from `MaterialTheme`; strings in `res/values/strings.xml`; size → clickable → padding, targets ≥ 48 dp; small components with `@Preview` [L4 s40]
  - State holds immutable values (`List`, not `MutableList`): replace, don't mutate [L5 s55]
  - "Done means: it builds, you ran it, you listed every file you changed" · "When unsure, ask" [L1 s36]
- [x] `SPEC.md`: already says ViewModel. Add one line: "survives rotation; process death is out of scope"
- [ ] Create `REVIEW_LOG.md` (empty template) now, and fill it in while working
- [ ] Create a **public** GitHub repo, push `main`

## Phase 1 — Create the Android project (in Android Studio, not with the agent) [L1 s18, s37]
- [ ] File → New Project → **Empty Activity**, Kotlin, Kotlin DSL, version catalog, created in this folder
- [ ] Check: `MainActivity : ComponentActivity`, `enableEdgeToEdge()`, `setContent { Theme { … } }` [L1 s15]; no `res/layout/`, no AppCompat
- [ ] Add through the **version catalog** (no versions in `app/build.gradle.kts`):
  - `androidx.lifecycle:lifecycle-viewmodel-compose`: for `viewModel()`
  - `androidx.lifecycle:lifecycle-runtime-compose`: for `collectAsStateWithLifecycle()`
- [ ] `./gradlew assembleDebug` → run on the emulator → **commit** "Create Compose project"

## Phase 2 — Game rules in plain Kotlin + tests [L2 s11, s13, s39]
File `game/Game.kt` (no Android/Compose imports):
- [ ] `enum class Player { X, O }`
- [ ] `sealed interface GameResult { data object Playing; data class Win(val player: Player); data object Draw }`. Use `when` with no `else`
- [ ] Board = immutable `List<Player?>` of 9 cells
- [ ] Pure functions: `winnerOf(board)` (8 lines: 3 rows, 3 columns, 2 diagonals) and `resultOf(board)`
- [ ] `src/test/.../GameTest.kt`: row / column / diagonal win, draw, still playing → `./gradlew test`
- [ ] **Commit** "Add game rules and tests"

## Phase 3 — GameViewModel (UDF) [L7 s19–22, s25, s28]
Start in **plan mode**: "Read SPEC.md and CLAUDE.md. Plan GameViewModel: one GameUiState, one onEvent(event), a read-only StateFlow out. For each piece of state, say where it lives and how long. No code yet."

- [ ] `GameUiState` (data class, the **window**'s content):
  ```kotlin
  data class GameUiState(
      val board: List<Player?> = List(9) { null },
      val currentPlayer: Player = Player.X,
      val result: GameResult = GameResult.Playing,
  )
  ```
- [ ] `GameEvent` (sealed, the only things that can happen):
  ```kotlin
  sealed interface GameEvent {
      data class CellClicked(val index: Int) : GameEvent
      data object PlayAgain : GameEvent
  }
  ```
- [ ] `GameViewModel` with the course shape:
  ```kotlin
  class GameViewModel : ViewModel() {
      private val _uiState = MutableStateFlow(GameUiState())   // wheels: private
      val uiState: StateFlow<GameUiState> = _uiState.asStateFlow() // window: read-only

      fun onEvent(event: GameEvent) {                           // button: the only way in
          when (event) {
              is GameEvent.CellClicked -> play(event.index)
              GameEvent.PlayAgain -> _uiState.value = GameUiState()
          }
      }
      // play(): ignore a filled cell or a finished game; otherwise new board,
      // result = resultOf(board), switch player. Use _uiState.update { it.copy(...) }
  }
  ```
- [ ] No constructor parameters, so no factory or DI is needed (`viewModel()` creates it)
- [ ] No `Context`/Compose imports; no events sent *to* the UI. The result is a **field** in the state, not an event [L7 s25]
- [ ] `src/test/.../GameViewModelTest.kt` (plain JUnit, `GameViewModel()` directly) [L7 s35]:
  X moves first · players alternate · filled cell ignored · no moves after a win · win detected · draw detected · Play again resets
- [ ] *Optional extra (not required by the brief):* survive process death by keeping the board in `SavedStateHandle` [L7 s19–20]. Only do this if both partners can explain it.
- [ ] **Commit** "Add GameViewModel and tests"

## Phase 4 — Compose UI, Material 3 [L4 s11, s17, s23; L5 s35; L7 s29]
File `ui/GameScreen.kt`:
- [ ] `GameRoute(viewModel: GameViewModel = viewModel())`: the only composable that knows the ViewModel
  ```kotlin
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  GameScreen(state = state, onEvent = viewModel::onEvent)
  ```
- [ ] `GameScreen(state, onEvent, modifier)`: stateless, has no logic, draws `state.result` with `when`
- [ ] `StatusText(result, currentPlayer)` → "Turn: X" / "X wins" / "O wins" / "Draw" via `stringResource(R.string.turn, …)`
- [ ] `Board(board, onCellClick)` → 3 `Row`s in a `Column`
- [ ] `Cell(mark, onClick)` → M3 `Card`/`Surface` with `onClick`, square, ≥ 48 dp, colours from `MaterialTheme.colorScheme`
- [ ] `PlayAgainButton(onClick)` → M3 `Button`, shown only when the game ended
- [ ] Every component: `modifier: Modifier = Modifier` as the first optional parameter [L4 s11]
- [ ] `@Preview`s of `GameScreen` with fake states (empty, mid-game, X wins, draw; light + dark). Previews need no ViewModel, which is one reason the screen never sees it
- [ ] `MainActivity`: `setContent { Theme { Scaffold { GameRoute(Modifier.padding(it)) } } }`
- [ ] Imports only from `androidx.compose.material3`
- [ ] **Commit** "Add game UI"

## Phase 5 — Verify (Build · Run · Explain) [L1 s41]
- [ ] `./gradlew assembleDebug` and `./gradlew test` pass
- [ ] X first, players alternate, status shows the turn
- [ ] Tap a filled cell → nothing; tap after the game ended → nothing
- [ ] Row, column and diagonal wins → "X wins" / "O wins"; full board → "Draw"
- [ ] Play again resets, X starts
- [ ] **Rotate mid-game** and **rotate after a win** → nothing resets; the landscape layout fits
- [ ] Dark mode looks right
- [ ] Read `GameViewModel.kt` in the L7 order: constructor, public members, imports, bodies
- [ ] EXPLAIN prompt: "list every file you changed and why; flag anything not in SPEC.md"
- [ ] **Commit** fixes

## Phase 6 — Docs
- [ ] `REVIEW_LOG.md`: the brief says ≥ 3, L1 s33 says **A1 asks for ≥ 4**, so write at least 4, in the course format:
  ```
  ## 1 · <short title>
  Generated: <what the agent wrote>
  Why wrong: <which rule/spec line it breaks>
  Found by:  <how we noticed: build, rotation test, review question…>
  Fix:       <what we changed>
  Rule:      <the line we added to CLAUDE.md>
  ```
  Likely candidates:
  - state in `remember` (lost on rotation)
  - public `MutableStateFlow`
  - `collectAsState()` instead of `collectAsStateWithLifecycle()`
  - screen receives the ViewModel
  - Material 2 import
  - hard-coded version or string
  - `configChanges` in the manifest
  - missing diagonal
  - moves allowed after a win
  - an agent proposing a ViewModel before L7: we noticed and checked with the lecturer
- [ ] Record a 1–3 min screen video (a win, a draw, rotate mid-game, Play again) and upload it (unlisted YouTube / Drive)
- [ ] `README.md`: what it is, how to run it (Android Studio → Run, or `./gradlew installDebug`), and a **link** to the video
- [ ] **Commit** "Add README and REVIEW_LOG"

## Phase 7 — Submit
- [ ] `./gradlew clean assembleDebug` passes
- [ ] No secrets in git: `git ls-files` shows no `local.properties`, `google-services.json` or keystores
- [ ] Repo is **public**
- [ ] `git tag a1` on the submitted commit → `git push origin main --tags`
- [ ] Submit the repo link on Colman Moodle (no GitHub invites)
- [ ] Course AI declaration form
- [ ] Both partners explain every file out loud without the agent [L1 s42]
- [ ] Deadline: Thursday 23:59, last week of the semester (−10 per late day)

---

## Target file layout
```
app/src/main/java/<package>/
  MainActivity.kt
  game/Game.kt                    Player, GameResult, winnerOf, resultOf (plain Kotlin)
  ui/GameViewModel.kt             GameUiState, GameEvent, GameViewModel
  ui/GameScreen.kt                GameRoute, GameScreen, StatusText, Board, Cell, PlayAgainButton, previews
  ui/theme/                       from the template
app/src/main/res/values/strings.xml
app/src/test/java/<package>/GameTest.kt
app/src/test/java/<package>/GameViewModelTest.kt
gradle/libs.versions.toml
SPEC.md  CLAUDE.md  REVIEW_LOG.md  README.md  PLAN_WORK.md
```
