# PLAN_WORK — A1 Tic Tac Toe

Work plan built from `a1-llms.txt` (the brief), `SPEC.md`, `CLAUDE.md` and lectures 1–7 (the course `llms.txt` files).
If anything here conflicts with the brief, the brief wins.

Grading: app works (60) · code written the way taught in class (25) · SPEC/CLAUDE/REVIEW_LOG (15).
**Both partners must be able to explain every line without the agent** (otherwise max 50), including the parts the other partner built.

Lecture references are written like **[L7 s20]** = Lecture 7, slide 20.

---

## 👋 Handoff: where we are, and what you do next

**Phases 0–3 are done** (by Or). **You continue from Phase 4 to the end (Phase 7).**

| Phase | What | Status | Commit |
|---|---|---|---|
| 0 | Repo, `SPEC.md`, `CLAUDE.md`, `.gitignore` | ✅ done | `dafc1f3`, `8e8a571`, `da72912` |
| 1 | Android project (Empty Activity) + ViewModel libraries | ✅ done | `5ff79b6` |
| 2 | Game rules in plain Kotlin + 13 tests | ✅ done | `6a305b0` |
| 3 | `GameViewModel` (UDF) + 8 tests | ✅ done | `aa14084` |
| 4 | **Compose UI: the game screen** | ⏭️ **you start here** | |
| 5 | Verify on the emulator (incl. rotation) | ⬜ | |
| 6 | `REVIEW_LOG.md`, screen recording, `README.md` | ⬜ | |
| 7 | Tag `a1`, submit on Moodle, AI declaration form | ⬜ | |

**Right now the app still shows "Hello Android!"**. The game logic and state work and are tested, but there is no game screen yet. That screen is Phase 4.

### Before you start (first time on your computer)
1. Install Android Studio from https://developer.android.com/studio (Standard setup).
2. Clone the repo: `git clone https://github.com/OrChen555/A1-Tic-Tac-Toe.git`, then **File → Open** the folder in Android Studio. Studio creates `local.properties` by itself. It is in `.gitignore`, so never commit it.
3. Create an emulator: **Device Manager → + → a Pixel phone**.
4. Press **Run ▶**. You should see "Hello Android!".
5. Check the tests: right-click `app/src/test/java/com/orchen/tictactoe` → **Run 'Tests in …'**. You should see **21 passing**. From a terminal: `./gradlew test`.
6. **Read these files first, in this order** (you must be able to explain them):
   `SPEC.md` → `CLAUDE.md` → `game/Game.kt` → `ui/GameViewModel.kt` → the two test files.

**If you run into these, here are the fixes:**
- *"Device is offline" / "Installation failed"* → the emulator was still booting. Wait for the home screen, then Run again. If it keeps happening, check for an old `adb.exe` in `C:\Windows`: it can clash with Studio's adb. Renaming it to `adb.exe.old` (admin PowerShell) fixes it.
- *Red underlines everywhere after editing Gradle files, but the build passes* → Studio's index is stale. **Ctrl+Shift+O** (Sync Project with Gradle Files) fixes it.
- *Emulator very slow ("System UI isn't responding")* → click **Wait**, close heavy programs, or create a lighter emulator (API 35/36).

### What is already built (so you can use it)
```
app/src/main/java/com/orchen/tictactoe/
  MainActivity.kt          template: still shows Greeting("Android")  → you replace it in Phase 4
  game/Game.kt             Player (X, O, next()), GameResult (Playing / Win(player) / Draw),
                           winnerOf(board), resultOf(board). Plain Kotlin, no Android imports.
  ui/GameViewModel.kt      GameUiState(board, currentPlayer, result)
                           GameEvent: CellClicked(index), PlayAgain
                           GameViewModel: private _uiState, read-only uiState: StateFlow, onEvent(event)
  ui/theme/                template theme: TicTacToeTheme
app/src/test/java/com/orchen/tictactoe/
  game/GameTest.kt         13 tests: all 8 winning lines, draw, playing, next()
  ui/GameViewModelTest.kt  8 tests: start, turns, filled cell ignored, win, no moves after win, draw, play again
gradle/libs.versions.toml  lifecycle = 2.11.1 (viewmodel-compose, runtime-compose); versions only here
```
- The board is a `List<Player?>` of 9 cells, numbered `0 1 2 / 3 4 5 / 6 7 8`. `null` means empty.
- **The ViewModel already enforces the rules.** It ignores taps on filled cells and taps after the game ended. The UI does **not** need to check that: it just sends `GameEvent.CellClicked(index)`.

### How the pieces connect (UDF, Lecture 7)
```
GameRoute  ──gets──▶  GameViewModel  ──uses──▶  game/Game.kt (plain Kotlin rules)
   │ collectAsStateWithLifecycle()
   ▼
GameScreen(state, onEvent)   ← stateless; never sees the ViewModel
   ├─ StatusText
   ├─ Board → Cell × 9
   └─ PlayAgainButton
```
State goes **down** (`GameUiState`), taps go **up** (`onEvent(GameEvent…)`).

