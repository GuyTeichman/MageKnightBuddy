# Volkare's Quest

Source: `Mage-Knight-Board-Game-Ultimate-Edition-Expansion-Rule-Books-September-2018.pdf` (The Lost Legion expansion), pages 15–17.

Playable **solo or cooperative** (1 to 4 players) — Volkare himself replaces the Dummy Player, same as in Volkare's Return (see `volkares-return.md`), but here he's heading for a portal rather than a city. In the app: the Dummy Player tab's **Volkare** mode narrates his turns (see "Course of the Game" below), and the Score Calculator scores the scenario (`VolkaresQuestScoring`).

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

(Solo column shown since that's this app's current scope — the full solo / 2 / 3 / 4-player table is in "Full difficulty table" below.)

## Setup

- Map: predefined shape with Volkare's Camp on the opposite side from the portal tile. Tiles are face down except Volkare's Camp, the portal tile, and the three tiles adjacent to it.
- Countryside tiles: 8, 9, 11, or 12 (solo/2/3/4 players).
- Core city tiles: 2, 2, 3, or 3 (in addition to Volkare's Camp).
- Core non-city tiles: 4, 3, 4, or 3.
- City levels: per the Combat Level table above.
- Volkare replaces the Dummy Player, but unlike the Dummy Player he counts toward the number of players: the Source gets one more die and the Unit offer one more Unit than usual, so the rulebook's totals are **number of real players + 3** for each (the usual count is players + 2).
- Cards/Skills: remove the four competitive Spells (109–112); use cooperative interactive Skills instead of competitive ones. In solo, one other Hero is chosen at random — add one of that Hero's Skills to the Common Skill offer after each of your Level Ups.
- Volkare's deck: the 16 Basic Action cards of a Hero not in play, plus the 4 removed competitive Spells, plus Wounds per the Race Level table, shuffled together.
- Fearful Units: per the Race Level table, that many Unit-offer slots are marked at the start of the game with a crystal of a distinct basic color (colors don't matter, just which slots are marked); the first Units revealed each Round fill the marked slots first. Whenever a Wound is revealed from Volkare's deck, roll Volkare's mana die — if a marked slot of the rolled color still holds a Unit, remove that Unit from the game (scared off; unlike Volkare's Return, no token is added to Volkare's army when this happens). That slot stays empty until the next Round.

## Course of the Game

Source: same PDF, p.16. Extracted for the Dummy Player tab's Volkare mode — see `docs/context-dummy-player.md`'s **Volkare Session** entry and [ADR-0004](../adr/0004-volkare-narrates-cards-not-simulates-board.md) for how much of this the app actually simulates (short answer: none of the board/combat parts below — only the card-triggered procedural instructions).

### Tactic selection

Same as Volkare's Return — see `volkares-return.md`'s "Tactic selection".

### Volkare's figure

- Volkare's figure moves across the map. The space he stands on is not a safe space: a player who moves onto it ends their move there at once, and that counts as an attack on Volkare (see "Attack or cooperative attack on Volkare").
- **The portal closes**: the moment Volkare moves to a space 3 spaces from the portal, the Council of the Void closes the portal. Any player standing on the portal space at that moment is out of the game. From then on the portal space works like any other space - only one player may be on it, and Volkare can be attacked there.

Source: Expansion Rule Books p.16 (The Lost Legion, Volkare's Quest, "Volkare's Figure").

### Volkare's turn

- Reveal the top card of Volkare's deck; it determines his action this turn.
- **Wound card**: Volkare makes camp — he does not move. Roll Volkare's mana die. If a Unit-offer slot marked with the rolled color still holds a Unit, remove it from the game (it's scared off; **unlike Volkare's Return, no army token is added**). That slot stays empty until the next Round.
- **Non-Wound card (Action or Spell), any color — red included**: first look at the Source. If it holds one or more dice of the card's color, reroll one of them. During the day only, if no die of that color is there but a gold die is, reroll the gold die instead. A Spell rerolls only one die, even though it acts twice. This happens on every non-Wound card, whether or not Volkare then moves — a red card still triggers it. Same rule as Volkare's Return (p.13). A Wound card never rerolls a Source die (it rolls Volkare's own mana die instead, above). The rule gives no fallback at night, or when neither a matching die nor (by day) a gold die is in the Source; read literally, nothing is rerolled then.
- **Green, blue, or white Action card**: move Volkare one space in the direction shown for that color on the Volkare's Quest scenario card (the card is attached to the map at setup so its picture matches the map's orientation — p.15; the arrows are in "Scenario card (p.16 picture)" below, verified against the card scan in the TTS mod). He does not pick between directions or steer toward the portal — he just follows the printed direction. While moving:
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

**Greatest Quester (optional).** If Quest cards were added to this game, also add 1 point per quest point (Apocalypse Dragon rulebook pp.12 and 43; no Title in solo). Quest cards may be used in any scenario, so the Score Calculator always offers this input, default 0 — see `solo-scoring-overview.md`.

## Full difficulty table (solo and 2–4 players)

Source: same PDF, p.15. Every cell re-read from the page.

The two axes are **independent** — any Combat level can be combined with any Race level. The printed values are **suggestions**: you may interpolate or extrapolate them for difficulties between, below or above the printed levels. "Volkare's level" feeds his army table in `volkare-combat.md` (levels above 15: halve the level, double the tokens).

| Combat level | City levels: solo / 2 / 3 / 4 players | Volkare's level: solo / 2 / 3 / 4 players |
|---|---|---|
| Daring | 3 / 4 / 4 / 5 | 8 / 14 / 20 / 26 |
| Heroic | 4 / 4 / 5 / 5 | 10 / 18 / 26 / 34 |
| Legendary | 4 / 5 / 5 / 6 | 14 / 26 / 38 / 50 |

| Race level | Wounds in Volkare's deck: solo / 2 / 3 / 4 players | Fearful Units: solo / 2 / 3 / 4 players |
|---|---|---|
| Fair | 20 / 20 / 20 / 20 | 1 / 2 / 3 / 4 |
| Tight | 16 / 16 / 16 / 16 | 2 / 3 / 4 / 5 |
| Thrilling | 12 / 12 / 12 / 12 | 3 / 4 / 5 / 6 |

(Volkare's level here grows by 6, 8 and 12 per extra player for Daring, Heroic and Legendary.)

## Predefined map shape (p.15 diagrams)

Source: the four map diagrams on p.15 (solo, 2, 3 and 4 players), transcribed from renders at zoom 4–7. The diagrams draw face-down tiles by their backs: green = countryside, brown = Core. Volkare's Camp is drawn as a green tile too (the same green tile pictured as "Volkare's Camp Tile" on p.7), sitting next to the scenario card. **Unverified - check against the physical setup**: the positions below are read off small pictures, though the tile counts agree exactly with the printed setup text (see the check after the tables).

**How to read the grids.** The map is a diagonal band running from the portal starting tile at the **lower left** to Volkare's Camp at the **upper right**. Tiles are given in a skewed grid:

- moving **up one table row** = one tile toward the **upper right** (along the band, toward the camp);
- moving **right one table column** = one tile to the **right and slightly down** (across the band).

Two tiles are adjacent if they differ by one row, by one column, or by one row up **and** one column left (the band's third tile direction). Legend: **P** = portal starting tile (face up), **u** = face-up tile next to the portal, **c** = face-down countryside tile, **C** = face-down Core tile, **V** = Volkare's Camp (face up, with the scenario card laid beside it), blank = no tile.

**Solo**

| row \ col | 0 | 1 | 2 | 3 |
|---|---|---|---|---|
| +3 | C | **V** | | |
| +2 | C | C | C | |
| +1 | c | C | C | |
| 0 | c | c | c | |
| −1 | u | u | c | |
| −2 | | **P** | u | |

**2 players** — the same shape as solo; only the tile at row +1, column 1 is countryside instead of Core.

| row \ col | 0 | 1 | 2 | 3 |
|---|---|---|---|---|
| +3 | C | **V** | | |
| +2 | C | C | C | |
| +1 | c | c | C | |
| 0 | c | c | c | |
| −1 | u | u | c | |
| −2 | | **P** | u | |

**3 players** — the band is one column wider.

| row \ col | 0 | 1 | 2 | 3 |
|---|---|---|---|---|
| +3 | C | **V** | | |
| +2 | C | C | C | |
| +1 | c | c | C | C |
| 0 | c | c | c | C |
| −1 | u | u | c | c |
| −2 | | **P** | u | c |

**4 players** — the same shape as 3 players; only the tile at row 0, column 3 is countryside instead of Core.

| row \ col | 0 | 1 | 2 | 3 |
|---|---|---|---|---|
| +3 | C | **V** | | |
| +2 | C | C | C | |
| +1 | c | c | C | C |
| 0 | c | c | c | c |
| −1 | u | u | c | c |
| −2 | | **P** | u | c |

**Check against the setup text.** Counting the diagrams: face-down countryside 5 / 6 / 8 / 9, face-down Core 6 / 5 / 7 / 6, plus three face-up tiles next to the portal. The text's tile counts are countryside 8 / 9 / 11 / 12 and Core (city + non-city) 2+4 / 2+3 / 3+4 / 3+3 = 6 / 5 / 7 / 6. These match exactly if the **three face-up tiles next to the portal come out of the countryside count** — so: place the portal tile, reveal three countryside tiles around it, and fill the rest face down. The rulebook does not say which Core positions hold the city tiles (nor that cities go anywhere in particular), so presumably the Core tiles are shuffled and placed at random — **Unverified**.

## Setup details

Source: same PDF, p.15. These complete the "Setup" section above.

- Unless stated otherwise, the general Volkare rules apply — `volkare-combat.md`.
- Volkare **counts towards the number of players** (unlike the Dummy Player): one extra die in the Source and one extra Unit in the offer — the rulebook gives the totals as **number of real players + 3** for each.
- Attach the Volkare's Quest **scenario card** to the map so its picture is oriented exactly like the map. In the p.15 diagrams the card lies just beyond Volkare's Camp at the top of the band, tilted to follow the band's angle.
- Use Volkare's large token and put **one mana die** on it.
- Volkare's level (from the difficulty table) is the size of his army: deal that many enemy tokens, per the army table in `volkare-combat.md`, **face down** next to his token. At a very high level you may hold some back so enough tokens remain for the map, and give them to him before the first encounter.
- **Shuffle Volkare's deck very well** so Wounds and Spells don't bunch together; put it next to his token.
- Put Volkare's figure on the Volkare's Camp space.
- **Unit offer**: Units added during a Round (Norowas' *Bonds of Loyalty* Skill, or the White City's interaction) never go into marked (fearful) slots, so never have a colour. **Volkare's Camp tile does not count as a Core tile for Unit dealing**: no Elite Units go into the offer until another Core tile is revealed.

## Combat edge rules (p.16)

Source: same PDF, p.16. These complete "A player attacked by Volkare", "Attack or cooperative attack on Volkare" and "Combat outcome" above.

- **Withdrawal after an attack**: whether the player fought or retreated, if Volkare **ends his turn on the player's space**, the player must withdraw to any safe adjacent space except the one Volkare came from, moving there free of charge. If Volkare ends his turn elsewhere — he attacked via a red card (he never moves onto the target's space), or he passed through the player's space during a Spell's double move — the player does not withdraw. With a Spell's double move, if the first move causes a combat and Volkare then moves on, the attacked Hero does not withdraw.
- **Retreat Wounds**: 2 during the first Day or Night, 3 during the second, 4 during the third — the same numbers as Volkare's Return.
- **Attacking Volkare**: Volkare himself joins the fight (his own attack, `volkare-combat.md`). After such an assault you return to the space you attacked from.
- **Slowing him down**: the "at least twice as many tokens as there are players" threshold counts regardless of who started the combat. If his Round Order token is already face down, it stays face down (it isn't flipped twice).
- **Set-aside kills**: if a combat kills fewer tokens than that threshold, the killed tokens may be **set aside**. If another player attacks Volkare before he next moves, add the set-aside tokens to what that player kills (towards the threshold). The set-aside tokens are discarded when it is Volkare's turn to play. So if the players together kill twice as many of his troops as there are players before Volkare plays, he misses his next turn.
- **No carry-over**: kills beyond the threshold do not carry over to later turns; to slow him down again the players must eliminate a new set of tokens.
- **After a win** (p.17): if you want a score, every player may play one more turn — for some players this just means flipping their Round Order token face up.

## Designer tips (p.17, "A Few Tips")

Source: same PDF, p.17. Strategy advice, not rules, but several points state how the scenario is meant to work:

- **Fixed strength.** Unlike Volkare's Return, Volkare's army never grows here: scared-off Units add no gray tokens (see "Volkare's turn").
- **Predictable path.** He follows the scenario card's arrows and ignores the map, so his route to the portal takes about the same number of turns every game. Players cannot delay him by where they place new map tiles.
- **Enough cards by design.** His deck should always hold enough cards for him to win. If he runs out before reaching the portal and making his final move, the book assumes the players made a mistake (this app's handling: "Frenzy (deck exhausted)" above).
- **Cities are not the goal.** The cities are low level and only worth +5 each, but conquering them can still help with levels and strong Units.
- **Pace.** He moves fast, more so at a tighter Race level. It can pay to play even good cards sideways, to finish the Round sooner and give him one turn fewer. In a cooperative game one player may choose to skip playing the rest of their hand and end the Round sooner, once everyone else is ready to take their last turn.
- **Intended strategy.** Level up and gather strength while staying out of his way, then get back to him before he enters the portal. Timing matters more than army size. Good movement cards let you spend longer at the Core-tile sites; plan the way back in advance and leave some sites unconquered so you can level and recruit on the return trip.
- **Keep strength for the fight.** Beating his army may take several turns, even at a low Combat level. If one big fight fails to kill all his tokens and your hand and deck are then empty, you lose.
- **Once he is at the portal** you must keep attacking him so his Round Order token stays face down; if he gets a turn and reveals a green, white or blue card, the players lose.
- **Attacking alone** is allowed, but a cooperative assault is strongly advised at least for the first encounter.

## Scenario card (p.16 picture)

Source: the Volkare's Quest scenario card as pictured on p.16 (and, partly hidden, on p.3), verified against the full-size card scan in the TTS mod (issue #383): the arrows and every icon row below match.

The card's map picture has Volkare's Camp (circled in red) at the **top centre**, with the map extending down and to both sides. Three arrows leave the camp. Read **relative to the card held upright** (title at the top):

| Card colour | Arrow direction on the card |
|---|---|
| **Green** | **down and to the left** (steeply) |
| **White** | **down and to the right** |
| **Blue** | **down and to the right**, drawn side by side with the white arrow and parallel to it |

Because the card is attached to the map with its picture oriented like the map, these arrows give Volkare's direction for each colour on the real map — all of them lead from the camp toward the portal side. White and blue point the **same way**: on the full-size scan the card's hexes are pointy-topped, and both arrows run about 26–30° off vertical, which is the down-right hex direction for both (the next hex directions are straight sideways or down-left, nowhere near either arrow). Red has no arrow — a red card triggers an attack, not a move.

Icon rows on the card, top to bottom (read from the picture):

1. **Wound card** → roll his die → a marked Unit in the offer is removed (no grey token, unlike Volkare's Return's card).
2. **Green / white / blue Action** → reroll a Source die → move.
3. **Red Action** → reroll a Source die → attack.
4. **Spell** → reroll a Source die → twice move-or-attack.
