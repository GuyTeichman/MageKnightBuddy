# Volkare's Return

Source: `Mage-Knight-Board-Game-Ultimate-Edition-Expansion-Rule-Books-September-2018.pdf` (The Lost Legion expansion), pages 12–14.

Two variants: **Epic** (p.12) and **Blitz** (p.14, shorter). Both are playable **solo or cooperative** (1 to 4 players) — Volkare himself replaces the Dummy Player in this scenario. In the app: the Dummy Player tab's **Volkare** mode narrates his turns (see "Course of the Game" below), and the Score Calculator scores it (`VolkaresReturnScoring`; Epic and Blitz score the same way).

## Scenario difficulty (chosen before setup)

Difficulty here is two independent axes, chosen before setup, that scale everything else:

- **Combat Level** (Daring / Heroic / Legendary) — how tough Volkare and the city are.
- **Race Level** (Fair / Tight / Thrilling) — how much pressure/time-crunch Volkare exerts.

### Epic

| Combat level | City level (solo) | Volkare's level (solo) |
|---|---|---|
| Daring | 4 | 5 |
| Heroic | 6 | 8 |
| Legendary | 10 | 12 |

| Race level | Wounds in Volkare's deck (solo) | Indecisive Units (solo) |
|---|---|---|
| Fair | 18 | 1 |
| Tight | 15 | 2 |
| Thrilling | 12 | 3 |

(Solo column shown here since that's this app's current scope. The full solo / 2 / 3 / 4-player tables for both Epic and Blitz are in "Full difficulty tables" below.)

### Blitz — same as Epic except

- Time limit: two days and two nights (4 rounds) instead of six.
- Fewer Countryside tiles; same map shape.
- All Blitz Conquest rules apply: one more die in the Source and one more Unit in the offer, start with 2 Reputation and 1 Fame, +1 Fame per level gained. **Open question:** p.14 does not say whether Blitz's extra die/Unit stacks with the one Volkare already adds by counting as a player (which would make real players + 4 of each); the Epic setup's printed total (real players + 3) is the only total the rulebook gives.
- Its own (lower) difficulty table:

| Combat level | City level (solo) | Volkare's level (solo) |
|---|---|---|
| Daring | 3 | 4 |
| Heroic | 4 | 6 |
| Legendary | 5 | 8 |

| Race level | Wounds in Volkare's deck (solo) | Indecisive Units (solo) |
|---|---|---|
| Fair | 16 | 1 |
| Tight | 13 | 2 |
| Thrilling | 10 | 3 |

## Setup (Epic; Blitz is the same shape with fewer tiles)

- Map: Open, limited to 4 columns; Volkare's Camp is the leftmost starting tile.
- Volkare replaces the Dummy Player, but unlike the Dummy Player he counts toward the number of players: the Source gets one more die and the Unit offer one more Unit than usual, so the rulebook's totals are **number of real players + 3** for each (the usual count is players + 2).
- Cards/Skills: remove the four competitive Spells (109–112); use cooperative interactive Skills instead of competitive ones. In solo, one other Hero is chosen at random — add one of that Hero's Skills to the Common Skill offer after each of your level-ups.
- Volkare's deck: the 16 Basic Action cards of a Hero not in play, plus the 4 removed competitive Spells, plus Wounds per the Race Level table, shuffled together.
- Some Units in the Unit offer are "indecisive" (count per the Race Level table) and may join Volkare instead of the player.

## Scenario end (any of)

- Volkare enters the city before it's conquered → **players lose**.
- Volkare attacks an already-conquered city twice without defense → **players lose**.
- Round 6 (Epic) / Round 4 (Blitz) ends with Volkare's army not fully destroyed → **players lose**.
- Volkare's entire army is destroyed → **players win**.

### Outcome (Won/Lost)

Won iff Volkare was defeated — the same yes/no already needed for the Volkare combat bonus in scoring (step 4 below); Lost on any of the other three end conditions. No separate input needed.

## Scoring

The rulebook is explicit that the real goal is just to defeat Volkare — scoring is a secondary "how well did you do" measure, using the same shape as other cooperative scenarios:

1. Base: take the lowest Fame of all players (in solo, just your own Fame) — Expansion Rule Books p.14.
2. Apply Standard Achievements Scoring — best player in each category, no Titles (in solo, just your own totals, same as Solo Conquest).
3. +20 points if the city was conquered.
4. If Volkare was defeated, compute a separate **Volkare combat bonus** and add it to the total from steps 1–3:
   - Start from 30 / 40 / 50 points for Daring / Heroic / Legendary Combat Level.
   - +2 points for each card still left in Volkare's deck.
   - Multiply *that bonus only* by 1 / 1.5 / 2 for Fair / Tight / Thrilling Race Level.

   The multiplier applies solely to this Volkare-combat bonus (base value + per-card bonus) — it does **not** multiply the Fame/Achievements/city-conquest total from steps 1–3.