### Decisions already made (don't change them without talking to Or)
- **ViewModel + UDF** [L7]: one `uiState` out, one `onEvent` in. The lecturer confirmed by email that a ViewModel is allowed for A1 (taught in L7, not required).
- **No repository / DI / SavedStateHandle**: one screen, no shared data [L7 s48]. Process death is out of scope (`SPEC.md`).
- **Only allowed extra libraries:** `lifecycle-viewmodel-compose`, `lifecycle-runtime-compose`.
- **Commit on `main`**, one commit per phase. **Don't create the `a1` tag until Phase 7.**

---

## How we work with the agent (the course method)
- **Prompt ladder** [L1 s37]: PLAN (plan mode, Shift+Tab, no code) → BUILD one requirement, then `./gradlew assembleDebug` → ITERATE → EXPLAIN ("list every file you changed and why; flag anything not in SPEC.md").
- **Build · Run · Explain** [L1 s41]: build it yourself, cold start, tap everything, **rotate**, press Home and come back, then explain each file out loud with no agent.
- **Every mistake you catch** → one `REVIEW_LOG.md` entry + one rule in `CLAUDE.md` [L1 s33]. **Write it down the moment it happens.**
- Before each phase, start Claude Code in the repo folder (`claude`). It reads `CLAUDE.md` automatically.

---

## ✅ Phase 0 — Repo setup (done)
`a1-llms.txt`, `SPEC.md` (committed before any code), `CLAUDE.md` with checkable rules (stack, commands, UDF architecture, ViewModel/UI/Kotlin rules, never-list), `.gitignore`. Public repo on GitHub.

## ✅ Phase 1 — Android project (done)
Empty Activity template, package `com.orchen.tictactoe`, min SDK 24. `lifecycle-viewmodel-compose` and `lifecycle-runtime-compose` added through the version catalog (one shared `lifecycle` version). "Hello Android!" runs on the emulator.

## ✅ Phase 2 — Game rules + tests (done)
`game/Game.kt` and `GameTest.kt` (13 tests, all 8 winning lines). Template example tests deleted.

## ✅ Phase 3 — GameViewModel + tests (done)
`ui/GameViewModel.kt` in the L7 shape [L7 s19–20] and `GameViewModelTest.kt` (8 tests). 21 tests pass.

---

## ⏭️ Phase 4 — Compose UI, Material 3 (YOU START HERE) [L4 s11, s17, s23; L5 s35; L7 s29]

**Agent prompt, step 1 (plan mode, Shift+Tab):**
> Read SPEC.md, CLAUDE.md and PLAN_WORK.md Phase 4. Plan the game screen in ui/GameScreen.kt and the changes to MainActivity.kt and strings.xml. Don't write code yet.

Check its plan against the list below, push back on anything different, **then** let it build.

### 4.1 `app/src/main/res/values/strings.xml`: all text here (no text in Kotlin)
| Name | Text | Used for |
|---|---|---|
| `turn` | `Turn: %1$s` | "Turn: X" |
| `wins` | `%1$s wins` | "X wins" / "O wins" |
| `draw` | `Draw` | |
| `play_again` | `Play again` | the button |

### 4.2 New file `app/src/main/java/com/orchen/tictactoe/ui/GameScreen.kt`
| Composable | What it must do |
|---|---|
| `GameRoute(modifier, viewModel: GameViewModel = viewModel())` | **The only composable that knows the ViewModel.** `val state by viewModel.uiState.collectAsStateWithLifecycle()` → `GameScreen(state = state, onEvent = viewModel::onEvent, modifier = modifier)` |
| `GameScreen(state, onEvent, modifier)` | **Stateless, no logic.** Centered `Column`: `StatusText`, `Board`, and `PlayAgainButton` **only when `state.result != GameResult.Playing`**. Add `verticalScroll(rememberScrollState())` so nothing is cut off in landscape. |
| `StatusText(result, currentPlayer, modifier)` | `when (result)` with no `else`: Playing → `stringResource(R.string.turn, currentPlayer.name)`, Win → `stringResource(R.string.wins, result.player.name)`, Draw → `stringResource(R.string.draw)`. Style `MaterialTheme.typography.headlineMedium`. |
| `Board(board, onCellClick, modifier)` | `Column` of 3 `Row`s of 3 `Cell`s; cell number = `row * 3 + column`. `onCellClick(index)` |
| `Cell(mark, onClick, modifier)` | M3 `Card(onClick = onClick)`, square **80.dp** (touch target ≥ 48 dp), shows `mark?.name ?: ""` centered. Colours from `MaterialTheme.colorScheme`. |
| `PlayAgainButton(onClick, modifier)` | M3 `Button` with `stringResource(R.string.play_again)` |

