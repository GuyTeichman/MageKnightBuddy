# Full Cooperation / Blitz Cooperation

Source: `Mage-Knight-Board-Game-Ultimate-Edition-Rule-Book-September-2018.pdf`, Scenario List, p.20.

The base game's cooperative counterpart to Solo Conquest (`solo-conquest.md`) — same "conquer all cities" goal, played as a team with a standard Dummy Player instead of solo. The Score Calculator does not score it (it scores solo play only); captured here because issue #179's Tactic-selection work needs it as ground truth: this app's `Scenario.SoloConquest` entry (displayName "Conquest") identifies this scenario family regardless of player mode — see [ADR-0008](../adr/0008-reuse-scenario-for-tactic-rule-lookup.md).

## Overview

- **Full Cooperation**: 2–3 players, six rounds (3 days and 3 nights).
- **Blitz Cooperation**: 2–3 players, four rounds (2 days and 2 nights) — otherwise identical rules and setup shape to Full Cooperation, just shorter (fewer Countryside tiles, one fewer core city tile and one fewer core non-city tile — so one fewer city, not lower-level cities — and the standard Blitz starting bonuses: 1 Fame, 2(+1) Reputation, +1 Fame per level gained, one extra Source die and Unit in the offer).
- Purpose: "Standard cooperative scenario — the ultimate challenge for those who want to beat the game together." Team-based: one shared score, rewarded (or penalized) by the team's weakest link and best achievements.

## Setup

- Map Shape: Fully open.
- Countryside tiles: 8 or 10 (Full); 7 or 8 (Blitz).
- Core city tiles: 3 or 4 (one more than players) (Full); 2 or 3, equal to the number of players (Blitz).
- Core non-city tiles: 2 or 3, equal to the number of players (Full); 1 or 2, one less than the number of players (Blitz).
- Cities: level 5, except the final one revealed is level 8 (2 players) or 11 (3 players) (Full); level 5 and 8 (2 players), or 5, 8, and 11 (3 players), in the order revealed (Blitz). So a 2-player game has cities 5, 5, 8 (Full) vs 5, 8 (Blitz), and a 3-player game 5, 5, 5, 11 (Full) vs 5, 8, 11 (Blitz).
- Dummy Player: one standard Dummy Player (see `dummy-player.md`).
- Cards/Skills removed: the four competitive Spells (#109–112), and the one interactive Skill from each player's Skill deck (marked with the interactive-Skill icon).

## Tactic selection

- When taking Tactics, the Dummy Player takes a random Tactic first, then the real players choose theirs.
- At the end of **each** Day or Night — not just the first — the players agree and remove one of the Tactics *used by the players* (never the one the Dummy Player used) from the game. (This stops mattering on the scenario's last Day/Night, since there's no further Round left for the removal to affect.)
- Team Rules apply (see the base rulebook's General Principles section), with everyone treated as one team.

This is a genuinely different removal shape from every Apocalypse Dragon/Shades of Tezla-sourced cooperative scenario this app also models (`docs/context-dummy-player.md`'s **Tactic Selection** entry) — those remove either zero, one, or two player-used cards total across the whole game, never once per Round. Full/Blitz Cooperation is the only cooperative scenario found so far whose removal recurs every Round, matching Solo Conquest's own solo-mode cadence but applied to the player's card instead of both cards.

## Scenario end

When all cities are conquered, all players except the Dummy Player have one last turn.

## Scoring

Source: base rulebook p.20 (Full Cooperation). Blitz Cooperation prints no scoring of its own — "all the rules and setup conditions for Full Cooperation apply" — so it scores identically (only the Round limit differs: 4 instead of 6).

The team has **one** score:

1. **Base**: the **lowest** Fame among the real players (the team is judged by its weakest link). Only the real players count — the Dummy Player is not part of the team score.
2. **Standard Achievements scoring** (the six categories — see `solo-scoring-overview.md`), with two changes:
   - In each category, count **only the one player who scored highest** in it (for **Greatest Beating**, which is negative, count the player with the **most negative** result — i.e. the biggest penalty).
   - **No Titles** are awarded.
3. **Goal and time bonuses** (from the back of the Scoring card):
   - **+10** for each city conquered.
   - **+10** more if **every** player is the leader of at least one conquered city.
   - **+15** more if **all** cities were conquered.
   - **+30** for each Round the game finished **before** the Round limit (6 for Full, 4 for Blitz).
   - **+1** for each card in the Dummy Player's Deed deck that has not yet been flipped this Round.
   - **+5** if "End of the Round" had not yet been announced in the last Round.

Compared to Solo Conquest (`solo-conquest.md`) this is the same bonus list plus the **"every player leads a city" +10**, with the lowest-Fame base and highest-per-category Achievements replacing the single player's own values. City leadership comes from the city-conquest rules (base rulebook, Combat with Enemies — City Assaults / Cooperative City Assault).

## Outcome (Won/Lost)

If all cities were conquered, **everyone wins**; otherwise **everyone loses**. A team score is computed either way (base rulebook p.20).

## Variants

Source: base rulebook p.20. These are listed under Full Cooperation and apply to Blitz Cooperation too: Blitz Cooperation is Full Cooperation, just shorter (owner ruling; the PDF doesn't say so for the variants specifically).

- **City levels**: you may adjust the city levels to set the challenge you want.
- **Megapolis (2 players)**: in a 2-player game the **last** city may be a Megapolis (see [`megapolis.md`](megapolis.md)).
- **"Lowest score counts" Achievements**: the players may agree to score each Achievements category using the **lowest**-scoring player instead of the highest, to reward developing all Heroes evenly rather than specialising. **Greatest Beating** is the exception: it still counts the **biggest penalty** (most negative result), exactly as in the standard rule above.
