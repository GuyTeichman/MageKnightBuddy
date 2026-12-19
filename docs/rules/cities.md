# Cities

Sources:
- `Mage-Knight-Board-Game-Ultimate-Edition-Rule-Book-September-2018.pdf` (abbreviated **Rule Book**): "Movement" p.7 (move cost 3a, assault 4a, revealing a city 5g, figures in a city 8d), "Combat with Enemies" p.8 (assault 1a), "Interacting with Locals" p.8 (3a, 4e), "Combat Outcomes" and "City Assaults" p.10, "End of the Turn" p.11 (7b hand limit), "Player versus Player Combat" p.12 (1b), "Cooperative City Assault" p.13, "Scenario List - City Levels" p.18.
- `Mage-Knight-Board-Game-Ultimate-Edition-Walkthrough.pdf` (abbreviated **Walkthrough**): p.4 (City cards), p.6 (move cost), p.18 (cities at Night), p.19 (no PvP in a city), p.20 (where the city rules live).

The Quick Reference Sheet has no City box, which is why `sites.md` has no City entry. The Walkthrough (p.20) says the physical game summarises all of this on a City **Site Description card** (one of the 14); that card is not reproduced in any of the PDFs, so this doc rebuilds it from the Rule Book paragraphs it summarises. The card is scanned in the TTS mod, and its text agrees with this doc (When Revealed, While Unconquered — including the first-Shield tie-break for leader — While Conquered, and the Hand-limit Bonus).

Related docs: `megapolis.md` (two cities joined into one), `map-shapes.md` (how city tiles get into the Tile deck), `round-and-turn-structure.md` (Forced Withdrawal, end of turn), `base-variants.md` (Random Cities), `enemy-tokens.md` (the white City Garrison pile).

## Components

- **Four cities**, one per colour: **White, Blue, Red, Green**. Each has a **City card** and a **City figure** (Walkthrough p.4; Rule Book p.2-3).
- Each city sits in the centre space of one of the 4 Core **city tiles**; normally each tile's city has a fixed colour (the White city by a lake next to a keep, the Red city in desert surrounded by dragons, etc. - Rule Book p.16). The **Random Cities** variant breaks that link (`base-variants.md`).
- The City figure's base is a **dial**: rotating it shows the city's **level** in a window, and the base then shows a set of **coloured circles** - the garrison for that level. None of the PDFs reproduce the level-to-garrison table. The TTS mod's four City card scans each print it as a table for levels 1–11 (issue #383; read twice, once by eye and once with a pixel check of each circle's colour). The City Site Description card names the figure base as the source of the garrison, and the base itself is not scanned in the mod, so the table below is the City cards' copy.

  Garrison per level (one letter per enemy token: **G** = grey, **B** = brown, **P** = purple, **W** = white City Garrison):

  | Level | White | Green | Red | Blue |
  |---|---|---|---|---|
  | 1 | W | GB | W | GP |
  | 2 | GW | BB | BP | PP |
  | 3 | WW | GGB | BW | PW |
  | 4 | GGW | GBW | BPP | GPW |
  | 5 | GWW | BBW | BPW | PPW |
  | 6 | GGGW | GGBW | BBPP | PWW |
  | 7 | GGWW | GBBW | BPPW | GPPW |
  | 8 | GWWW | BBWW | BPWW | PPWW |
  | 9 | GGGWW | GBBBW | BBPPW | PWWW |
  | 10 | GGWWW | GBBWW | BBPWW | GPPWW |
  | 11 | GWWWW | BBWWW | BPWWW | PPWWW |

## City level

- Each scenario states the level of each city (often by reveal order, e.g. Solo Conquest: first city revealed level 5, second level 8). See the scenario docs.
- **City Levels guidance (Rule Book p.18):** once experienced you may raise city levels, especially when using Cooperative City Assault. Even a level **11** city can be conquered by a single player with strong cards and a suitable army. (Eleven is the highest level the text names for an ordinary city; the Megapolis rule on the same page caps a Megapolis at 24.)
- **Scoring never takes city level into account** (Rule Book p.18, in the Megapolis rules) - only conquest/leadership/Shields count, per the scenario's scoring.

## Revealing a city tile (Rule Book p.7, 5g)

When a tile with a city in its centre is revealed:

1. Take that city's **City card** and put it near the map.
2. Check the scenario for this city's level. Rotate the City figure's base so that level shows in the window and stand the figure on the city space.
3. For **each coloured circle** now shown on the base, draw one **enemy token of that colour** and place it **face down on the City card**. These are the city's defenders (garrison).

