# Conquer and Hold

Source: `Mage-Knight-Board-Game-Ultimate-Edition-Rule-Book-September-2018.pdf` (base rulebook, Scenario Book), p.22 (text and map diagram).

A **very competitive** territory-control scenario: instead of Fame, players score **Victory points for the keeps and mage towers they own** when the game ends. Full of Player vs. Player fighting. **Competitive only** — no Solo or Cooperative variant. Not in the app — captured here as reference. The Walkthrough (p.20, "Next Games") defines the "very competitive" group: no Fame scoring, winner decided by scenario-specific criteria.

Team Rules are in [`team-rules.md`](team-rules.md).

## Overview

- Players: **2, or 4 (two teams of two)**. A 3-player version exists as a variant (see Variants).
- Type: Very competitive.
- Length: **Four rounds** (2 Days, 2 Nights) with 4 players; **six rounds** (3 Days, 3 Nights) with 2 players.
- Purpose: a scenario full of opportunities for Heroes to fight each other; Victory points for controlled sites instead of Fame.
- Story: the "righteous" members of the Council of the Void send you to seize control of a troubled province; a rival faction of the Council wants it too.

## Setup

### Tiles

- Map Shape: **predefined** (see the map below) — not one of the standard shapes.
- Starting tile: **side B**.
- Countryside tiles: **5** — exactly the Countryside tiles that have a keep ("fort") or a mage tower on them. **3** of them are revealed at the start around the starting tile; the other **2** go to fixed positions where they can be revealed later.
- Core city tiles: **1**, always the **White** city.
- Core non-city tiles: **3** — exactly the Core non-city tiles with keeps or mage towers on them.
- The 2 face-down Countryside slots and the 4 Core slots (1 city + 3 non-city) are fixed positions; you may lay those tiles face down on their slots at setup. The rulebook does not say which Countryside tiles are the three revealed ones, nor which Core slot the city tile goes to — **Unverified - presumably random (shuffle the five Countryside tiles / the four Core tiles), but the PDF does not say.**

### City

