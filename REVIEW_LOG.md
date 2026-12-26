# REVIEW_LOG — A1 Tic Tac Toe

Things that were wrong in generated code, how we noticed, and how we fixed them.
One entry per real finding, in the course format (Lecture 1, slide 33).

## 1 · Outdated lifecycle version in the project template
- **Generated:** Android Studio's Empty Activity template set `lifecycleRuntimeKtx = "2.6.1"` in `gradle/libs.versions.toml`.
- **Why wrong:** the course rule is current stable versions, kept only in the version catalog. The current stable lifecycle version was 2.11.1, and the two ViewModel libraries we needed (`lifecycle-viewmodel-compose`, `lifecycle-runtime-compose`) should use the same version as `lifecycle-runtime-ktx`.
- **Found by:** checking Google's Maven repository for the latest lifecycle release before adding the ViewModel libraries in Phase 1.
- **Fix:** replaced it with one shared version, `lifecycle = "2.11.1"`, used by all three lifecycle libraries, so they can never drift apart.
- **Rule:** `CLAUDE.md`: "Versions only in `gradle/libs.versions.toml`, never in a module build file."
