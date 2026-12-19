# Solo Scoring — General Overview

Sources:
- `Mage-Knight-Board-Game-Ultimate-Edition-Rule-Book-September-2018.pdf`, "Cooperative and Solo Scenarios" (p.15) and "Standard Achievements Scoring" (p.15).
- `Mage-Knight-The-Apocalypse-Dragon---Rulebook-WEB.pdf`, "Ziggurat / Pyramid" (p.8), "Faction Tokens" (p.6) and the "Greatest Quester" variant rule (p.43).
- `Mage-Knight-Board-Game-Ultimate-Edition-Expansion-Rule-Books-September-2018.pdf`, "Maze/Labyrinth" (p.5, The Lost Legion), "Volkare's Camp in Place of a City" (p.10, The Lost Legion) and "Faction Tokens" (p.21, Shades of Tezla).

## The Dummy Player

Solo and cooperative scenarios use one automated **Dummy Player** to keep the pace of the game realistic (a real player's cadence would otherwise be too slow/fast without an opponent applying pressure).

Setup: a random unused Hero is chosen as the Dummy Player's identity. Its Deed deck (16 Basic Action cards) is shuffled; it starts with 3 crystals matching the colors of the dots on its Hero card.

Each Dummy Player turn: flip 3 cards from its Deed deck to its discard pile. If the last card flipped is a color the Dummy has no crystal of, its turn ends. If it does have a crystal of that color, flip that many *additional* cards (color of those extra cards doesn't matter), then its turn ends. On its first turn that starts with an empty deck, it announces End of the Round instead of flipping.

Some scenario scoring (e.g. Solo Conquest, see `solo-conquest.md`) counts how many cards remain unflipped in the Dummy Player's deck at game end — a fuller deck means the player finished with time to spare.

## Achievements Scoring

A Scoring Session's full set of scoring categories is its **Achievements Scoring**: the fixed **Standard Achievements Scoring** six, plus the optional variant categories (currently just Greatest Quester, offered in every scenario except For the Council and left at 0 when unused — see below). See `docs/context-scoring.md`.

### Standard Achievements Scoring

The fixed six scoring categories used by virtually every scenario (source: p.15) — always in play, no Settings involved. Each category has its own Fame formula:

| Category | Formula |
|---|---|
| **Greatest Knowledge** | 2 Fame per Spell in deck + 1 Fame per Advanced Action in deck |
| **Greatest Leader** | Fame = total level of all Units (Wounded Units count as half their level, rounded down) |
| **Greatest Adventurer** | 2 Fame per Shield token on an adventure site |
| **Greatest Loot** | 2 Fame per Artifact (in deck or on Units) + 1 Fame per 2 crystals in Inventory |
| **Greatest Conqueror** | 2 Fame per Shield token on a keep, mage tower, or monastery |
| **Greatest Beating** | −2 Fame per Wound card in deck (Wounds on Units don't count) |

**"In deck" means all your Deed cards.** At the end of the game each player gathers **every** Deed card they own - hand, discard pile and Deed deck - and sorts them by type before scoring; "Spells in deck", "Artifacts in deck" and "Wounds in deck" count all of them (Walkthrough p.19). Artifacts on Units (Banners) also count for Greatest Loot; Wounds lying on Units do not count for Greatest Beating. Achievement Fame is added on the Fame track, but Level ups are ignored at this point (Walkthrough p.19).

In **multiplayer**, whoever scores highest in a category also gets a **Title** bonus: +3 extra Fame ("Greatest X"), or +1 each if tied. **Greatest Beating** is the inverse — the player who lost the most Fame to Wounds loses an extra 3 Fame, or -1 each if tied. The rulebook (p.15) spells out the tie exception for two categories only: a Greatest Knowledge tie pays nothing if the tied players scored no Fame in that category, and a Greatest Beating tie costs nothing if the tied players have no Wounds; the other four categories just say "(1 if tied)". Titles require comparing against other players.

#### New sites from the Apocalypse Dragon expansion

The Apocalypse Dragon expansion adds two new **adventure sites**: **Ziggurat** and **Pyramid**. Per the rulebook (p.8), a Shield token on a ziggurat/pyramid floor provides 2 Fame "towards the Greatest Adventurer title" during final scoring — the same formula as any other adventure site, just a new site type that counts towards it.

Note this is **Greatest Adventurer**, not Greatest Conqueror: ziggurats/pyramids are adventure sites you can optionally enter (like a dungeon or tomb), not fortified sites you conquer. The expansion does not add any new site types to Greatest Conqueror's keep/mage tower/monastery list.

#### New sites from the Lost Legion expansion: Maze and Labyrinth

The Lost Legion adds two more **adventure sites**, the **Maze** and the **Labyrinth** (Expansion Rule Books p.5, "Maze/Labyrinth"). When you win one, you mark the space with your Shield token, placed on one of the site's three numbers (2, 4 or 6 — the Move points you paid to enter). In final scoring each Maze and Labyrinth gives **2 Fame towards Greatest Adventurer to every player who has a Shield token on it**. Several players can have a Shield on the same Maze/Labyrinth (each must take a different path), and each of them gets the 2 Fame. In solo play this just means: count your Shield on a Maze or Labyrinth as one more Shield on an adventure site — 2 Fame, the same as any other. The Greatest Adventurer formula above needs no change; the Score Calculator's "Shields on adventure sites" count simply includes them, and the Greatest Adventurer help text names them.

#### Volkare's Camp in Place of a City (Lost Legion variant)

This variant (Expansion Rule Books p.10; full rules in `lost-legion-variants.md`) swaps one city for Volkare's Camp. For scoring, the camp is a city: its leader is a city leader and a Shield on Volkare's token is a Shield on a City card. On top of that, each Shield you placed on the camp or a space next to it by **pursuing** its leftover orcs/Draconum adds **1 Fame** to Greatest Conqueror. By owner decision (issue #378) the Score Calculator has no special input for it: count the conquered camp as a conquered city, and add 1 per pursuit Shield to the Fame total (same total, since solo play awards no Titles). Don't enter pursuit Shields as Greatest Conqueror Shields — that field pays 2 each.

### Greatest Quester (Apocalypse Dragon variant, optional)

Source: `Mage-Knight-The-Apocalypse-Dragon---Rulebook-WEB.pdf`, p.43 (Variant Rules).

The Apocalypse Dragon expansion introduces **Quest cards** — optional objective cards usable in any scenario — and a seventh Achievements Scoring category built on top of them, **Greatest Quester**:

| Category | Formula |
|---|---|
| **Greatest Quester** | 1 Fame per quest point scored (from completed Quest card steps) |

Like the other six categories, Greatest Quester's Title (+3 Fame to whoever scored the most quest points, +1 if tied) only applies in multiplayer. Per the rulebook it's an optional category, gated on whether the scenario/session is using Quest cards — unlike the base six, which are always in play.

**Which scenarios.** Some scenarios require Quest cards, most don't, but Quest cards may be added to **any** scenario; whoever adds them decides before the game whether Greatest Quester is scored (Apocalypse Dragon rulebook p.12). So the Score Calculator offers the Greatest Quester input (quest points, default 0) in every scenario with a Fame-based score — all of them except For the Council (issue #420). For the Council is excluded because its score already *is* quest points (`for-the-council.md`): a Greatest Quester line there would count every quest point twice. A game played without Quest cards just leaves the input at 0. There's no expansion toggle in Settings to hide it; if one is ever added, it would gate this input (see `docs/context-scoring.md`'s Achievements Scoring and Settings entries).

## Solo play: no Titles

In solo scenarios there is only one player, so there's nothing to compare against — **no Titles are awarded**. The rulebook states this explicitly for Solo Conquest ("apply standard Achievements scoring, except no titles are awarded"), and it applies to solo play generally: each category — the base six, plus Greatest Quester if Quest cards are in use — is simply summed and added to the score, with no highest-scorer bonus logic.

This means the Score Calculator's solo scoring engine never needs cross-player comparison — it's a straight sum of category formulas plus whatever scenario-specific bonuses apply (see e.g. `solo-conquest.md`).

## Unused faction tokens (Shades of Tezla / Apocalypse Dragon)

Each faction token still held, unused, at the end of the game is worth **1 Fame** in final scoring (Expansion Rule Books p.21; Apocalypse Dragon rulebook p.6). It applies in any scenario where faction tokens were in play, not only the ones built around the factions, so the Score Calculator asks for the count in every scenario that has a Fame input (default 0) and shows it as its own "Unused Faction Tokens" line. Don't also add those tokens to the Fame total. Edge cases (tokens already cashed in for Fame, the "Just Fame" option, faction leaders) are in `faction-reward-tokens.md`'s "End-of-game scoring".