Visibility: a city's garrison is revealed when a Hero is **adjacent**, **by Day or by Night** - "cities never sleep" (Walkthrough p.18), unlike keeps and mage towers, whose garrisons stay hidden at Night.

## Moving into / next to a city

- **Move cost into a city space is always 2**, whatever terrain is printed under it (Rule Book p.7, 3a; Day/Night board, Walkthrough p.6).
- Entering an **unconquered** city's space immediately **ends your movement** and is an **assault** (Rule Book p.7, 4a). You can't pass through an unconquered city.
- A city is not a **safe space** while unconquered (Rule Book p.7, 7d; see `round-and-turn-structure.md`).

## Assaulting a city

A city assault works like assaulting any fortified site (keep, mage tower) - Rule Book p.8, p.10:

- **Reputation -1** for every assault, whatever the outcome (Rule Book p.8, 1a).
- You must fight **all** defenders on the City card. They are all **fortified** (site fortification): in the Ranged and Siege Attack phase only Siege Attacks can target them, and a defender whose own token also has the Fortified ability is fortified twice and cannot be targeted at all in that phase. Fortification no longer matters in the Attack phase. (Ability details: `enemy-abilities.md` / `enemy-tokens.md`.)
- Rampaging enemies may join, exactly as for other fortified sites: if your assaulting move provokes them they must be fought, and you may also challenge rampaging enemies adjacent to the city. They are **not fortified**, and you **don't** need to defeat them to conquer the city (Rule Book p.8, 2b-2c; p.10, 2c note).
- **City defender bonus**, on top of fortification (Rule Book p.10, "City Assaults" 1; printed on the upper part of each City card). It applies to every **defender** of that city:

  | City | Bonus to every defender |
  |---|---|
  | **White** | **+1 Armor** |
  | **Blue** | **+2 Attack** if the defender has **Ice Attack or Fire Attack**; **+1 Attack** if it has **Cold Fire Attack** |
  | **Red** | Defenders with a **physical** Attack gain **Brutal** |
  | **Green** | Defenders with a **physical** Attack gain **Poison** |

  The bonus is for the city's own defenders only: it does **not** apply to enemies outside the city, such as rampaging enemies that join the assault (**owner ruling**; the book describes them as joining "the defenders" but is silent on the colour bonus, and explicitly denies them fortification).

### Shields on the City card (Rule Book p.10, "Combat Outcomes" 1a)

- After **every** city assault - won or lost - put **one of your Shield tokens on the City card for each enemy you defeated** there. Place them **in a row**, in order, so it stays clear later who placed a Shield first.
- Defeated defenders are discarded as soon as they are defeated (Rule Book p.9, 5a); undefeated ones stay on the City card, so later assaults (by anyone) face only the remaining defenders (the Interactive Combat variant, Rule Book p.17, mentions "the only defender left in the city after previous assaults").

### Failed assault

If you don't defeat **all** the defenders, you **withdraw to the space you attacked from**. That withdrawal is not itself Forced Withdrawal, but if that space isn't a safe space, Forced Withdrawal then applies from there (Rule Book p.10, 3d).

### Conquest and the City leader (Rule Book p.10, "City Assaults" 2)