**Greatest Quester (optional).** If Quest cards were added to this game, also add 1 point per quest point (Apocalypse Dragon rulebook pp.12 and 43; no Title in solo). Quest cards may be used in any scenario, so the Score Calculator always offers this input, default 0 — see `solo-scoring-overview.md`.

## Course of the Game

Source: same PDF, p.13. Extracted for the Dummy Player tab's Volkare mode — see `docs/context-dummy-player.md`'s **Volkare Session** entry and [ADR-0004](../adr/0004-volkare-narrates-cards-not-simulates-board.md) for how much of this the app actually simulates (short answer: none of the board/combat parts below — only the card-triggered procedural instructions).

### Tactic selection

- Solo: the player always chooses first; Volkare then takes a random Tactic from those remaining. At the end of each Day/Night, remove the Tactic card the player used from the game — the Tactic Volkare used is never removed.
- Coop: same pick order (players choose first as a group, Volkare then takes a random Tactic from those remaining), but **no Tactic is ever removed from the game** — this is a genuinely different rule from Solo, not the same removal rule with a different actor. (Verified against `Mage-Knight-Board-Game-Ultimate-Edition-Expansion-Rule-Books-September-2018.pdf` p.13's separate "Tactic Selection (for solo game)"/"Tactic Selection (for coop game)" call-outs — an earlier version of this doc collapsed both into one removal bullet, which was wrong.)

### Volkare's turn

- Reveal the top card of Volkare's deck; it determines his action this turn.
- **Wound card**: Volkare makes camp and his army rests — he does not move. Roll Volkare's mana die. If a Unit-offer slot marked with a crystal of the rolled color still holds a Unit, remove it from the game (it joins Volkare's army — add one gray enemy token to it) and that slot stays empty until the next Round.
- **Non-Wound card (Action or Spell), any color**: look at the Source — if there's a die of the matching color, reroll one of them (during the day, if there's no die of that color but there is a gold die, reroll the gold one instead). Then Volkare moves, per whichever movement phase is currently active (below).

### Movement — Exploring phase (from the start of the game until the city tile is revealed)

- **Green, blue, or white Action card**: move Volkare one space in that color's direction, printed on the Volkare's Return scenario card (directions transcribed in "Scenario card" below). His figure ignores terrain and other map contents; if the move leads to an unexplored area, reveal the top tile from the stack first, then move him onto it; he never moves off the map shape.
- If a Hero figure occupies the space Volkare moves to, that Hero is attacked; unless completely defeated, Volkare stays on the new space and the Hero must withdraw (see "A player attacked by Volkare" below).
- **Green, blue, or white Spell card**: behaves as if two Action cards of that color were revealed consecutively (Volkare moves twice), but only one die is rerolled. A double move can trigger combat with two different Heroes if both are in the way.
- **Red Action card**: Volkare does not move. Instead he looks for a Mage Knight to fight — if any figure is on a neighboring space, he attacks it (the one with the most Fame if there's a choice, ties broken by earlier Round Order). Unlike movement-triggered combat, Volkare does not move onto the attacked player's space, and that player never has to withdraw afterward.
- **Red Spell card**: same as a red Action card, but if no one is adjacent, Volkare looks two spaces away instead. Even if he ends up attacking a player two spaces away, he returns to his original space once combat is over.

### Movement — Race for the City phase (once the city, i.e. the last tile, is revealed)

Works the same as Exploring, except:

- Volkare always moves in whichever way gets him closer to the city — never staying the same distance or moving away. Distance is measured directly, even through unrevealed tiles (he moves through virtual spaces as if a tile were there, without actually revealing new tiles anymore).
- If Volkare has a choice of two spaces that both get him closer, the card's color picks between them (whichever direction is closer to that color's printed direction).
- **Red Action or Spell cards now move him too** — handled exactly like a blue Action/Spell card, except a red Source die is rerolled instead of blue. Volkare no longer stops to look for players to fight in this phase.

### Movement — Battle for the City phase (Volkare is standing next to the city and has to move)

A non-Wound card reveal triggers an attack on the city:

