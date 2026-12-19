# Domain glossary — Scoring / Score Calculator

Terms for the Scoreboard tab, the Score Calculator wizard, and the Scoring Session model that backs both. See `CONTEXT.md` for the other three glossary slices (Dummy Player tab, Enemy Picker, Sites).

**Scenario**:
A named game setup, with its own map/tile configuration, end condition, and scoring rules, defined in the rulebook's Scenario Book (e.g. Solo Conquest, First Reconnaissance).
_Avoid_: Mission, mode

**Knight**:
The Hero character a player plays as (e.g. Tovak, Arythea, Wolfhawk). Recorded on every Scoring Session for history/statistics, and consumed directly by some scenarios' scoring rules (e.g. Solo Conquest Challenge, the Apocalypse Dragon expansion's knight-specific variant of Solo Conquest - see `docs/rules/solo-conquest-challenge.md`).
_Avoid_: Hero, character, player

**Scoring Session**:
One completed solo play-through of a Scenario by a given Knight, entered into the Score Calculator after the game ends. Holds the raw tallies the player enters (Fame, Spells in deck, Artifacts, etc.), an optional Player name, the computed total, and the computed Outcome. Persisted so it can be shown later on the Scoreboard.
_Avoid_: Game, run, playthrough

**Player**:
The optional free-text name of whoever physically played a Scoring Session, entered once per session on the Setup step. Exists so multiple people's histories can eventually be told apart and compared on the Scoreboard. Distinct from Knight: Knight is the in-game Hero character, Player is the real person — the same Player may play different Knights across sessions, and different Players may play the same Knight.
_Avoid_: User, name (ambiguous with Knight's display name)

**Scoreboard**:
The tab and screen listing every Scoring Session saved on this device, as a list of full-width art cards (scenario art, Knight avatar, score, Won/Lost pill; issue #286), most recent first. Tapping a row opens that session's full category breakdown. Distinct from **Global Scoreboard** (stub, below).
_Avoid_: History, leaderboard (leaderboard is reserved for the future Global Scoreboard)

**Global Scoreboard** (stub):
A hypothetical future online leaderboard comparing scores across players/devices, distinct from the (device-local) Scoreboard above. Not designed in any concrete way — a "maybe far future" idea, deferred indefinitely.

**Outcome**:
Whether a Scoring Session was Won or Lost. Always **derived** from the same raw tallies already entered for scoring, per the Scenario's own victory condition (e.g. Solo Conquest: all cities conquered; Volkare's Return: Volkare defeated) — never a separate manual input. Computed once and stored on the Scoring Session so history/stats can filter by it directly.
_Avoid_: Result, victory (Outcome is the stored Won/Lost value; "victory condition" is the rule that computes it)

**Standard Achievements Scoring**:
The fixed six scoring categories used by every scenario except For the Council (which has no Fame or Standard Achievements at all): Greatest Knowledge, Greatest Leader, Greatest Adventurer, Greatest Loot, Greatest Conqueror, Greatest Beating. Each has its own point formula based on deck/inventory/unit contents. Matches the rulebook's own "STANDARD ACHIEVEMENTS SCORING" heading (p.15) exactly — always in play, no expansions or Settings required. See `docs/rules/solo-scoring-overview.md`.
_Avoid_: Achievements Scoring (that term is reserved for the umbrella that also includes optional variants; use this term for the fixed six)

**Achievements Scoring**:
The umbrella for a Scoring Session's full set of scoring categories: Standard Achievements Scoring plus the optional variant categories (e.g. Greatest Quester). Quest cards may be added to any scenario (Apocalypse Dragon rulebook p.12), so the Score Calculator offers Greatest Quester in every scenario with a Fame-based score — all but For the Council, whose score already is Quest Points — defaulting to 0 for a game without Quest cards (issue #420). No Settings toggle gates it; if expansion toggles are ever built, this is where one would apply.
_Avoid_: Standard Achievements Scoring (that term is reserved for the fixed six; use this term when variants may also be included)

**Reputation Track Space**:
One of the 15 spaces of the Reputation track (the smaller, curved track on the Fame and Reputation board - base rulebook p.2 illustration, Walkthrough pp.3 and 6). From the negative (red) end to the positive (pale gold) end the spaces print:

| Position | −7 | −6 | −5 | −4 | −3 | −2 | −1 | **0** | +1 | +2 | +3 | +4 | +5 | +6 | +7 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Printed modifier | X | −5 | −3 | −2 | −1 | −1 | 0 | **0** | 0 | +1 | +1 | +2 | +2 | +3 | +5 |

Every player starts with a Shield token on the central 0 (position 0, base rulebook p.3). There is a single **X** space, at the negative end only; the positive end tops out at +5. Each space has two numbers that are easy to conflate:
- its **position** - how many spaces it sits from the start. Gaining or losing Reputation moves the token that many spaces ("Reputation −1" for an assault, "Reputation +2" for a Draconum - base rulebook p.8, Quick Reference Sheet), and a starting value such as "start with +2 Reputation (i.e. a bonus of +1)" (base rulebook p.19, Blitz Conquest; written "2(+1) Reputation" in the Apocalypse Dragon rulebook p.24) is a position too. Positions are never printed - you count spaces from the central 0.
- its **Reputation modifier** - the number actually printed there. When you start an interaction you gain (or lose) Influence equal to it, once per turn, and later Reputation changes that turn don't alter it; on the X space you cannot interact at all (base rulebook p.8). Rules that use this number usually say "Reputation modifier" explicitly (e.g. For the Council's scoring).