- The city is **conquered** once all its defenders are defeated (rampaging enemies that joined don't matter). You end your turn on the conquered space.
- Determine the **City leader**: the player with the **most Shield tokens on the City card**; on a tie, whichever of the tied players placed the **first** Shield (leftmost in the row).
- The leader takes the City card, with all the Shields on it, and keeps it in front of them.

## A conquered city

- **Several figures may share a conquered city.** When a Hero enters a conquered city, their figure goes **off the map onto the City card** (in front of the leader); it returns to the map when it moves away (Rule Book p.7, 8d). A conquered city is a safe space even with other Heroes there (Rule Book p.7, 7d).
- **No Player vs. Player combat** in a city (Rule Book p.12, 1b; Walkthrough p.19).
- Any player may **interact** in a conquered city (Rule Book p.8, 1), not only the leader:
  - Reputation modifies Influence as usual (and the X space forbids interaction).
  - **+1 Influence for each of your own Shield tokens on that City card**, applied once per turn, however many things you buy (Rule Book p.8, 3a and 5a). With enough Shields you can interact without playing any Influence.
  - Each city has its own purchase option, printed on the lower half of the City card (Rule Book p.8, 4e):

    | City | What you can buy |
    |---|---|
    | **Red** | **Artifacts**, **12 Influence** each. The Artifact is drawn at the end of the turn, as if won in combat (draw N + 1, keep N, put 1 on the bottom - see `round-and-turn-structure.md`). |
    | **Blue** | **Spells**, as in a mage tower: **7 Influence + 1 mana of the Spell's colour**; goes on top of your Deed deck; the Spell offer is replenished. |
    | **White** | **Recruit Units of all types** (any recruit-site icon). Also: pay **2 Influence** to add **one Elite (gold-back) Unit card** to the Unit offer. |
    | **Green** | Pay **6 Influence** to gain **either** a card from the **Advanced Action offer** (replenish the offer after) **or** a random card from the **top of the Advanced Action deck**. Goes on top of your Deed deck. |

    The Rule Book's icon strip for the White city shows a row of five recruit-site silhouettes (read from the picture as village, keep, mage tower, monastery and city); the Red, Blue and Green rows show no recruit icons at all, and the text gives those three cities only the purchase listed above. The PDFs don't say whether a Red / Blue / Green city also lets you recruit. The City Site Description card (scan in the TTS mod, issue #383) settles it: in **any** conquered city, **Units with the city icon can be recruited**. The White City card's five icons widen that to every recruit icon; the TTS scans of the other three City cards show only their purchase (Red: 12 Influence → Artifact; Blue: 7 Influence + mana → Spell; Green: 6 Influence → Advanced Action), matching the table above.
- **Hand limit bonus** (Rule Book p.11, 7b; also Round preparation, p.4, 2g): if at the end of your turn (or when drawing at the start of a Round) you are **on or adjacent to a conquered city where you have at least one Shield**, your Hand limit is **+1**, or **+2 if you are that city's leader**. If both a keep bonus and a city bonus apply, use **only the higher** one.

## Cooperative City Assault (Rule Book p.13)

Used in cooperative scenarios, and in competitive ones if all players agree. Several Heroes attack one city as one combined action.

### Who can start one

On their turn, a player may propose a cooperative assault if **all** of these hold:

1. **End of the Round has not been announced**, and the scenario's end conditions have **not** been met.
2. They have **not taken an action yet** this turn (if the assault happens, it is their action).
3. Their figure is **adjacent to the city**, and **no other player is on their space**. (They may also initiate it if they can reach the city with the *Underground Attack* Spell.)
4. There is at least one other **suitable Hero**. A Hero is suitable if they are **adjacent to the city**, their **Round Order token is face up** (not flipped by another cooperative assault or by Player vs. Player combat), and they have **at least one non-Wound card in hand**.

### Proposal

1. The initiator **invites** one or more suitable Heroes (they may leave out a suitable Hero).
2. They propose **how many of the city's enemies each participant will face**. Every participant gets **at least one**.
3. If **every invited player agrees**, the assault goes ahead. If not, nothing happens: the initiator may make another proposal, or carry on with their turn as if nothing had been proposed.

### Resolution

1. Every participant (initiator included) **flips their Round Order token face down** - they give up their next turn (see `round-and-turn-structure.md`, "Flipped Round Order token").
2. **Shuffle the city's enemy tokens without looking at their faces** and deal them out at random in the agreed numbers. (You choose how much wall to attack, not who defends it.)
3. Participants fight **one after another in Round order, starting with the initiator**. Each completes **all** combat phases before the next begins.
   - Each may use **one die from the Source**; dice are **not returned until the whole assault is over**.
   - Each may use every effect they could use before, at the start of, or during their own turn.
   - Each must begin by **moving directly into the city** - no other movement or action. If that move provokes rampaging enemies, they join **that player's** enemies; a player may also challenge other rampaging enemies adjacent to the city into their own fight.
   - Otherwise resolve as a normal city assault: **Reputation -1** each, and **Shields on the City card** for the enemies each player defeats.
   - Each player faces **only their own** enemies; effects on "all enemies" only hit the enemies assigned to that player.
4. The city is **conquered if all defenders were defeated** (whether or not any joined rampaging enemies were). Then determine the leader as usual.
   - If it is **not** conquered, **every** participant withdraws to the space they attacked from.
5. Participants then each finish their turns **in Round order** (normal end of turn: `round-and-turn-structure.md`). Before ending, each may still play healing and special effects, as after a normal assault.

### Megapolis

For a cooperative assault on a Megapolis, players adjacent to **any** of its spaces can be invited, and its whole garrison is shuffled and dealt regardless of who stands next to which part - see `megapolis.md`.

## Team play

In team scenarios, allied players may share a conquered city (it is one of the two spaces allies may share at the end of a turn - see `team-rules.md`).

## Status

Transcribed from Rule Book text. Open items, all needing the physical components: the per-level garrison circles on each City figure base, and the Unit-recruit icons on the Red / Blue / Green City cards.
