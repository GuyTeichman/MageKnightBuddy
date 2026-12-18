# Volkare's Quest

Source: `Mage-Knight-Board-Game-Ultimate-Edition-Expansion-Rule-Books-September-2018.pdf` (The Lost Legion expansion), pages 15–17.

Playable **solo or cooperative** (1 to 4 players) — Volkare himself replaces the Dummy Player, same as in Volkare's Return (see `volkares-return.md`), but here he's heading for a portal rather than a city. Not a v1 target (v1 is Solo Conquest only) — captured here as reference for when this scenario gets implemented.

## Overview

- Players: 1 to 4.
- Type: Solo or cooperative.
- Length: Six rounds (3 days and 3 nights).
- Purpose: avoid Volkare at first, then pursue and stop him before he enters the portal. Volkare is heading directly for the portal — his own quest, whatever it is — and the players must destroy his entire army before he gets there and moves once more.

## Scenario difficulty (chosen before setup)

Same two independent axes as Volkare's Return, with this scenario's own values:

- **Combat Level** (Daring / Heroic / Legendary) — how tough the city and Volkare's army are.
- **Race Level** (Fair / Tight / Thrilling) — Wounds in Volkare's deck and how many Units get scared off ("Fearful Units").

| Combat level | City level (solo) | Volkare's level (solo) |
|---|---|---|
| Daring | 3 | 8 |
| Heroic | 4 | 10 |
| Legendary | 4 | 14 |

| Race level | Wounds in Volkare's deck (solo) | Fearful Units (solo) |
|---|---|---|
| Fair | 20 | 1 |
| Tight | 16 | 2 |
| Thrilling | 12 | 3 |

(Solo column shown since that's this app's current scope — 2/3/4-player values are in the full table on p.15 if needed later.)

## Setup

