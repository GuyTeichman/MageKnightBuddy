# The Apocalypse Dragon and the Four Horsemen

Source: `Mage-Knight-The-Apocalypse-Dragon---Rulebook-WEB.pdf` ("Apocalypse Dragon rulebook"): components p.4; "The Apocalypse Dragon" and "Combat Versus The Apocalypse Dragon" pp.10–11; "Destroyed Sites" and "The Four Horsemen" p.11; scenario-specific Dragon/Horsemen logic in Against the Horsemen (pp.28–29), Against the Dragon (pp.31–33) and Apocalypse is Here (pp.34–36).

How to fight the Apocalypse Dragon and the Four Horsemen, and how the scenarios drive them. Needed to *play* or *simulate* those scenarios, not to score them — scoring lives in `against-the-dragon.md`, `apocalypse-is-here.md` and `against-the-horsemen.md`. The app models none of this today; this doc exists so the rules survive without the PDF.

## The Apocalypse Dragon (p.10)

- **Miniature:** one five-headed figure that covers **3 map spaces**; which 3 is set by the scenario.
- **Large tokens:** five large Apocalypse Dragon tokens kept beside the map, one per head: **War, Death, Famine, Pestilence** and **Control**.
- Each head is a **separate enemy**, and counts as a separate enemy token for effects that care (e.g. the Flame Wave spell).
- **All heads have Arcane Immunity.**
- **Level:** the scenario gives each head's level (some scenarios raise it during play). Mark each head's level, if above 0, with a **neutral Shield token** on its large token — the head's **level marker**. The head's current Armor and Attack(s) are those printed on its large token at that level.
- **Control head:** its level is always equal to the **highest** level among the other four heads, so it drops as they drop. It **can never be attacked** and never carries a player's Shield token. When the other four heads are all defeated, so is the Control head. (A Dragon therefore always means exactly 4 attackable heads.)

### Combat versus the Apocalypse Dragon (pp.10–11)

**Where:** to attack, you must move into one of the 3 spaces the figure covers. Those spaces are **not safe spaces**.

Heads are attacked and blocked much like other enemies; a successful attack lowers a head's level, and a head taken below level 1 is defeated.

**Attacking a head:**