- **City not yet conquered by players**: its gates open to Volkare, he marches in, and the scenario is lost.
- **City conquered, but players aren't present/willing to defend it yet**: Volkare destroys the city walls and plunders its vicinity instead of moving. The City card flips face down; from then on, no interaction (recruiting or its special option) is allowed there, and players who helped conquer it lose the hand-limit increase for being in/near it. If this happens again (city plundered, no one defends), Volkare takes over the city and wins.
- **City defended**: combat resolves per the standard Volkare-combat rules (`volkare-combat.md`, including "Cooperative defense"). If Volkare loses fewer tokens than there are real players, the defense failed and he takes the city (loss). If he loses at least one token per real player, he's fended off and must retreat to the space 2 spaces from the city, opposite the direction he attacked from; his next turn resumes the same reveal-a-card rules.

### Frenzy (out of cards)

- If Volkare's deck runs out before the scenario ends, discards are **not** reshuffled back in. On every subsequent turn, he plays as if a Spell card had been revealed (moves/attacks twice), treated as blue for choosing direction — but no die is rerolled while frenzied.
- Combined with the phase rules above (no separate Frenzy rule covers it): once the city is revealed, a frenzied turn is a blue Spell in the Race for the City / Battle for the City phases — two moves toward the city, blue only breaking a tie between two equally-close spaces, and the Battle for the City if he's already next to it.

### End of the Round

- Volkare never announces End of Round. When a player announces it, other players get one more turn each; Volkare does not. His deck is never reshuffled — the next Round just keeps revealing one card on each of his turns.

### A player attacked by Volkare

If a single player is attacked outside a city (via a red card, or because Volkare entered their space), they choose:

