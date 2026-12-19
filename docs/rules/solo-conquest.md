# Solo Conquest

Source: `Mage-Knight-Board-Game-Ultimate-Edition-Rule-Book-September-2018.pdf`, Scenario List, p.19.

This was the Score Calculator's first scenario (`SoloConquestScoring`) and is still its most complete example.

## Overview

- Players: 1 (Solo)
- Length: Six rounds (3 days and 3 nights)
- Purpose: the standard solitaire scenario — conquer all cities. Also recommended as a way to learn the game before teaching others.

## Setup

- Map shape: Wedge
- Countryside tiles: 7
- Core city tiles: 2
- Core non-city tiles: 2
- Cities: the first city revealed is level 5, the second revealed is level 8
- Dummy Player: one standard Dummy Player (see `solo-scoring-overview.md`)
- Cards/Skills removed: the four competitive Spells (#109–112), and the one interactive Skill from the player's Skill deck

## Special rules

- When taking Tactics, the player always chooses first; the Dummy Player then takes one random card from those remaining.
- At the end of each Day or Night, both used Tactic cards are removed from the game — each Tactic card is picked exactly once during the whole scenario.

## Variants

- "You may adjust the city levels to set up the right challenge for you" — the Level 5 / Level 8 split above is the default, not a fixed rule; scoring itself (+10/city, +15 for all cities) is unaffected by which levels are actually in play.
- You may also use a Megapolis (see `megapolis.md`).
- The Lost Legion's **Volkare's Camp in Place of a City** variant can replace one city (Expansion Rule Books p.10; `lost-legion-variants.md`). The camp scores as a city: count it in "Cities Conquered", and add 1 Fame per pursuit Shield to your Fame total (see `solo-scoring-overview.md`).

## Scenario end

When all cities are conquered, the player has one last turn (the Dummy Player does not get one). If not all cities are conquered by the Round limit, the scenario simply ends at Round 6.

## Scoring

1. **Base**: your Fame total.
2. **Standard Achievements Scoring** (see `solo-scoring-overview.md`) — summed directly, **no Titles awarded** (solo play, nothing to compare against). The app also adds **Greatest Quester** (1 Fame per quest point; see `solo-scoring-overview.md`).
3. **Scenario-specific bonuses**:
   - +10 points for each city conquered.
   - +15 points bonus if you conquered *all* cities.
   - +30 points for each Round finished before the 6-Round limit (i.e. you beat the clock).
   - +1 point for each card remaining in the Dummy Player's Deed deck that was not yet flipped this Round (a fuller deck = more time to spare).
   - +5 points if "End of the Round" had not yet been announced in your final Round.

## Outcome (Won/Lost)

Won iff both cities were conquered (i.e. the "conquered all cities" bonus above applies); Lost otherwise. This is derived from the same city-conquered tally used for scoring — no separate input needed. A score is always computed either way.

## Note: other scenarios playable solo

The rulebook notes any scenario can be played solo using setup modifications and special rules similar to Solo Conquest's — Solo Conquest is just the purpose-built, standard example. This is why the Score Calculator's domain model should treat "scenario" and "its scoring rules" as pluggable per-scenario, not hardcoded to Solo Conquest — which is how the Score Calculator now covers many scenarios (see `Scenario.entries`).
