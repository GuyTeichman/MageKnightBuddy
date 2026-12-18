# For the Council

Source: `Mage-Knight-The-Apocalypse-Dragon---Rulebook-WEB.pdf`, pages 24–25.

A short scenario built entirely around Quests: the Council of the Void tests you, and your score is driven by quest points, Reputation, and Titles rather than combat/conquest.

## Overview

- Length: Three rounds (2 days and 1 night).
- Purpose: a short scenario that uses Quests. Quest scoring, Reputation, and Titles determine your score.
- Uses the Quests rules (Quest cards, Quest Points — see `docs/context-scoring.md`) throughout.

## Setup (all variants)

To set up the Countryside tile stack: shuffle all Countryside tiles with a village on them and randomly select one to be the top tile of the stack; then shuffle the remaining Countryside tiles together and randomly select the rest needed for the scenario. This guarantees at least one village is on the map at the start.

### Competitive

- Players: 2 to 4.
- Map Shape: Wedge, Wedge, or Open limited to 4 columns (2/3/4 players).
- Countryside tiles: 6, 7, or 9.
- Core city tiles: 1. Core non-city tiles: 2, 3, or 4.
- City: friendly — each player puts one Shield token on it, but no-one is its leader.

### Cooperative

- Players: 2 to 4.
- Map Shape: Fully open.
- Countryside tiles: 7, 9, or 11.
- Core city tiles: 1. Core non-city tiles: 2, 3, or 4.
- City: friendly, same as Competitive.
- Dummy Player: one standard Dummy Player.
- Cards/Skills: remove the four competitive Spells; remove the one competitive interactive Skill from each player's Skill tokens; use cooperative interactive Skill tokens if available.
- When taking Tactics, the Dummy Player takes a random Tactic first, then the players choose theirs. At the end of the first Day, agree and remove one of the Tactics used by the players (not the Dummy Player) from the game. Team Rules apply, except everyone is one team.

### Solo

- Players: 1.
- Map Shape: Wedge.
- Countryside tiles: 6.
- Core city tiles: 1. Core non-city tiles: 2.
- City: friendly — both the player and the Dummy Player put one Shield token on it, no-one is its leader.
- Dummy Player: one standard Dummy Player.
- Cards/Skills: same removal/substitution as Cooperative.
- When taking Tactics, the player always chooses first; the Dummy Player then takes one random card from those remaining. At the end of the first Day, remove both used Tactic cards from the game.

## Scenario end (all variants)

At the end of the second day.

## Reputation vs. Reputation modifier

This scenario uses both numbers a Reputation track space carries, so keep them apart. The full 15-space track, with each space's position and printed modifier, is recorded once in `docs/context-scoring.md`'s **Reputation Track Space** entry (source: base rulebook p.2 board illustration, Walkthrough p.6; interaction rules base rulebook p.8). In short: the track prints X, −5, −3, −2, −1, −1, 0, **0**, 0, +1, +1, +2, +2, +3, +5, and everyone starts on the bold central 0.

- **"Reputation of +N or higher"** (the success conditions) and **"highest Reputation"** (Greatest Esteem) refer to the token's **position**: how many spaces it sits past the starting 0. This follows the convention the rulebooks set for a bare "Reputation +N" - the base rulebook p.19 says starting with "+2 Reputation" means "a bonus of +1", and this same rulebook writes it "2(+1) Reputation" on p.24. So:
  - "+2 or higher" (Solo) is met on the first +1 space (position +2) or any space beyond it - i.e. on any space printing **+1 or more**.
  - "+1 or higher" (Competitive/Cooperative) is met from the 0 space just right of the start (position +1) onward. That space prints 0, the same as the start and the space left of it, so this condition **cannot** be read off the printed number alone - you have to know which 0 the token is on.
  - Greatest Esteem compares positions, so two players whose tokens sit on the two different +1 spaces are *not* tied.
- **"Reputation modifier"** (the quest-point bonus/penalty) is the number **printed** on the space - e.g. +1 on either +1 space. The X space prints no number; it scores −10 instead.

The app currently scores only the Solo variant. Its Reputation step asks for the printed value under your token (the 10 distinct values X, −5, −3, −2, −1, 0, +1, +2, +3, +5 - `ReputationTrackSpace` in `domain/`), which is enough for Solo: the modifier is that value, and "+2 or higher" is exactly "printed +1 or more".

## Scoring

### Competitive

Success condition: all players have a Reputation of +1 or higher. A score is always computed regardless.

Base = quest points. In addition:
- Most quest points → +3 quest points for Greatest Quester (+1 if tied).
- Standard Titles apply, but *not* their qualifying criteria — e.g. score the Greatest Knowledge title (+3, or +1 if tied) without scoring per-Spell/per-Advanced-Action Fame.
- Each player scores (or loses) quest points equal to their Reputation modifier. A Shield token on the Reputation track's X space scores −10 quest points.
- Highest Reputation → +3 quest points for Greatest Esteem (+1 if tied).
- Highest Fame → +3 quest points for Greatest Renown (+1 if tied).

### Cooperative

Success condition: all players have a Reputation of +1 or higher — win/lose as a team.

One team score. Each player's score = their quest points, plus (or minus) quest points equal to their Reputation modifier (−10 if their Shield token is on the X space). The team score is the **lowest** of these per-player scores.

### Solo

Success condition: Reputation of +2 or higher.

Score = quest points, plus (or minus) quest points equal to your Reputation modifier (−10 if your Shield token is on the X space).

## Outcome (Won/Lost)

- Competitive/Cooperative: Won iff every player ended with Reputation +1 or higher (position +1 - the 0 space right of the start - or beyond).
- Solo: Won iff you ended with Reputation +2 or higher (position +2 or beyond, i.e. on a space printing +1 or more).

A score is always computed either way.