- The White city was friendly but has closed its gates: **no one may enter it** (so it can't be assaulted, conquered or used for interaction).

### Units

- Remove the **level IV** Units — the ones that can only be recruited in a city — from the Elite (gold) Unit deck.

### Map

Transcribed from the p.22 diagram (rendered at high zoom). The diagram shows 10 tile positions on the normal tile grid (every tile is a 7-hex "flower"; each tile position has up to six neighbouring tile positions):

- **S** — the starting tile (side B). Its sea coast is on the bottom-left of the diagram.
- **A, B, C** — the three Countryside tiles revealed at the start, each touching S: A up-and-slightly-left of S, B up-and-right of S, C to the right of S (slightly lower).
- **G1, G2** — the two face-down Countryside slots: G1 above B (between A and B), G2 to the right of B (between B and C).
- **K1–K4** — the four face-down Core slots, in a diamond-shaped 2×2 block up and to the right: K3 directly beyond B (touching B, G1 and G2), K1 above it, K4 to its right, K2 in the far top-right corner.

Approximate sketch (orientation as printed; the real grid is staggered, so read adjacency from the table, not from the columns of the sketch):

```
                      K1        K2
              G1        K3        K4
      A         B         G2
         S         C
     (sea)
```

Tile adjacency (which tile positions share an edge), worked out from the tile-centre positions in the diagram:

| Position | Touches |
|---|---|
| S (start) | A, B, C |
| A (revealed) | S, B, G1 |
| B (revealed) | S, A, C, G1, G2, K3 (all six sides) |
| C (revealed) | S, B, G2 |
| G1 (Countryside slot) | A, B, K3, K1 |
| G2 (Countryside slot) | B, C, K3, K4 |
| K3 (Core slot) | B, G1, G2, K1, K2, K4 (all six sides) |
| K1 (Core slot) | G1, K3, K2 |
| K4 (Core slot) | G2, K3, K2 |
| K2 (Core slot) | K1, K3, K4 |

So the Core cluster can only be reached through G1, G2 or (for K3) B. **Unverified - check the physical rulebook:** the adjacency above is derived from a small diagram; the tile orientations (which way each tile is rotated) are not legible and are not transcribed.

## Special rules

### Units

- During the **first half** of the game, deal only **Regular (silver)** Units into the Unit offer. During the **second half**, deal both Regular and **Elite** Units. The second half starts at **Round 3** in a 4-player (4-round) game.
- The PDF then says "or from Round 4 in a **three** player game". The scenario is for 2 or 4 players and only the **2-player** game is 6 rounds long, whose second half starts at Round 4, so this is almost certainly a **misprint for "two player game"**. (A 3-player game, per the Variants, is recommended at 4 rounds, where the half-way point would be Round 3.)
- Units normally recruitable in **monasteries** may also be recruited in **mage towers**; Units normally recruitable in **villages** may also be recruited in **keeps**.

### Keeps and mage towers

- No Reputation loss for assaulting keeps or mage towers in this scenario.
- **Mage towers work like keeps** here, instead of the normal rules:
  - Conquering a mage tower gives **no Spell** as a reward (Spells can still be bought there later as usual).
  - A conquered mage tower **becomes yours**, like a keep (normally a conquered tower is just marked and stays open to everyone).
  - Other players can assault your tower like an owned keep: they fight **one randomly drawn, fortified violet** enemy token, for **half its Fame, rounded up**.
  - If you **start your turn in or next to one of your mage towers**, you gain **one mana token** — **gold** during the Day, **black** during the Night — **for every mage tower you control** on the map.
- If you are near both your keep and your mage tower, you get both benefits (the keep's Hand-limit bonus and the tower's mana).
- **Second Day and second Night** (Rounds 3–4): when attacking a keep or tower owned by another player, draw **two** random enemy tokens — **gray** for a keep, **violet** for a mage tower — instead of one. Add up their Fame and halve it (rounding up).
- **Third Day and third Night** (Rounds 5–6, 2-player game only): the same, but draw **three** tokens.

(Background, base rulebook p.8: entering a keep owned by another player is an assault. If the owner is there, it is Player vs. Player combat instead; if not, one random gray enemy token is drawn as the keep's garrison and is worth half Fame. This scenario extends that to mage towers and, later in the game, to 2 or 3 tokens. The base rule also costs 1 Reputation, which this scenario waives.)

### Team Rules (4 players)

- With four players the Team Rules apply ([`team-rules.md`](team-rules.md)). (The PDF says "see the Variants section" here, but Team Rules are in the General Principles section, p.15 — another small misprint.)
- Particularly relevant: a player may enter a keep owned by their **ally** and recruit Units there. Being in or next to an allied keep does **not** raise their Hand limit — only keeps they own themselves do.
- The same applies to mage towers: an ally's tower doesn't give you its extra mana; only your own towers do.

## Scenario end / The Winner

- The game is played until the **Round limit** ends, or until one side concedes that the other has won.
- Victory points: each **owned keep = 3 VP**, each **owned mage tower = 2 VP**.
- The player (2-player game) or team (4-player game) with the most VP **wins**.
- **If tied, no one wins.** The rulebook notes ties are possible because sites can remain unconquered; it states **25 VP** are available in total. **Unverified - check the physical components:** 25 VP implies a specific count of keeps and mage towers across the 5 Countryside + 3 Core non-city tiles used. A count from the tile scans in the TTS mod (issue #383) does **not** reproduce it: among the base tiles, the Countryside tiles with a keep or mage tower are exactly five (3, 4, 9, 10, 11 — 3 keeps and 4 mage towers, tile 9 having one of each) and the Core non-city ones exactly three (\*2\*, \*3\* mage towers, \*4\* keep), i.e. 4 keeps and 5 mage towers = 12 + 10 = **22 VP**. (Including The Lost Legion's tiles would add more than five Countryside tiles, so the "5 + 3" setup points to the base tiles.) Whether the rulebook's 25 is a misprint or counts something else is open.
- No Fame scoring, no Achievements.

## Outcome (Won/Lost)

Winner = the side with most Victory points; tie = no winner. There is no Fame score to compute.

## Variants

- **Revealed map**: for a more strategic game, reveal all map tiles from the very start (giving up the exploration).
- **3 players**: possible, but prone to "two fight, the third profits". If you do, play **four rounds** only, as in the 4-player game.

## PDF inconsistencies noted (not silently fixed)

- The header lists "Players: 2, or 4 (two teams)", but the Map heading says "Map (for 2, 3, or 4 players)" — the 3-player case is only the variant.
- "from Round 4 in a three player game" (Elite Units) — read as "two player game"; see Special rules.
- "Team Rules apply (see the Variants section)" — Team Rules are in General Principles (p.15).