- **Retreat**: no combat (and they don't take their turn in advance) — they just take Wounds to hand: 2 during the first Day/Night, 3 during the second, 4 during the third.
- **Fight**: they fight the entirety of Volkare's army and his token, per the standard Volkare-combat rules (`volkare-combat.md`, "Volkare attacks a player"), including the choice of whether to attend that combat fully.

Whether fighting or retreating, if Volkare ends his turn on the player's space, that player must withdraw to any safe adjacent space except the one Volkare came from (moved there for free). If Volkare ends up elsewhere, no withdrawal is required.

### Attack or cooperative attack on Volkare

A player or players may also attack Volkare using the standard attacking-Volkare rules (`volkare-combat.md`, "Assaulting Volkare" and "Cooperative assault on Volkare"). Volkare is never moved or slowed down as a result. The scenario's intended flow is for the first fight with Volkare to happen as a (cooperative) defense of the city, though attacking him proactively is possible.

### A Few Tips (p.14)

Strategy advice printed with the scenario (not rules), useful for understanding its intended pacing:

- **Hurry**, especially at a higher Race level. Playing even good cards sideways can be worth it to
  give Volkare one turn fewer; in a cooperative game one player may skip playing the rest of their
  hand and end the Round early, if everyone else is ready for their last turn.
- **Don't overdo the speed**: you must become strong enough to conquer the city **and** then hold off
  Volkare. In particular, don't let the third Night end before (or just as) Volkare reaches the city
  gates.
- **Timing is everything**: watch Volkare's progress and aim to be at your strongest when he arrives.
  Arriving right after you conquered the city is bad; so is running out of deck and discarding good
  cards while you wait for him (remember you must play or discard at least one card each turn).
- Expect **more than one battle** to defeat him; a first encounter at the end of the last Night may
  leave too little time and power to finish him.
- **Choose where to reveal the city** (it is the last tile): not too early, since Volkare then heads
  straight for it, but conquer it in time - certainly before the last Night, since fighting both the
  city and Volkare in the last Night is unlikely to work. Place it so you have enough time before he
  arrives.
- **Cooperative game**: cooperation matters more than usual - the city level is high and is easier to
  take together. Agree where to reveal the city so at least two or three of you can join a cooperative
  assault.
- (p.13, end of "Attack or Cooperative Attack on Volkare") Attacking Volkare alone can be very hard,
  but if most of his troops are already destroyed, going out to meet him instead of waiting at the
  city can be a sensible choice.

## Not modeled by this app

Actual combat resolution (fighting Volkare's army, the Retreat/Fight choice's consequences, city-defense combat outcomes) and full board/map state (Volkare's literal position, tile adjacency, Source dice contents, Unit-offer contents) stay entirely player-managed at the physical table. The Dummy Player tab's Volkare mode only narrates what a revealed card means procedurally — see `docs/context-dummy-player.md`'s **Volkare Session** entry — it never resolves combat or tracks the map.

## Full difficulty tables (solo and 2–4 players)

Source: same PDF, p.12 (Epic) and p.14 (Blitz). Every cell re-read from the page.

The two axes are **independent** — any Combat level can be combined with any Race level. The rulebook stresses that even the lowest combination is a highly challenging game, and that the printed values are **suggestions**: you may interpolate or extrapolate them to make difficulties between, below or above the printed levels.

"Volkare's level" is the number fed into his army table (`volkare-combat.md`, "Volkare's army by level") — levels above 15 use the halve-the-level, double-the-tokens rule there.

### Epic (p.12)

| Combat level | City level: solo / 2 / 3 / 4 players | Volkare's level: solo / 2 / 3 / 4 players |
|---|---|---|
| Daring | 4 / 6 / 8 / 10 | 5 / 10 / 15 / 20 |
| Heroic | 6 / 9 / 12 / 16 | 8 / 16 / 24 / 32 |
| Legendary | 10 / 14 / 18 / 22 | 12 / 24 / 36 / 48 |

| Race level | Wounds in Volkare's deck: solo / 2 / 3 / 4 players | Indecisive Units: solo / 2 / 3 / 4 players |
|---|---|---|
| Fair | 18 / 18 / 18 / 18 | 1 / 2 / 3 / 4 |
| Tight | 15 / 15 / 15 / 15 | 2 / 3 / 4 / 5 |
| Thrilling | 12 / 12 / 12 / 12 | 3 / 4 / 5 / 6 |

### Blitz (p.14)

| Combat level | City level: solo / 2 / 3 / 4 players | Volkare's level: solo / 2 / 3 / 4 players |
|---|---|---|
| Daring | 3 / 4 / 5 / 6 | 4 / 8 / 12 / 16 |
| Heroic | 4 / 6 / 8 / 10 | 6 / 12 / 18 / **26** |
| Legendary | 5 / 8 / 11 / 14 | 8 / 16 / 24 / 32 |

| Race level | Wounds in Volkare's deck: solo / 2 / 3 / 4 players | Indecisive Units: solo / 2 / 3 / 4 players |
|---|---|---|
| Fair | 16 / 16 / 16 / 16 | 1 / 2 / 3 / 4 |
| Tight | 13 / 13 / 13 / 13 | 2 / 3 / 4 / 5 |
| Thrilling | 10 / 10 / 10 / 10 | 3 / 4 / 5 / 6 |

The Blitz Heroic 4-player Volkare level is **printed as 26**, although every other Volkare-level row is the solo value times the player count (Heroic: 6 / 12 / 18 would continue to 24). It is reproduced as printed; it may be a misprint for 24. The Wounds column does not change with player count in either variant.

## Setup details

Source: same PDF, p.12 (Epic) and p.14 (Blitz).

### Map tiles (solo / 2 / 3 / 4 players)

| | Epic (p.12) | Blitz (p.14) |
|---|---|---|
| Map shape | Open, limited to 4 columns, Volkare's Camp as the leftmost of the starting tiles | same as Epic |
| Countryside tiles | 7 / 8 / 10 / 12 (in addition to Volkare's Camp) | 5 / 6 / 8 / 10 (in addition to Volkare's Camp) |
| Core non-city tiles | 1 / 2 / 3 / 4 | 1 / 1 / 2 / 3 |
| Core city tiles | 1, always at the **bottom** of the tile stack | 1, always at the bottom of the tile stack |
| City level | from the difficulty table | from the difficulty table |

The p.12 picture shows the starting position: the portal starting tile at the left edge, Volkare's Camp tile on its upper-left side (the leftmost starting tile), two face-up countryside tiles to its right, and the scenario card laid beside the portal at the left edge of the map. Pale tile outlines extending up and to the right mark where the open, 4-column map may grow. (Read from the picture; the exact placement of the camp relative to the portal is **Unverified - check the physical component**.)

Blitz also brings in all the Blitz Conquest rules (one more die and one more Unit than usual, start with 2 Reputation and 1 Fame, +1 Fame per level gained) and a four-Round limit — see "Blitz" above, including the open question of whether that extra die/Unit stacks with Volkare's own.

### Volkare (p.12)

- Unless stated otherwise, the general Volkare rules apply — `volkare-combat.md`.
- Volkare replaces the Dummy Player, but **unlike the Dummy Player he counts towards the number of players**: the Source has one extra die and the Unit offer one extra Unit — the rulebook gives the totals as **number of real players + 3** for each.
- Attach the Volkare's Return **scenario card** to the map so that its picture is oriented exactly like the map (see the p.12 picture). The card summarises his play (see "Scenario card" below).
- Use Volkare's large token and put **one mana die** on it.
- Deal **as many enemy tokens as Volkare's level** says (army table: `volkare-combat.md`), **face down**, next to his token. At a very high level you may hold some back so enough tokens remain for the map; give them to him before the first encounter.
- Volkare's deck: 16 Basic Action cards of a Hero who is not playing, the 4 interactive (competitive) Spells removed from the Spell deck, and Wounds per the difficulty table. **Shuffle it very well** so Wounds and Spells don't bunch together; put it next to his token.
- Put Volkare's figure on the Volkare's Camp space. **The camp space has no effect in this scenario** (it is just his starting point).

### Unit offer — indecisive Units (p.12)

- Some Units in the offer are "indecisive" and may join Volkare. The difficulty table gives how many.
- Take that many crystals of **different** basic colours from the bank (which colours doesn't matter) and mark the **first** that-many slots of the Unit offer with them. Each marked slot keeps its colour for the whole game.
- When Units are revealed at the start of each Round, the first ones fill the marked slots; the rest are unmarked.
- Units added during a Round (Norowas' *Bonds of Loyalty* Skill, or the White City's interaction) never go into marked slots, so they never have a colour.
- **Volkare's Camp tile does not count as a Core tile for Unit dealing**: no Elite Units go into the offer until another Core tile is revealed.

## Course of the game: extra rulings

Source: same PDF, pp.13–14. These complete the "Course of the Game" section above.

- **Volkare's space is not safe** (p.13, "Volkare's Figure"). A player who moves onto it ends their move immediately, and that counts as an attack on Volkare ("Attack or cooperative attack on Volkare").
- **Exploring phase, off the map shape**: Volkare always moves. If the move would leave the map shape, move him in the **closest direction that doesn't** leave it.
- **Exploring phase, Spell double move**:
  - If the first of the two moves reveals the city, the second move already follows the Race for the City rules.
  - If the first move causes a combat and Volkare then moves on, the attacked Hero does **not** withdraw.
- **Race for the City, Spell**: the two moves may go in different directions.
- **Race for the City, Wound card**: Volkare still rests (and recruits — removes a marked Unit and gains a grey token) on a Wound, as in the other phases.
- **Battle for the City, after being fended off**: he moves one space away from the city, opposite the direction he attacked from (ending 2 spaces from the city). On later turns the same rules apply, so it takes **two Action cards or one Spell** before he attacks the city again. It does not matter which players eliminated the tokens that fended him off.
- **Battle for the City, Spell**: evaluate each of the two steps separately. In one turn Volkare can, for example, move next to the city and then attack it; plunder the city and then win by attacking it again; or attack, be fended off, and immediately move back adjacent to the city.
- **Wound card**: the grey token added to his army is always grey, whatever Unit was removed from the offer (to keep things simple).
- **A player attacked by Volkare**: the Retreat/Fight choice applies to an attack **outside a city**. In a city, the Battle for the City rules (and cooperative defense, `volkare-combat.md`) apply.
- **After a win** (p.14): if you want a score, every player may then play one more turn — for most players this just means flipping their face-down Round Order token back up. Otherwise, just enjoy the victory.

## Scenario card (p.13 picture)

Source: the Volkare's Return scenario card as pictured on p.13 (and, smaller, on p.3), verified against the full-size card scan in the TTS mod (issue #383): the arrow directions and every icon row below match.

The card's map picture has Volkare's Camp (circled in red) at its **lower-left**, with the map extending up and to the right. Three arrows leave the camp. Read **relative to the card held upright** (title at the top):

| Card colour | Arrow direction on the card |
|---|---|
| **Green** | straight to the **right** (horizontal) |
| **Blue** | **up and to the right** (roughly 60° above horizontal) |
| **White** | **up and slightly to the left** (a little left of vertical) |

Because the card is attached to the map with its picture oriented like the map (Setup), these arrows give Volkare's Exploring-phase direction for each colour on the real map. Red has no arrow — a red card triggers an attack, not a move, in the Exploring phase.

Icon rows on the card, top to bottom (read from the picture):

1. **Wound card** → roll his die → a marked Unit in the offer is removed, and a grey enemy token is added.
2. **Green / white / blue Action** → reroll a Source die → move.
3. **Red Action** → reroll a Source die → attack.
4. **Spell** → reroll a Source die → twice move-or-attack.
5. Below a line, with a **revealed city** icon: **any Action card** → reroll a Source die → move toward the city.
