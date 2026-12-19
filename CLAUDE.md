# MageKnightBuddy

Android companion app for the *Mage Knight* board game: a solo score calculator, a Dummy Player/Volkare/Proxy Player turn tracker, an Enemy Picker that replaces the physical token piles, and a Sites reference tab — see `docs/design/architecture.md` for the current tab roadmap and what's still deferred. Personal project for the author's own Android phone — native Kotlin + Jetpack Compose, possible iOS port later (see ADR-0001).

## Where things live

- `CONTEXT.md` — index into the domain glossary, split by domain area into `docs/context-scoring.md`, `docs/context-dummy-player.md`, `docs/context-enemy-picker.md`, and `docs/context-sites.md`. Check the relevant one before introducing a new domain term, and update it the moment a term gets resolved or sharpened — don't let it drift out of sync with the code.
- `docs/design/architecture.md` — module layout, tab roadmap, Score Calculator flow, and what's explicitly out of scope right now.
- `docs/design/workflow.md` — the GitHub issue → branch → PR → CI → merge loop, including the standing authorization for Claude to push branches and open PRs when pointed at a specific issue. **Every PR that touches Compose UI must include 1-3 screenshots** (skip only for changes with no visual surface — domain logic, docs, CI config); since `gh` can't upload attachments directly, this goes through the `assets` branch — see "Attaching screenshots to a PR" in that doc for the exact steps. This is easy to silently skip because it's a step inside a referenced doc, not this file — treat forgetting it as a workflow bug, not a one-off miss.
- `docs/adr/` — architecture decision records. Only hard-to-reverse, non-obvious, real-trade-off decisions get one (see `docs/adr/0001-*.md` for the template in use).
- `docs/rules/` — rules extracted from the official rulebooks (scoring formulas, Dummy/Volkare/Proxy Player mechanics, etc.), with page citations back to the source. The rulebook PDFs are copyrighted and are deliberately not kept in this repo (issue #182), so these docs restate the rules in their own words and are the ground truth; if a rule looks wrong *or ambiguous* here, verify against your own copy of the rulebook (or the physical components) and fix the doc — don't silently code around it, and don't resolve the ambiguity only in your head while leaving the doc as-is. When extracting a rule, check whether its wording leans on a convention defined elsewhere in the rulebook (e.g. "shuffle the deck" assuming the reader already knows a general step from an earlier page) and spell that convention out in the doc rather than leaving it implicit — an implicit cross-reference is exactly how `docs/rules/dummy-player.md`'s "the deck is then reshuffled" got misread as "just the undrawn cards" instead of "deck + discard pile combined," which was never caught because the doc, the implementation, and the tests all shared that same narrow reading.
- `domain/` — pure Kotlin, zero Android dependencies. Keep it that way. This is the module that would move to Kotlin Multiplatform if iOS ever happens — any Android import here defeats the point.
- `data/` — persistence (Room), depends on `domain`.
- `app/` — Compose UI, depends on `domain` and `data`.

## Development approach

- **Test-driven development for anything with real logic** — scoring formulas, session state, persistence. Write a failing test first, then implement. Use the `tdd` skill for this. Pure Compose UI scaffolding (screens with no logic yet) doesn't need this rigor.
- **TDD only catches a mismatch between the test and the implementation — it cannot catch a misunderstanding they both share**, which happens whenever the test and the code are written from the same narrow reading of a spec/issue. Two concrete habits that guard against this:
  - For a state-mutating method, build its test's starting state by calling the class's *own prior methods* (e.g. `playTurn()` enough times to get a realistic discard pile) rather than hand-constructing a convenient state via a factory/`start(...)` override that happens to leave some field empty or default. A shortcut precondition silently avoids exercising whatever that method does with that field.
  - Assert on every field the method's own doc comment says it changes, not just the one the test's name is about. If a doc comment doesn't already say what the method does to *each* field it touches, write that down first — an unstated field is the one most likely to be wrong.
  - This is exactly how `DummyPlayerSession.endRound()` shuffled the deck without ever merging the discard pile back into it: every test for `endRound` built its session via `start(deckOrder = ...)` directly, so the discard pile was empty in all of them, and the method's own doc comment (at the time) never stated what should happen to `discardPile`.
  - For a round-trip test (serialize then deserialize, or any encode/decode pair), don't assert only `assertEquals(original, roundTripped)`. That's self-referential — `original` is whatever the domain method actually produced, bug or not, so the assertion can only ever confirm "the round-trip preserved whatever the code produced," never "the code produced the right thing." Add explicit, independently-derived expected values (reasoned out by hand from the rules doc, not read off the code's own output) alongside the round-trip check.
  - This is exactly why `DummyPlayerSessionMapperTest`'s round-trip tests never caught `endRound()`'s discard-pile bug (issue #148) for its entire life: `assertEquals(session, roundTripped)` was true for the buggy output just as it would've been for correct output — the test could never have told the difference (issue #150).
- Domain logic must be testable without an emulator — that's the reason it's isolated in a pure Kotlin module. If a `domain` class needs an Android SDK type to test, it belongs in the wrong module.
- **No destructive Room migrations.** Releases have shipped, so from schema version 15 onward every schema change needs a real `Migration`, a committed schema JSON in `data/schemas/`, and a migration test; never widen the destructive fallback to cover it. See "Room schema changes" in `docs/design/workflow.md`.
- Stay in scope: scope grows as scenarios/tabs get built — see `docs/design/architecture.md`'s tab roadmap for what's implemented and its "Explicitly out of scope for now" section for what's deliberately deferred (currently most of Settings — a minimal Backup & Restore/Reset/About/Credits screen exists, but expansion toggles and help-citation visibility don't — plus Global Scoreboard, live in-game tracking, and a few smaller items). Don't build out anything on that deferred list unless explicitly asked.
- Before calling any rule-derived logic done — scoring formulas, Dummy/Volkare/Proxy Player mechanics, anything else with a `docs/rules/*.md` counterpart — cross-check it against that doc rather than trusting memory of the rulebook or of an issue's paraphrase of it.
- `main` is branch-protected: work happens on a branch, merges via PR, and requires the `test` and `build` CI checks (`.github/workflows/ci.yml`) to pass. See `docs/design/workflow.md` for the full issue → PR → merge loop.

## Commenting standard

The default Claude Code behavior is "no comments unless the WHY is non-obvious." This project overrides that: the author is still building Kotlin fluency (understands rough structure, not always a function's purpose or an idiom's effect) and works on this in bursts with gaps between sessions, so comments earn their keep here more than usual.

- Every public class/object/function gets a short KDoc-style summary: what it is/does and why it exists. Keep it brief — a sentence or two, not a spec.
- Add inline comments narrating non-obvious steps inside function bodies, especially the first time a Kotlin or Compose idiom appears in a file that isn't self-evident to someone who reads code structurally but doesn't know Kotlin deeply (e.g. `copy()`, `associateWith`, sealed-interface dispatch via `when`, scope functions, `remember`/state hoisting/`LaunchedEffect`).
- Applies uniformly across `domain/`, `data/`, and `app/`.
- Forward-only for existing code: comment a file when you're already touching it for another reason, don't go out of your way otherwise.
- Test files: descriptive backtick-named test functions already document intent — no extra KDoc needed there.

History: code written before this standard was brought up to it by a one-off retroactive pass, one module at a time (`domain/` → `data/` → `app/`, issues #42–#50, all closed). New code follows the rules above from the start.

## Build

The repo ships a `Makefile` wrapping the day-to-day dev loop. Run `make help` to list targets; run `make doctor` first on any new machine — it reports the `make` version and shell health plus whether `JAVA_HOME`, `ANDROID_SDK`, and `AVD_NAME` were auto-detected correctly, and every other target depends on those being right. **New machine? See `docs/design/dev-setup.md` for the full setup checklist** (prerequisites, Windows PATH, troubleshooting).

`JAVA_HOME` and `ANDROID_SDK` are auto-detected per machine (JBR by scanning common Android Studio install paths; SDK from `local.properties`'s `sdk.dir` — the same value Gradle itself reads), so the Makefile needs no editing between machines. Override either by exporting the env var or passing it inline, e.g. `make build JAVA_HOME=...` or `make emulator AVD_NAME=Other_Avd`.

### Windows `make` gotcha

Two hard requirements on every Windows machine — prerequisites, not "already done" state, so don't assume a given machine has them (issue #185 was a machine with neither): `C:\Program Files\Git\usr\bin` (the real `sh.exe`, not the `Git\cmd` shim dir) must be ahead of any other MSYS-based toolchain (Anaconda, MSYS2, Cygwin, Strawberry Perl, ...) on the user `PATH`, and GNU Make must be ≥ 4.0 (GnuWin32's 3.81 has a broken `$(shell)` that makes the Makefile's auto-detection probes return empty intermittently; `make doctor` flags a `3.x` version as unsupported). Skipping either surfaces as a `CreateProcess` error or a `ClassNotFoundException: org.gradle.wrapper.GradleWrapperMain` that looks unrelated to PATH.

See `docs/design/dev-setup.md` for the full setup checklist and troubleshooting table, and the `Makefile`'s `GIT_BIN_DIR`/`GRADLE` comments (around line 55) for the exact mechanism (why `dirname "$(SHELL)"` instead of Make's `$(dir ...)`, the POSIX drive-letter conversion, etc.).
