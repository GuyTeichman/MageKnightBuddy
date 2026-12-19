# GitHub-centric development workflow

This project tracks work as GitHub issues and merges into `main` exclusively through pull requests. `main` is branch-protected: direct pushes are blocked, and PRs must pass CI before they're mergeable.

## The loop

1. Work starts from a GitHub issue (bug or feature request) filed at [GuyTeichman/MageKnightBuddy](https://github.com/GuyTeichman/MageKnightBuddy).
2. The author points Claude Code at a specific issue number for context.
3. Claude creates a branch named `issue-<number>-<slug>` (e.g. `issue-42-fix-fame-rounding`), implements the change, and commits.
4. Claude pushes the branch and opens a PR whose description includes `Closes #<number>`, so the issue auto-closes when the PR merges. If the change touches Compose UI (a new/changed screen or visible component), the PR includes 1-3 screenshots of the relevant feature — skip this for changes with no visual surface (domain logic, docs, CI config). See "Attaching screenshots to a PR" below for how, since `gh` CLI can't upload attachments directly.
5. Immediately after opening the PR, Claude runs `/code-review` against it in a clean-context subagent, steered toward correctness, YAGNI, and security rather than the skill's default simplification/efficiency lens. Findings are reported back in the conversation for the author to read before their own review — nothing is posted to GitHub. This is a pre-review pass for the author, not a substitute for their review.
6. CI (`.github/workflows/ci.yml`) runs two required checks on the PR: `test` (`./gradlew test`) and `build` (`./gradlew build`, gated behind `test` passing).
7. Once both checks are green, the PR is merged into `main`, closing the linked issue.

## Standing authorization

Pushing branches and opening PRs are normally actions Claude confirms before taking. For *this specific flow* — implementing a change for an issue the author explicitly pointed Claude at — that confirmation is pre-authorized here: Claude pushes the branch and runs `gh pr create` without asking each time. This does not extend to force-pushes, merging the PR itself, or any action outside this loop.

## Attaching screenshots to a PR

`gh` CLI has no flag or API call to upload a local image as a PR/issue attachment — `gh pr comment`/`gh pr create` only take markdown text, and GitHub's drag-and-drop image upload isn't part of the public REST/GraphQL API. Markdown image syntax needs an already-hosted URL, so the working pattern is:

1. Check out the `assets` branch (an orphan branch with no shared history with `main` — see its `README.md`), add the image(s) under `.github/pr-assets/issue-<N>/`, commit, and `git push origin assets`.
2. Get that commit's SHA (`git rev-parse HEAD`).
3. Reference each image in a PR body or comment as `https://raw.githubusercontent.com/GuyTeichman/MageKnightBuddy/<commit-sha>/.github/pr-assets/issue-<N>/<file>.png` — pin to the commit SHA, not the branch name, so the link keeps resolving even after later commits add more images.
4. Note in the comment that the images are hosted from the `assets` branch and aren't part of the PR's own diff, so a reviewer isn't confused about where the file came from.

Never merge `assets` into `main` — it's asset storage only, not app code.

## Required CI checks

Branch protection on `main` requires the `test` and `build` jobs defined in `.github/workflows/ci.yml` to pass before a PR can merge. Both must be added as required status checks in the repo's branch protection settings (GitHub only offers a check for selection after it has run at least once, or it can be typed in manually).

Both jobs (and `publish.yml`) cache `~/.m2/repository/org/robolectric` with `actions/cache`. Robolectric downloads its Android framework jars from Maven Central while the tests run, and that download failing on the runner used to fail unrelated tests at random (issue #407). If a `MavenArtifactFetcher` error still shows up on a run with a cold cache, re-run the failed job.

## Testing procedures

Most logic here is covered by JVM unit tests (`./gradlew test`), but those tests run *inside* the JVM and never cross the boundaries where the Android framework serializes app state. Bugs that only exist at those boundaries pass every ordinary test and only surface on a real device. Issue #212 was exactly this: the app crashed every time the Dummy Player screen was backgrounded, because `VolkareSetupViewModel` stored a `Scenario` (`data object`, not `Parcelable`/`Serializable`) in its `SavedStateHandle` — and every test used a plain in-memory `SavedStateHandle()` that holds any object without ever parceling it. The following procedures exist to close that class of gap.

### Saved-state must be parcelable — test it through a real Parcel

Any value put into a `SavedStateHandle` (`saveable(...)`) or a `rememberSaveable { mutableStateOf(...) }` must be Parcelable-safe: a primitive, `String`, enum, or a `Parcelable`/`Serializable` type. **A Kotlin `data object` is none of these** — storing one (e.g. a `Scenario` or any sealed-interface singleton) crashes with `IllegalArgumentException: Parcel: unknown type for value <X>` the moment Android parcels saved state on background. The fix pattern is to store a stable primitive proxy and re-derive the object: store `scenarioId: String` and read `Scenario.fromId(id)` (see `ScoreCalculatorViewModel`).

When you add or change a `saveable`-backed field on any ViewModel, add (or extend) a Robolectric round-trip test next to it — see the `*SavedStateTest.kt` files and the shared `testsupport/parcelRoundTrip(handle)` helper, which pushes the handle's saved state through an actual `Parcel` exactly the way `onSaveInstanceState` does. A plain-JVM `SavedStateHandle()` assertion will *not* catch a non-parcelable value; only the real Parcel round-trip will. (The Room persistence boundary is already covered analogously — DAO tests run against a real SQLite database via `BundledSQLiteDriver`, see ADR-0003 — so serialization there is genuinely exercised, not faked.)

### Room schema changes: always a Migration, never a wipe

Releases have shipped, so users have saved sessions and scoring history on their phones. From schema version 15 onward (issue #417) a schema change must keep that data: Room's destructive fallback now only applies to the pre-15 versions that never had migrations, and to downgrades. To change the schema (add a column, a table, ...):

1. Change the entity and bump `DATABASE_VERSION` in `data/.../Database.kt` by one.
2. Write a `Migration` from the old version to the new one and add it to `ALL_MIGRATIONS` in the same file.
3. Build once and commit the new `data/schemas/<database class>/<version>.json` that Room writes next to the older ones. Never edit or delete an older schema file: it is the record of what shipped devices have.
4. In `DatabaseMigrationsTest`, add a test that builds the old version with `MigrationTestHelper`, inserts rows with plain SQL, runs the Migration and checks the rows survived.

Forgetting step 2 fails `DatabaseMigrationsTest` (and the app would throw on upgrade instead of wiping); forgetting step 3 fails CI's "Check Room schema files are committed" step. A change only to the JSON stored inside a column (e.g. `ScoringInputDto`) needs none of this when it is additive (a new field with a default); a renamed, removed or retyped field needs a version bump and a Migration that rewrites the stored JSON.

### Manual pre-release lifecycle smoke test

Before publishing a build (tagging `v*.*.*`), run one manual pass that forces Android's process-death/restore path, since that's where saved-state bugs hide. On the device or emulator, enable **Settings → Developer options → "Don't keep activities"** (or `adb shell settings put global always_finish_activities 1`) — this destroys and recreates the top activity on every background, turning intermittent process-death bugs into deterministic ones. Then, for **each tab and any screen with entered state**: put some state in, press Home, and return to the app. A crash or lost/garbled state on return is a saved-state bug. Turn the setting back off when done (`... always_finish_activities 0`). If a crash reproduces, `adb logcat` will show the fatal stack trace to pin the offending state.

## Publishing a build

Pushing a version tag matching `v*.*.*` (e.g. `v0.1.0`) triggers `.github/workflows/publish.yml`, which runs the unit tests, builds the **debug** APK, signs it with the project's fixed signing key (see "Signing key" below), and attaches it to a GitHub Release created for that tag. This is separate from `ci.yml`'s per-PR checks and isn't required for merging.

**Pre-releases are marked automatically.** If the tag contains a hyphen (`v1.3.0-alpha`, `-beta`, `-rc1`, ...), `publish.yml` passes `--prerelease` to `gh release create`, so the release is marked as a pre-release and never becomes "Latest". A plain `vX.Y.Z` tag makes a normal release. (Before this, v1.1.0-alpha, v1.1.0-beta and v1.2.0-beta were marked by hand.)

One step the workflow does not do for you: **bump the version first.** Before tagging, raise `versionCode` (by 1) and set `versionName` to match the tag (without the `v`) in `app/build.gradle.kts`, and merge that through a PR like any other change. Android refuses to install an APK over one with a higher `versionCode`, and `versionName` is what Android's app-info screen shows.

### Signing key

Android installs an update over an existing app only if both were signed with the same key. A plain debug build is signed with a throwaway key that every machine and every CI run generates for itself, which is why the v1.1.0-beta and v1.2.0-beta APKs could not be installed over each other without uninstalling first (and uninstalling deletes the app's data). So releases are signed with one permanent key.

The key is never committed. `app/build.gradle.kts` reads four values, from environment variables first and otherwise from a git-ignored `keystore.properties` in the repo root:

| Name | Meaning |
|---|---|
| `MKB_KEYSTORE_FILE` | path to the `.jks` keystore file |
| `MKB_KEYSTORE_PASSWORD` | the keystore's password |
| `MKB_KEY_ALIAS` | the key's name inside the keystore |
| `MKB_KEY_PASSWORD` | the key's password |

When they are missing the build falls back to the ordinary debug key, so a fresh clone still builds; `publish.yml` prints a warning in that case.

One-time setup:

1. Create the keystore (outside the repo): `keytool -genkeypair -v -keystore mageknightbuddy-release.jks -alias mageknightbuddy -keyalg RSA -keysize 4096 -validity 10000`
2. Add four repository secrets (GitHub → Settings → Secrets and variables → Actions): `MKB_KEYSTORE_BASE64` (the file, base64-encoded: `base64 -w0 mageknightbuddy-release.jks`), `MKB_KEYSTORE_PASSWORD`, `MKB_KEY_ALIAS`, `MKB_KEY_PASSWORD`.
3. For local builds that should install over a released APK, create `keystore.properties` in the repo root with the four `MKB_*` lines (`MKB_KEYSTORE_FILE` pointing at the file).
4. Back the keystore file and its passwords up somewhere that is not this machine and not this repo. GitHub secrets cannot be read back, so they are not a backup. If the key is lost, the next release cannot update existing installs.

To check which key signed an APK: `apksigner verify --print-certs app-debug.apk` (in the Android SDK's `build-tools`).