**Exception by owner ruling:** For the Council's win thresholds ("a Reputation of +2 or higher" solo, "+1 or higher" competitive/co-op) are read as the **printed modifier**, not the position - the rulebook wording is ambiguous, and the position reading would make the scenario too easy. See `docs/rules/for-the-council.md`.

Modeled in `domain/` as `ReputationTrackSpace`, which deliberately has only the 10 distinct printed values (X, −5, −3, −2, −1, 0, +1, +2, +3, +5), not the 15 spaces: the only consumer, solo **For the Council** (`ForTheCouncilScoringInput.reputationTrackSpace`), needs only the printed modifier, for both its scoring and its Outcome. A future rule that needs a real position would need the full 15 spaces - e.g. competitive For the Council's Greatest Esteem, "highest Reputation", which by owner ruling compares printed modifiers and breaks ties by position (the same as comparing positions). See `docs/rules/for-the-council.md`'s "Reputation vs. Reputation modifier" section for how that scenario uses each number.
_Avoid_: Fame (a separate track entirely, despite sharing a physical board with Reputation); "Reputation" alone where it could mean either number - say "position" or "modifier"

**Unused Faction Tokens**:
The number of faction tokens (Shades of Tezla Elementalist / Dark Crusader, Apocalypse Dragon
Apocalypse Cult / Council of the Void) a player still holds, unused, at game end — worth 1 Fame each
(Expansion Rule Books p.21; Apocalypse Dragon rulebook p.6; issue #377). An optional count on every
scenario that has a Fame input (default 0), entered on the Fame page and scored as its own breakdown
line, kept out of the Fame total so it can't be counted twice. Not read from the Enemy Picker's held
tokens — the player counts and types it. Ground truth: `docs/rules/faction-reward-tokens.md`'s
"End-of-game scoring".
_Avoid_: adding these tokens into Fame as well; counting a token already discarded for 1 Fame during
an interaction (that Fame is already in the total)

**Quest Point**:
A unit of progress gained by completing a step on a Quest Card (Apocalypse Dragon expansion). Feeds the optional Greatest Quester category of Achievements Scoring (1 Fame per Quest Point). Distinct from Fame itself.
_Avoid_: Quest score, quest fame

**Title**:
The bonus (typically +3 Fame) an Achievements Scoring category awards to whichever player scored highest in it, in multiplayer games. **Not awarded in solo play** — with only one player there's nothing to compare against, so each category is just summed directly.
_Avoid_: Bonus, achievement (Title is the comparison bonus; "Achievement" is the category itself)

**Settings** (partial):
The eventual place a player chooses which expansions and optional scoring variants (e.g. Greatest Quester) are in effect — answering "which expansions do I *own*", globally and stably. Deliberately **not** the same question as `docs/context-enemy-picker.md`'s **Enemy Picker**'s **Token Set** (which expansions' tokens are in *this game's* piles, a per-game setup choice a scenario can dictate); the two share the word "expansion" and nothing else, so don't collapse them. A minimal Settings *screen* now exists (Backup & Restore, Reset, About, Credits — see `docs/design/architecture.md`), but this expansion/variant-toggle role of Settings is **not built yet** — deferred to a later phase. Until it is, the app behaves as if its default will be "every expansion enabled" (see Achievements Scoring) — so Apocalypse Dragon content like Greatest Quester is always offered (defaulting to 0) rather than gated behind a toggle that doesn't exist yet.

**Backup**:
A JSON file the player saves and restores from the Settings screen, through the Android file picker (Google Drive, local storage, anywhere). It holds every finished **Scoring Session** and the Sites tab's favorites, not the in-progress autosaves. Restore **replaces** the local records after a confirmation. The file carries its own `formatVersion`, separate from the Room schema (`BackupCodec`, `BackupDocument` in `data/`; [ADR-0009](adr/0009-saf-json-backup-instead-of-drive-api.md)).
_Avoid_: Sync, export (nothing is merged or kept in step; one file, one snapshot)

**Reset**:
The Settings action (issue #304) that returns the app to its first-launch state: it deletes every saved and in-progress game, the Sites favorites, and the **Tutorial** "seen" flags (`AppReset` in `data/`). It does not touch a Backup file.
_Avoid_: Clear history (it clears far more than the Scoreboard)
