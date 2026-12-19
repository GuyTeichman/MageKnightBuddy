# MageKnightBuddy

An Android companion app for the *Mage Knight* board game. Helps a player run solo games, in four tabs: a Scoreboard with an end-of-game Score Calculator, a Dummy Player tab that operates the automated Dummy Player, Volkare, or Proxy Player, an Enemy Picker that replaces the face-down token piles, and a Sites reference. A Settings screen (Backup & Restore, Reset, About, Credits) is reachable from every tab.

## Domain glossary

Split into four files by domain area — check the one matching whatever you're touching before introducing a new domain term, and update it the moment a term gets resolved or sharpened. Don't let any of them drift out of sync with the code.

- `docs/context-scoring.md` — Scoreboard tab, Score Calculator wizard, Scoring Session (Scenario, Knight, Player, Outcome, Achievements Scoring, Reputation Track Space, Quest Point, Title, Settings, Backup, Reset).
- `docs/context-dummy-player.md` — Dummy Player tab and its three modes (Dummy Player, Volkare, Proxy Player), the shared deck/card model (CardIdentity, Reshuffle, Turn/Round, Day/Night).
- `docs/context-enemy-picker.md` — Enemy Picker tab (Token Pile, Draw Log, Ruin Token, Possessed Enemy, Faction Reward Token, Summon Draw, Token Set).
- `docs/context-sites.md` — Sites tab (Site, Site Section, Site Category, Site Expansion, Site Catalogue).

## Cross-tab terms

**Tutorial**:
A paginated how-to pop-up on the Dummy Player tab's screens (setup, Dummy Player, Proxy Player, Volkare) and the Enemies tab (issue #161). It shows once on a screen's first visit and can be reopened from the graduation-cap icon in the top bar. Text lives in `app/src/main/assets/tutorials.json`; the "seen once" flags live in `TutorialProgressRepository` (DataStore, in `data/`), and **Reset** clears them.
_Avoid_: Onboarding, help (help is the per-field "?" dialog backed by `field_help.json`)
