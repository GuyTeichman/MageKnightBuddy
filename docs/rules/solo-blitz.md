# Solo Blitz

Source: `Mage-Knight-The-Apocalypse-Dragon---Rulebook-WEB.pdf`, p.24 ("Solo Blitz", left column, with its last two scoring bullets continuing at the top of the right column — they belong to Solo Blitz, not to "For the Council", which starts below them).

A shorter, solo-only face of the Conquest family: one city instead of two, four Rounds instead of six, and the standard "Blitz" starting bonuses. It is a sibling of `solo-conquest.md` (base rulebook p.19) — same Dummy Player, same Tactic rule, same scoring shape, just smaller. ADR-0008 (`docs/adr/0008-reuse-scenario-for-tactic-rule-lookup.md`) left it out of the Conquest-family `Scenario` reuse; issue #382 added it to the Score Calculator as its own `Scenario.SoloBlitz` (see that ADR's update). Like every scenario with Fame, the calculator also asks for unused faction tokens (1 Fame each, its own line after Fame) - see `faction-reward-tokens.md`.

## Overview

- Players: 1 (Solo).
- Length: four Rounds (2 days and 2 nights).
- Purpose: a shorter solitaire city-conquest scenario. Flavour: you are alone and have only two days and two nights, so you are given extra power (the Blitz rules below).

## Setup

- Map shape: Wedge.
- Countryside tiles: 6.
- Core city tiles: 1.
- Core non-city tiles: 1.
- City: the (single) city is level 6.
- Dummy Player: one standard Dummy Player (see `dummy-player.md` and `solo-scoring-overview.md`).
- Cards/Skills removed: the four competitive Spells from the Spell deck, and the one competitive interactive Skill from the player's Skill tokens. Use the cooperative interactive Skill tokens instead, if you own them.

## Special rules

### Blitz rules

These are the same "Blitz" bonuses the base rulebook's Blitz Conquest uses (Ultimate Edition Rule Book p.19):

- Start with **1 Fame** (instead of 0).
- Start with Reputation **"2(+1)"**: your Reputation Shield token starts **2 spaces** up the Reputation track from the central 0 space, which gives an interaction bonus of **+1** from the start. The base rulebook spells this out as "you start with +2 Reputation (i.e. you have a bonus of +1 for interaction right from the start)" (p.19). The "2" is a count of spaces moved, the "+1" is the printed modifier on the space you land on — they are not the same number. (The track has 15 spaces with repeated modifiers - see "Notes" below.)
- **Fame +1 every time you gain a level** (the base rulebook phrases the same rule as "whenever you cross a line on the Fame track, you get 1 extra Fame").
- One more die in the Source than usual, and one more Unit in the Unit offer than usual.

### Tactics (solo rule)

- When taking Tactics, the player always chooses first; the Dummy Player then takes one **random** card from those remaining.
- At the end of each Day and each Night, **both** used Tactic cards (yours and the Dummy Player's) are removed from the game. With four Rounds, this means every Tactic card is picked at most once in the game, exactly like Solo Conquest.

This is the same pick-order/removal shape as Solo Conquest, which is what ADR-0008 predicted: a Blitz face never changes the Tactic rule.

## Scenario end

When all cities are conquered (here: the one city), you get one last turn; the Dummy Player does not. Otherwise the game ends at the end of Round 4.

## Scoring

1. **Base**: your Fame.
2. **Standard Achievements Scoring** (see `solo-scoring-overview.md`), summed directly — **no Titles** are awarded. The app also adds **Greatest Quester** (1 Fame per quest point; see `solo-scoring-overview.md`).
3. **Goal and time bonuses** ("the other side of the Scoring card", i.e. the same bonuses as Solo Conquest):
   - +10 points for each city conquered (at most 1 city here, so at most +10).
   - +15 points more if you conquered **all** cities (here: the one city).
   - +30 points for each Round by which you finished before the 4-Round limit.
   - +1 point for each card in the Dummy Player's Deed deck that was not yet flipped this Round.
   - +5 points if the End of the Round had not yet been announced in your last Round.

Worked range: conquering the city gives +10 + 15 = +25; finishing during Round 3 instead of Round 4 adds +30.

## Outcome (Won/Lost)

Won iff the city was conquered ("if you succeed in defeating all cities, you are victorious"); Lost otherwise. A score is computed either way.

## Notes

- **Column interleaving on p.24:** in the PDF's plain text the two bullets "+1 per unflipped Dummy Player card" and "+5 if End of the Round not announced" appear *after* For the Council's competitive scoring, because they sit at the top of the right-hand column. The rendered page shows they are the tail of Solo Blitz's scoring list (For the Council's competitive mode has no Dummy Player at all). `for-the-council.md` correctly does not include them.
- **Reputation track shape (verified):** the physical track has **15 spaces**, many of them printing the same modifier. From the negative end to the positive end they read X, −5, −3, −2, −1, −1, 0, **0** (start), 0, +1, +1, +2, +2, +3, +5 (base rulebook p.2 illustration, Walkthrough pp.3 and 6; confirmed by the project author against the physical board). So the token's *position* (spaces from the central 0) and the *modifier* printed there are different numbers: two spaces up from the centre is position +2, modifier +1, which is exactly what "2(+1)" says. `docs/context-scoring.md`'s **Reputation Track Space** entry has the full position/modifier table.