Rules to check in the agent's code (from `CLAUDE.md`):
- [ ] `modifier: Modifier = Modifier` is the **first optional parameter** of every composable
- [ ] Only `androidx.compose.material3` imports (no `androidx.compose.material.`)
- [ ] `collectAsStateWithLifecycle()`, **not** `collectAsState()`
- [ ] `GameScreen` and below never receive the ViewModel: only values and lambdas
- [ ] No game state in `remember { }` / `mutableStateOf` in the UI
- [ ] No hard-coded strings or colours
- [ ] The UI does **not** re-check "is the cell filled / is the game over"; the ViewModel does that
- [ ] `@Preview`s of `GameScreen` with fake `GameUiState`s: empty, mid-game, X wins, Draw; one light and one dark (`uiMode = Configuration.UI_MODE_NIGHT_YES`), wrapped in `TicTacToeTheme`

### 4.3 `MainActivity.kt`
- [ ] Replace `Greeting(name = "Android", modifier = Modifier.padding(innerPadding))` with `GameRoute(modifier = Modifier.padding(innerPadding))`
- [ ] Delete `Greeting` and `GreetingPreview`
- [ ] Keep `enableEdgeToEdge()`, `TicTacToeTheme` and `Scaffold`

### 4.4 Check and commit
- [ ] `./gradlew test` → 21 pass · `./gradlew assembleDebug` passes
- [ ] EXPLAIN prompt: "List every file you changed and why; flag anything not in SPEC.md"
- [ ] **Commit:** `Add game UI`

## Phase 5 — Verify (Build · Run · Explain) [L1 s41]
On the emulator (rotate with the ⟳ buttons in the Running Devices toolbar):
- [ ] X goes first, turns alternate, the status shows "Turn: X" / "Turn: O"
- [ ] Tap on a filled cell → nothing happens
- [ ] A row win, a column win and a diagonal win → "X wins" / "O wins"; full board → "Draw"
- [ ] After a win, tapping empty cells does nothing; **Play again** appears
- [ ] Play again → empty board, "Turn: X"
- [ ] **Rotate mid-game** → board and turn unchanged ← the brief requires this
- [ ] **Rotate after a win** → result and Play again still there
- [ ] Landscape: the whole board is reachable (scroll if needed)
- [ ] Dark mode (emulator Settings → Display) looks right
- [ ] Read `GameViewModel.kt` in the L7 order: constructor → public members → imports → bodies [L7 s20]
- [ ] Fix anything broken; log every agent mistake in `REVIEW_LOG.md`; **commit** fixes

## Phase 6 — Docs
- [ ] **`REVIEW_LOG.md`** already exists with entry 1. Add yours below it, numbered from 2. Brief: ≥ 3 entries; **L1 s33 says A1 asks for ≥ 4** → at least 4 in total, in the course format:
  ```
  ## 1 · <short title>
  Generated: <what the agent wrote>
  Why wrong: <which rule/spec line it breaks>
  Found by:  <how we noticed: build, rotation test, review question…>
  Fix:       <what we changed>
  Rule:      <the line we added to CLAUDE.md>
  ```
  Each entry must be something **the agent** got wrong. Write it down the moment you catch it.
- [ ] Record a **1–3 min** screen video: a win, a draw, a tap on a filled cell, **rotate mid-game**, Play again. Upload it (unlisted YouTube / Google Drive, "anyone with the link").
- [ ] Create **`README.md`**: what the app is, how to run it (open in Android Studio → Run, or `./gradlew installDebug`), how to run the tests (`./gradlew test`), and a **link** to the video (not the video file).
- [ ] **Commit:** `Add README and REVIEW_LOG`

## Phase 7 — Submit
- [ ] `./gradlew clean assembleDebug` passes and `./gradlew test` passes
- [ ] No secrets in git: `git ls-files` shows no `local.properties`, `google-services.json` or `*.jks`/`*.keystore`
- [ ] Repo is **public** on GitHub
- [ ] Both partners walk through every file out loud, without the agent [L1 s42]
- [ ] Tag the final commit, then push:
  ```
  git tag a1
  git push origin main --tags
  ```
- [ ] Submit the **repo link** on Colman Moodle (no GitHub invites)
- [ ] Fill in the course **AI declaration form**
- [ ] Deadline: Thursday 23:59, last week of the semester (−10 per late day)

---

## Final file layout (target)
```
app/src/main/java/com/orchen/tictactoe/
  MainActivity.kt                 ✅ exists (Phase 4 changes it)
  game/Game.kt                    ✅ done
  ui/GameViewModel.kt             ✅ done
  ui/GameScreen.kt                ⬜ Phase 4
  ui/theme/                       ✅ template
app/src/main/res/values/strings.xml   ⬜ Phase 4 adds 4 strings
app/src/test/java/com/orchen/tictactoe/game/GameTest.kt        ✅ done
app/src/test/java/com/orchen/tictactoe/ui/GameViewModelTest.kt ✅ done
gradle/libs.versions.toml         ✅ done
SPEC.md ✅  CLAUDE.md ✅  PLAN_WORK.md ✅  REVIEW_LOG.md 🟡 (entry 1 in)  README.md ⬜
```