- An attack whose total is **at least the head's Armor** lowers it by one level: put **your Shield token on the head's current level**. Do **not** move the level marker yet.
- An attack totalling **a multiple of its Armor** lowers it by that many levels: put one of your Shields on each level it drops through, starting with the current level and going down. (E.g. Attack of at least twice the Armor marks the current level and the one below. The rulebook doesn't say what happens if the levels below have a different Armor value; it only speaks of "a multiple of its Armor value".)
- All Attack you aim at one head must be played in the **same attack** in that combat phase.
- You may include other enemies (including other heads) as targets in the same attack. If any target is Fortified or has resistances, those apply in the normal way.

**Blocking a head:**

- Heads attack like other enemies: block them in the Block phase or take their damage in Assign Damage. Which attack(s) a head uses is shown at its level marker's position on the large token.
- **Control head, levels 4, 8 and 12:** instead of attacking, it grants a **bonus Attack value** added to each attack of the other heads.
- **Control head, levels 3, 7 and 11:** its attack is to **summon one or more apocalypse possessed enemies**. As with any summoned enemy, they are discarded after being blocked or dealing damage, and give no Fame and no Faction token.
- A head whose **level 1** already carries a player's Shield does not attack. If level 1 of **all four** other heads carries a player's Shield, the Control head doesn't attack either.

**Once combat is over (p.11):**

- Only now move each head's level marker down to the **next level not marked with a player's Shield**. That level's Armor/Attack apply the next time it is fought.
- If **level 1** is marked with a player's Shield, the head is **defeated**: remove its level marker.
- Each player gains the Fame printed on the token (**1**) **per level they removed** — i.e. per Shield they placed.
- Re-derive the Control head's level. **Nobody ever gains Fame for the Control head.**
- The Shields left on each large token are what the competitive scoring of Against the Dragon / Apocalypse is Here counts.

### Cooperative attacks on the Dragon (p.11)

Agreed the same way as a cooperative attack on a city, and all city-cooperative-attack conditions apply unless stated otherwise:

- All players must agree to the attack **and** to the proposed **random distribution** of heads (and any other enemies); every participant except the active player **forfeits their next turn**.
- Every participant must be **adjacent to one of the Dragon's spaces**.
- Only **undefeated** heads are distributed, and the **Control head is never distributed**: it attacks **every** participating Hero (or, at levels 4/8/12, gives its attack bonus to every other head's attacks in every participant's fight).
- Players resolve their parts one at a time, starting with the active player and continuing in Round order. Each first moves into one of the Dragon's spaces (no other movement allowed), then fights their allocated heads and other enemies.
- A player need not attack their allocated heads, but suffers the attacks of their allocated heads (and the Control head) normally.
- Level markers move only **after every participant** has finished.
- If the Dragon is defeated, remove the figure. The initiating player moves into the Dragon space they attacked from; everyone else stays on their adjacent space.

### Dragon head tokens (p.4 picture)

The five large tokens are shown only as small pictures on p.4. What can be read:

- Each token has a ring of 12 numbered level segments around a centre portrait.
- The four normal heads show, per level, an **Armor** badge and one or two **attack** icons, with a Fame 1 badge and the Arcane Immunity icon in the centre.
- The Control head's ring mixes pink **Psychic Attack** badges, blue attack-bonus icons and coloured enemy-figure (summon) icons, consistent with the p.10 text (bonus at 4/8/12, summon at 3/7/11).

The per-level values are not legible in the rulebook. They are transcribed below from the five head-token scans in the TTS mod (issue #383; each segment was rotated upright and read at full resolution). Level 1 is the segment just clockwise of the red line at the top; levels increase clockwise. The four normal heads' centres show **Fame 1**, **Arcane Immunity** and the Apocalypse faction icon; the Control head's centre shows the faction icon and Arcane Immunity but **no Fame badge** (matching "nobody ever gains Fame for the Control head").

Normal heads, per level: **attack; Armor (resistance)**. "2 + 2" means two separate attacks. Abilities printed on every level of a head are given in the header instead of in each cell.

| Level | War | Death (every attack: Paralyze) | Famine (every attack: Physical, Swift) | Pestilence (every attack: Physical) |
|---|---|---|---|---|
| 1 | Fire 2, Brutal; 2 (Physical) | Ice 2; 2 (Fire + Ice) | 2; 2 (Fire + Ice) | 2, Poison; 2 (Fire + Ice) |
| 2 | Physical 2, Brutal; 2 (none) | Physical 3; 1 (Physical) | 2, Poison; 1 (Fire) | 3, Brutal; 1 (Ice) |
| 3 | Fire 3, Brutal; 1 (Physical) | Ice 3; 1 (Fire + Ice) | 3; 1 (Fire + Ice) | 2 + 2, Poison; 1 (Ice) |
| 4 | Physical 4, Paralyze; 1 (Physical) | Physical 4; 1 (Fire + Ice) | 3, Poison; 1 (Fire) | 5, Poison; 1 (Fire + Ice) |
| 5 | Physical 4, Brutal; 2 (none) | Physical 5; 1 (Physical) | 4; 1 (Fire) | 5, Brutal; 1 (Ice) |
| 6 | Fire 6, Brutal; 1 (Physical) | Ice 5; 1 (Fire + Ice) | 5; 1 (Fire + Ice) | 3 + 3, Poison; 1 (Ice) |
| 7 | Physical 7, Paralyze; 1 (Physical) | Physical 6; 1 (Fire + Ice) | 5, Poison; 1 (Fire) | 7, Poison; 1 (Fire + Ice) |
| 8 | Physical 7, Brutal; 2 (none) | Physical 7; 1 (Physical) | 7; 1 (Fire) | 8, Brutal; 1 (Ice) |
| 9 | Fire 8, Brutal; 1 (Physical) | Ice 7; 1 (Fire + Ice) | 8; 1 (Fire + Ice) | 5 + 5, Poison; 1 (Ice) |
| 10 | Physical 8, Paralyze; 1 (Physical) | Physical 8; 1 (Fire + Ice) | 8, Poison; 1 (Fire) | 11, Poison; 1 (Fire + Ice) |
| 11 | Fire 10, Brutal; 1 (Physical) | Physical 8; 1 (Physical) | 10; 1 (Fire) | 11, Brutal; 1 (Ice) |
| 12 | Fire 12, Brutal; 1 (Physical) | Ice 8; 1 (Fire + Ice) | 10, Poison; 1 (Fire) | 6 + 6, Poison; 1 (Ice) |

Control head, per level:

| Level | Effect |
|---|---|
| 1 | Psychic Attack 2 |
| 2 | Psychic Attack 3 |
| 3 | summon 1 possessed enemy (brown token icon) |
| 4 | +1 Attack to every other head's attacks |
| 5 | Psychic Attack 5 |
| 6 | Psychic Attack 6 |
| 7 | summon a red (Draconum) token |
| 8 | +2 Attack to every other head's attacks |
| 9 | Psychic Attack 9 |
| 10 | Psychic Attack 10 |
| 11 | summon a brown and a red token |
| 12 | +3 Attack to every other head's attacks |

Icon reading uses the TTS mod's enemy-ability icon sheet (orange skull = Brutal, white human figure = Paralyze, green drop = Poison, bow = Swift, grey pentagon = Physical resistance, red / blue pentagons = Fire / Ice resistance).

### Head ↔ colour mapping (p.32)

Where a rule ties a head to a mana colour: **blue = Death, white = Famine, green = Pestilence, red = War**. (Used by the magical-glade defence below; the p.43 Randomized Levels variant uses the same mapping.)

## Destroyed Sites (p.11)

Several AD scenarios destroy sites. When a site is destroyed, put a **Destroyed Site token** on it (16 in the box, p.4). The site **no longer exists** — but at game end, players **still score any Shield tokens on it** for the achievements as if it hadn't been destroyed (e.g. Greatest Conqueror / Greatest Adventurer). The token doesn't change the space's terrain and doesn't affect Hero movement.

## The Four Horsemen (p.11)

- Four round Horseman enemy tokens — **War, Death, Famine, Pestilence** — and four matching Horseman cards (p.4).
- A Horseman token prints `?` for Attack, Armor and Fame: those values depend on the Horseman's **level** and are read off its Horseman card. The scenario says which level to use; mark it on the card with a **neutral Shield token**.

### Combat versus a Horseman (p.11)

A player in the **same space** as a Horseman token may choose to fight it **as their action** (entering its space doesn't force a fight, except in the cases a scenario says otherwise).

- Its Attack and Armor are those of the level marked on its Horseman card.
- If the space also holds an **unconquered fortified site**, the player must assault the site as usual and may choose to add the Horseman to the same combat. The **Horseman is not fortified**.
- If moving into the space **provoked rampaging enemies**, the player must fight them as usual and may add the Horseman to that combat.
- The player may **challenge** adjacent rampaging enemies into the same combat as the Horseman.

**If the Horseman is defeated:**

- gain **Fame equal to the Fame shown for its level** on its card, plus an **Apocalypse Faction token**;
- remove its token from the map;
- replace the neutral Shield on its Horseman card with **your** Shield (this is what Apocalypse is Here's competitive scoring and the per-player Horseman counts read).

### Horseman cards (p.4 picture)

The rulebook shows the four cards only as small pictures. Each card has a **Sites** list (A, B, C — the order in which it hunts sites in Apocalypse is Here) and a **Level 1–6** table of Attack, Armor and Fame. The three site groups are always the same:

- **Rampaging group:** Rampaging enemies — Marauding Orcs, Draconum
- **Keep group:** Keep, Mage Tower, Crystal Mine
- **Village group:** Village, Monastery, Oasis, Refugee camp (Lost Legion)

| Horseman | List A | List B | List C |
|---|---|---|---|
| War | Rampaging | Keep / Mage Tower / Crystal Mine | Village / Monastery / Oasis / Refugee camp |
| Death | Keep / Mage Tower / Crystal Mine | Rampaging | Village / Monastery / Oasis / Refugee camp |
| Famine | Village / Monastery / Oasis / Refugee camp | Keep / Mage Tower / Crystal Mine | Rampaging |
| Pestilence | Keep / Mage Tower / Crystal Mine | Village / Monastery / Oasis / Refugee camp | Rampaging |

The site lists above are verified against the Horseman card scans in the TTS mod (issue #383).

Stat tables (levels 1→6), verified against the Horseman card scans in the TTS mod (issue #383). Every card's **Fame** row is the same: **4, 5, 6, 7, 8, 9** (each with the Apocalypse Faction token icon). The ability and resistance apply at every level.

| Horseman | Attack (type) | Attack by level 1–6 | Attack ability | Armor by level 1–6 | Resistance |
|---|---|---|---|---|---|
| War | Fire | 4, 5, 6, 7, 8, 9 | Brutal | 4, 5, 6, 7, 8, 9 | Physical |
| Death | Ice | 4, 4, 5, 6, 6, 7 | Paralyze | 4, 6, 7, 8, 10, 11 | Fire + Ice |
| Famine | Physical | 6, 7, 8, 9, 10, 11 | Swift | 6, 7, 8, 9, 10, 11 | Fire |
| Pestilence | Physical | 5, 5, 6, 7, 8, 9 | Poison | 5, 7, 8, 9, 10, 11 | Ice |

(Corrections against the earlier rulebook-picture reading: Famine's level-3 Armor is **8**, not 7; Pestilence's level-1 Attack is **5**.)

## Against the Dragon: the Dragon's turn (pp.31–33)

Scenario summary and scoring: `against-the-dragon.md`.

### Start of each Round (p.31)

- Put the Apocalypse Round Order token **below** all other Round Order tokens: the Dragon always takes the **last** turn.
- From Round 2 on, discard the **black mana token** beside each player's Round Order token (these mark "already attacked by the Dragon this Round").

### What the Dragon does (p.31)

On its turn the Dragon either **destroys a site** or **attacks a player** it hasn't attacked this Round, according to the number of players and which of its turns this Round it is:

| | 1st turn | 2nd turn | 3rd turn | 4th turn | 5th turn and later |
|---|---|---|---|---|---|
| Solo | Destroy a site | — | Attack a player | — | Destroy a site |
| 2-player | — | Attack a player | Destroy a site | Attack a player | Destroy a site |
| 3-player | Destroy a site | Attack a player | Attack a player | Attack a player | Destroy a site |
| 4-player | Attack a player | Attack a player | Attack a player | Attack a player | Destroy a site |

"—" means the Dragon does nothing that turn. Once **End of the Round** is announced, the Dragon takes no more turns that Round. After it is **attacked in its lair for the first time**, it never takes a turn again.

### Destroy a site (p.31)

- **Eligible targets:** an undefeated **rampaging enemy** (marauding orcs or draconum), an undestroyed **inhabited site** (village, monastery, keep, mage tower, oasis, refugee camp (Lost Legion)), or a **crystal mine**. The **city can't be destroyed**, and a **burned monastery** doesn't count as undestroyed.
- **Which one:** before the lair is revealed, the target **furthest from the portal space**; after, the target **closest to a lair space**. Distance is counted in **revealed** spaces. Ties: the player holding the **lowest-numbered Tactic card** chooses.
- Remove any enemy tokens on that space; then, if it wasn't a rampaging enemy, put a **Destroyed Site token** on it (see Destroyed Sites).
- A Hero standing on the destroyed site suffers nothing.
- If the Destroyed Site tokens run out, the Dragon only considers rampaging enemies from then on; if there are none, it destroys nothing.

### Attack a player (p.32)

- Only a player **not yet attacked this Round** (no black mana token beside their Round Order token) may be chosen.
- **Which one:** same rule as site choice — before the lair is revealed, the eligible player **furthest from the portal space**; after, the one **closest to a lair space**; distance in revealed spaces; ties chosen by the lowest-numbered Tactic holder.
- If the **only** not-yet-attacked player has **no figure on the map** (they ended their turn on the portal), they aren't attacked: the Dragon **destroys a site instead**, and that player gets a black mana token (they can't be attacked by the Dragon this Round). If **several** such off-map players lack a black token, the lowest-numbered Tactic holder chooses which one gets it.

**Being attacked (p.32):** the attacked player chooses, as when attacked by another player, whether to take their full turn in advance:

- **Take it:** flip their Round Order token, use anything as if it were their turn, then do their end-of-turn sequence — and skip their next turn.
- **Don't:** they can't use their normal one Source die or once-per-turn skills, and don't do an end-of-turn sequence.
- Either way they **may not move, reveal a tile, or take any other action**.
- A player whose Round Order token is already face down (they fully attended another player's attack) can still be attacked by the Dragon, but has no choice to make.

**The attack itself (p.32):**

- Every head **except the Control head** attacks (ignore the Control head entirely).
- The heads **can't be attacked or defeated** in this combat.
- For these attacks each head's level is treated as **equal to the Round number** (level 1 in Round 1, 2 in Round 2, ...), not its real level.
- **Avoiding heads using the site you're on** (these ignore Arcane Immunity):
  - **fortified site** (keep, mage tower, city) or **crystal mine**: **two** heads of your choice don't attack;
  - other **inhabited site** (village, monastery, oasis, refugee camp (Lost Legion)): **one** head of your choice doesn't attack;
  - **magical glade**: pay one mana of the head's colour to stop it attacking — **blue Death, white Famine, green Pestilence, red War**; several heads may be stopped by paying several mana of different basic colours.
  - If any of these is used, the site is **destroyed at the end of the combat** (Destroyed Site token) — except **cities**, which are never destroyed this way.
- **Afterwards:** the player gains **Fame equal to the heads' level this Round** (i.e. the Round number) and gets a **black mana token** beside their Round Order token.

### The lair (pp.32–33)

- Core non-city tile **3** is always used. When it is revealed, place the Dragon figure covering the **central wasteland space and the 2 spaces above it**; those 3 spaces are the **lair**. Ignore the **ruins** in the top-right space of the three. The covered spaces keep their terrain.
- Attacking the Dragon in its lair uses "Combat versus the Apocalypse Dragon" above. After the first such attack the Dragon takes no more turns.

## Apocalypse is Here: the Horsemen's turn (pp.34–36)

Scenario summary and scoring: `apocalypse-is-here.md`.

### Start of game and of each Round (p.34)

- Shuffle the four Horseman cards into a face-down stack. Put the five Dragon large tokens nearby; the scenario variant gives each head's starting level.
- Each Round, put the Apocalypse Round Order token **below** all others: the Horsemen always go **last**.

### Revealing Horsemen (p.35)

Reveal the next Horseman card once the listed number of map tiles has been revealed **from the map tile stack**, and put its token on the **central space of the newly revealed tile**:

| | 1st Horseman | 2nd Horseman | 3rd Horseman | 4th Horseman |
|---|---|---|---|---|
| Solo | 1 tile revealed | 2 tiles | 4 tiles | 6 tiles |
| 2-player | 1 tile | 2 tiles | 4 tiles | 6 tiles |
| 3-player | 1 tile | 3 tiles | 5 tiles | 7 tiles |
| 4-player | 2 tiles | 4 tiles | 6 tiles | 8 tiles |
| **Or at the start of Round** | 2 | 3 | 4 | 5 |

If the tile threshold hasn't been reached by the start of the Round in the last row, then at the start of that Round (after Tactics are chosen):

1. reveal the top map tile and place it in a valid position **as far as possible from any Mage Knight figure** (ties: lowest-numbered Tactic holder chooses);
2. reveal the next Horseman card;
3. put its token on the central space of that tile.

Example (p.35): 4-player game, fewer than 2 tiles revealed by the start of Round 2 → reveal a tile far from everyone and put the first Horseman on its centre.

The scenario variant gives the revealed Horseman's starting level; mark it on its card with a neutral Shield token.

### Each Horseman's turn (pp.35–36)

On the Horsemen's turn, each Horseman on the map acts, in the order they were revealed. With none on the map, skip it.

1. **Find its preferred site:** the closest undestroyed site in its card's **list A**; if none, list B; if none, list C; if none at all, it doesn't move. Distance is in **revealed** spaces; ties are chosen by the lowest-numbered Tactic holder. A rampaging-enemy space whose enemy was defeated, and a burned monastery, never count.
2. **Move** 2 revealed spaces toward it — or 1 (or 0) if that's enough to reach it (0 if it was placed on such a site). It may enter **any revealed space**, including mountains, lakes, fortified sites and spaces with a Mage Knight.
3. **If it reaches the site, destroy it:**
   1. put a Destroyed Site token on it;
   2. raise the **corresponding Dragon head** (War Horseman → War head, etc.) by **1 level** (move the neutral Shield on its large token up one);
   3. if that was this Horseman's **4th** destroyed site, remove its token from the map and its card from the game — it takes no more turns (this does **not** count as defeating it);
   4. otherwise, if the Horseman is above level 1, **lower its level by 1** on its card.
4. Once End of the Round is announced, the Horsemen take no more turns that Round.

When the Dragon is **attacked for the first time**, remove every Horseman still on the map; they take no more turns and are **not** counted as defeated.

### Revealing and fighting the Dragon (p.36)

- When the **second City tile** is revealed, place the Dragon covering the **city space and the 2 spaces above it**, ignoring any sites on those 3 spaces. The city space becomes a **Plains space with no site**; the other 2 keep their terrain.
- Put a **face-up possessed enemy token** under each rampaging enemy on that City tile: they become Apocalypse possessed enemies (see `apocalypse-dragon.md`).
- Combat uses "Combat versus the Apocalypse Dragon" above. In addition, **if you attack from the city space, the Dragon is fortified** for your combat (but not for other players entering a different Dragon space in a cooperative attack).

## Against the Horsemen: map and cooperative attack (pp.28–29)

Scenario summary and scoring: `against-the-horsemen.md`.

### Map layout (p.28 diagram)

Predefined map of 19 tiles: Countryside tile **1** face up in the centre (its central space is the magical glade), a ring of **6 face-down Countryside tiles** around it, and an outer ring of **12 face-down tiles**: 4 Countryside, 4 Core non-city and 4 City tiles.

Transcribed from the diagram, going clockwise around the outer ring starting from the tile directly above the centre:

| Position (clockwise from top) | Tile |
|---|---|
| 1 (top) | Core non-city — Horseman |
| 2 | Countryside |
| 3 | City |
| 4 | Core non-city — Horseman |
| 5 | City |
| 6 | Countryside |
| 7 (bottom) | Core non-city — Horseman |
| 8 | Countryside |
| 9 | City |
| 10 | Core non-city — Horseman |
| 11 | City |
| 12 | Countryside |

So the pattern **Core, Countryside, City, Core, City, Countryside** repeats twice, with the four Core non-city tiles roughly at the top, right, bottom and left. Each face-down Horseman token sits on the **outermost space** of its Core non-city tile, **6 spaces** from the central glade. Read from a small diagram where tile boundaries are faint. **Unverified - check the physical component** (or the PDF before it is removed).

Every space on the map's edge counts as a **coastline space** (for Coral's Commandeer Vessel Skill).

### Cooperative attack on the Horsemen (p.29)

In **Round 4** of a multiplayer game, if more than one Horseman is in the central space, the players may agree a cooperative attack on them, as with a city. All city-cooperative-attack conditions apply unless stated otherwise:

- Everyone must agree to the attack and to the proposed **random distribution** of Horsemen (and any other enemies); all but the active player **forfeit their next turn**.
- Every participant must be **adjacent to the central space**.
- Players resolve their parts one by one, starting with the active player and continuing in Round order: each first moves into the central space (no other movement allowed), then fights their allocated enemies.
- If **all** the Horsemen are defeated, the player who started the attack moves into the central space.

The other Against the Horsemen special rules (Horsemen moving 2 spaces each Round, the third-Round ritual, the face-up flip) are in `against-the-horsemen.md`.