- Map: predefined shape with Volkare's Camp on the opposite side from the portal tile. Tiles are face down except Volkare's Camp, the portal tile, and the three tiles adjacent to it.
- Countryside tiles: 8, 9, 11, or 12 (solo/2/3/4 players).
- Core city tiles: 2, 2, 3, or 3 (in addition to Volkare's Camp).
- Core non-city tiles: 4, 3, 4, or 3.
- City levels: per the Combat Level table above.
- Volkare replaces the Dummy Player: he counts toward the player count for Source dice and the Unit offer (one extra die/Unit beyond real players).
- Cards/Skills: remove the four competitive Spells (109–112); use cooperative interactive Skills instead of competitive ones. In solo, one other Hero is chosen at random — add one of that Hero's Skills to the Common Skill offer after each of your Level Ups.
- Volkare's deck: the 16 Basic Action cards of a Hero not in play, plus the 4 removed competitive Spells, plus Wounds per the Race Level table, shuffled together.
- Fearful Units: per the Race Level table, that many Unit-offer slots are marked at the start of the game with a crystal of a distinct basic color (colors don't matter, just which slots are marked); the first Units revealed each Round fill the marked slots first. Whenever a Wound is revealed from Volkare's deck, roll Volkare's mana die — if a marked slot of the rolled color still holds a Unit, remove that Unit from the game (scared off; unlike Volkare's Return, no token is added to Volkare's army when this happens). That slot stays empty until the next Round.

## Course of the Game

Source: same PDF, p.16. Extracted for the Dummy Player tab's Volkare mode — see `docs/context-dummy-player.md`'s **Volkare Session** entry and [ADR-0004](../adr/0004-volkare-narrates-cards-not-simulates-board.md) for how much of this the app actually simulates (short answer: none of the board/combat parts below — only the card-triggered procedural instructions).

### Tactic selection

Same as Volkare's Return — see `volkares-return.md`'s "Tactic selection".

### Volkare's figure

- Volkare's figure moves across the map. The space he stands on is not a safe space: a player who moves onto it ends their move there, and that counts as an attack on Volkare (see "Attack or cooperative attack on Volkare").
- **The portal closes**: the moment Volkare moves to a space 3 spaces from the portal, the Council of the Void closes the portal. Any player standing on the portal space at that moment is out of the game. From then on the portal space works like any other space - only one player may be on it, and Volkare can be attacked there.

Source: Expansion Rule Books p.16 (The Lost Legion, Volkare's Quest, "Volkare's Figure").

### Volkare's turn

- Reveal the top card of Volkare's deck; it determines his action this turn.
- **Wound card**: Volkare makes camp — he does not move. Roll Volkare's mana die. If a Unit-offer slot marked with the rolled color still holds a Unit, remove it from the game (it's scared off; **unlike Volkare's Return, no army token is added**). That slot stays empty until the next Round.
- **Non-Wound card (Action or Spell), any color — red included**: first look at the Source. If it holds one or more dice of the card's color, reroll one of them. During the day only, if no die of that color is there but a gold die is, reroll the gold die instead. A Spell rerolls only one die, even though it acts twice. This happens on every non-Wound card, whether or not Volkare then moves — a red card still triggers it. Same rule as Volkare's Return (p.13). A Wound card never rerolls a Source die (it rolls Volkare's own mana die instead, above). The rule gives no fallback at night, or when neither a matching die nor (by day) a gold die is in the Source; read literally, nothing is rerolled then.
- **Green, blue, or white Action card**: move Volkare one space in the direction shown for that color on the Volkare's Quest scenario card (the card is attached to the map at setup so its picture matches the map's orientation — p.15; the exact arrow per color is **Unverified - check the physical component**, the card thumbnail on p.16 is too small to read). He does not pick between directions or steer toward the portal — he just follows the printed direction. While moving:
  - He ignores terrain and anything else on the map.
  - He walks over unexplored (face-down) tiles without exploring them.
  - He always moves. If the printed direction would lead off the map shape, he moves one space closer to the portal instead.
  - **Exception — next to the portal**: if Volkare is next to the portal space, a green, blue or white Action card moves him onto the portal space, whichever of those three colors it is. If he is already on the portal space, revealing a green, blue or white card means he wins and the players lose (see Scenario end). (Red cards never move him — see below — so a red reveal next to the portal does not take him onto it.)
  - If a Hero figure is on the space Volkare moves to, Volkare attacks that Hero. Unless Volkare is completely defeated, he stays on his new space and the Hero must withdraw — see "A player attacked by Volkare".
- **Green, blue, or white Spell card**: as if two Action cards of that color were revealed one after the other (a double move, but only one Source die is rerolled). Each of the two moves follows the Action-card rules above on its own, so:
  - The two moves can go in different directions — if the first move leads next to the portal (the second then goes onto it), or if either move would lead off the map (that move goes one space closer to the portal instead).
  - If Volkare starts next to the portal, a Spell wins it for him: the first move takes him onto the portal and the second move wins.
  - A double move can cause combat with two Heroes, if both are in his way.
  - **Exception**: if the first move causes combat and Volkare then moves on, the attacked Hero does not withdraw.
- **Red Action card**: Volkare does not move (he still rerolls a Source die, as for every non-Wound card above). He looks for a Mage Knight to fight on the neighboring spaces and attacks the one with the most Fame (ties broken by whoever is earlier in the Round Order) — same targeting rule as Volkare's Return. Unlike combat caused by movement, he doesn't move onto the attacked player's space and that player never withdraws afterward.
- **Red Spell card**: same as a red Action card (one Source die reroll), but if no one is on an adjacent space, Volkare looks two spaces away. Even if he attacks a player two spaces away, he returns to his own space once the combat is over (so a red Spell never moves him either) — same as Volkare's Return.
- **Unlike Volkare's Return, there is no later phase where red cards start moving him** — this rule holds for the entire scenario (red Action and red Spell alike).

Source: Expansion Rule Books p.16 (The Lost Legion, Volkare's Quest, "Volkare's Turn"). Note that the "closer of two directions" choice and "distance is measured directly, even through unrevealed tiles" belong to Volkare's Return's Race-for-the-City phase (p.13, see `volkares-return.md`) — they are **not** part of this scenario's movement.

### Frenzy (deck exhausted)

Not defined by the rulebook — Volkare's Quest is designed so his deck is always long enough to reach the portal under correct play ("Volkare should always have enough cards to win in this scenario. If he fails to reach the portal and perform his final move, you probably made a mistake"). This app treats revealing the *last card that could still move him toward the portal* — a green/blue/white Basic Action or Competitive Spell, since Wounds never move him and red cards only ever trigger an attack here (never a move, see "Volkare's turn" above) — as Volkare having already reached the portal and made his final move: an automatic loss (see Scenario end), rather than inventing an undefined Frenzy-style continuation. Any Wounds or red cards still trailing that card in the deck are simply never drawn.

### End of the Round

Same as Volkare's Return — see `volkares-return.md`'s "End of the Round": Volkare never announces it, gets no extra turn when a player does, and his deck is never reshuffled.

### A player attacked by Volkare

Same Retreat/Fight choice and Wound counts as Volkare's Return — see `volkares-return.md`'s "A player attacked by Volkare".

### Attack or cooperative attack on Volkare

Same as Volkare's Return, with one addition: after such an assault, players return to the space they attacked from (Volkare is not moved). Cooperative assault is explicitly recommended here, but requires good synchronization since only players adjacent to Volkare's figure at the moment of the assault may join.

### Combat outcome

- If all of Volkare's troops are eliminated (regardless of who initiated combat), the players win.
- If Volkare loses at least twice as many tokens from his army as there are players in the game, he's slowed down: his Round Order token turns face down, and next time it's his turn to play, he just flips it back up and his turn is over (no card reveal). Excess kills beyond that threshold don't carry over to future turns.

## Not modeled by this app

Same boundary as Volkare's Return — see that doc's equivalent section. This app narrates card-triggered implications only; it never simulates the map, Volkare's literal position, or combat resolution.

That includes the portal win. The app cannot know whether Volkare is next to or on the portal space, so it cannot declare the "enters the portal, then moves again" loss itself. The turn log stays short and does not repeat this on every card; the Volkare tutorial's last step carries the reminder instead (issue #380). The board check is the player's to make: an Action wins for him if he is already on the portal; a Spell wins if he is already on it or next to it. When that happens at the table, the game is over — stop playing Volkare's turns and score the game in the Score Calculator with Volkare not defeated (Outcome: Lost). The app's own automatic loss (see "Frenzy (deck exhausted)") only covers the case where his deck has no movement card left. The rulebook's tip for this situation (p.17, "A Few Tips"): once Volkare has reached the portal, the players must keep attacking him so his Round Order token stays face down — if he gets to play a turn and reveals a green, white or blue card, they lose.

## Scenario end (either)

- Volkare enters the portal and then performs another move → **players lose**.
- The entirety of Volkare's army is destroyed → **players win**. Every player may then take one last turn to finish scoring (optional — the rulebook also just says "rejoice in the victory" if you don't care about the score).

### Outcome (Won/Lost)

Won iff Volkare's entire army was destroyed before he could move again after entering the portal; Lost otherwise.

## Scoring

Same shape as Volkare's Return — defeating Volkare is the real goal, scoring is a secondary "how well did you do" measure:

1. Base: take the lowest Fame of all players (in solo, just your own Fame).
2. Apply Standard Achievements Scoring — best player in each category (most Wounds for Greatest Beating), no Titles.
3. +5 points for each conquered city. (Conquering cities isn't a goal of this scenario, unlike Volkare's Return's +20/city — see `volkares-return.md`.)
4. If Volkare was defeated, compute a separate **Volkare combat bonus** and add it to the total from steps 1–3:
   - Start from 30 / 40 / 50 points for Daring / Heroic / Legendary Combat Level.
   - +2 points for each card still left in Volkare's deck.
   - Multiply *that bonus only* by 1 / 1.5 / 2 for Fair / Tight / Thrilling Race Level.

   The multiplier applies solely to this Volkare-combat bonus (base value + per-card bonus) — it does **not** multiply the Fame/Achievements/city-conquest total from steps 1–3. Identical mechanic to Volkare's Return (see `volkares-return.md`), just with this scenario's own base-bonus/city-bonus numbers.
