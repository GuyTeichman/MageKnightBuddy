# Sites & map features

Ground-truth transcription of every **map-feature description** the *Mage Knight* Quick Reference
Sheet reproduces — the physical **Site Description cards** / help cards (name + art + "what you can
do here and how"). This is the source of truth for the Sites tab's catalogue (issue #177 / #233),
the same role `docs/rules/enemy-tokens.md` plays for the Enemy Picker.

## Scope

**In scope** — every map-feature box on the Quick Reference Sheet (the sites, the two rampaging
enemies (Marauding Orcs, Draconum), the Walls terrain feature, and the three Shades of Tezla
location tiles), plus the three **Apocalypse Dragon Site Description cards** (Oasis, Ziggurat,
Pyramid), which the Quick Reference Sheet predates and which are transcribed from the Apocalypse
Dragon rulebook instead (issue #238). **24 entries.**

**Out of scope:**
- The Quick Reference Sheet's **"Enemy Token Abilities"** block (Defensive / Offensive abilities,
  Unit Resistances, Multiple Attacks) on page 2. That reference already lives in the Enemy Picker's
  ability info window (`docs/rules/enemy-tokens.md` + `EnemyAbilityText.kt`); duplicating it here
  would invite drift.
- **Destroyed Sites** (Apocalypse Dragon rulebook p.11) — a token/mechanic (16 Destroyed Site tokens
  placed on sites the Four Horsemen or the Apocalypse Dragon wipe out), *not* a Site Description card,
  so it is not one of the three AD map-features here. The Apocalypse Dragon adds no other in-scope
  sites.

## Source & provenance

Primary source: **`Mage-Knight-Board-Game-Quick-Reference-Sheet.pdf`** (the Ultimate Edition Quick
Reference Sheet, abbreviated **QRS** below — page 1 is the base game's sites, page 2 the expansion
sites plus the excluded abilities block). The QRS reproduces the physical Site Description cards; the
Lost Legion rulebook says so explicitly: *"Please check the Site Description cards. They should
provide the complete rules for each site but they are written and explained in even more detail
here"* (Expansion Rulebook p.5).

Where the QRS is terse or ambiguous, the fuller rulebook wording is used to resolve it and cited
alongside:

- **`Mage-Knight-Board-Game-Ultimate-Edition-Expansion-Rule-Books-September-2018.pdf`** (abbreviated
  **Expansion Rulebook** below) — "New Map Features" (Lost Legion, p.5) and "New Map Location Tiles"
  (Shades of Tezla, p.21).
- **`Mage-Knight-The-Apocalypse-Dragon---Rulebook-WEB.pdf`** (abbreviated **AD Rulebook** below) —
  the Apocalypse Dragon has no Quick Reference Sheet, so its three Site Description cards are
  transcribed from this rulebook directly: the Oasis paragraph and the shared Ziggurat/Pyramid rules
  under "New Map Features" (p.8), the floor→enemy-color table (p.8), the Ziggurat Site Description
  card reproduced in the p.9 example, and the component photo on p.5, which shows all three Site
  Description cards (Oasis, Ziggurat, Pyramid) as small thumbnails. See the Apocalypse Dragon section
  below for what was read off those pictures and how reliably.

## Expansion attribution

Every entry's `expansion` is verified against a rulebook, not inferred from the QRS layout:

| Expansion | Source | Entries |
|-----------|--------|---------|
| `BASE` | QRS p.1 | Crystal Mines, Magical Glade, Marauding Orcs, Draconum, Village, Monastery, Mage Tower, Keep, Monster Den, Spawning Grounds, Dungeon, Tomb, Ancient Ruins (13) |
| `LOST_LEGION` | QRS p.2 + Expansion Rulebook p.5 ("New Map Features") | Walls, Deep Mines, Refugee Camp, Maze, Labyrinth (5) |
| `SHADES_OF_TEZLA` | QRS p.2 + Expansion Rulebook p.21 ("New Map Location Tiles") | Hidden Valley Tile, Necropolis Tile, Graveyard Tile (3) |
| `APOCALYPSE_DRAGON` | AD Rulebook p.8 ("New Map Features") + p.9 (Ziggurat card) + p.5 (component photo of all three cards) | Oasis, Ziggurat, Pyramid (3) |

The **Krang** expansion adds **no** sites — its only new rule is the "Flip Back Ability" (Expansion
Rulebook p.18) — which is why the Sites domain uses its own `SiteExpansion` enum
(`BASE`/`LOST_LEGION`/`SHADES_OF_TEZLA`/`APOCALYPSE_DRAGON`) rather than reusing the Enemy Picker's `Expansion` enum:
sites never split Shades of Tezla by faction (a token quirk), never come from Krang, and shouldn't
be coupled to the Token Set's meaning. See `docs/context-sites.md`.

## Category taxonomy

`category` is an **app-side grouping** chosen to power the future sort/group/filter controls
(Sub-issue E / issue #237); it is *not* an official rulebook taxonomy, so the assignments below are
judgment calls open to revision. Definitions:

| Category | Meaning | Members |
|----------|---------|---------|
| `RAMPAGING_ENEMY` | An enemy roaming the map, not a location you own | Marauding Orcs, Draconum |
| `FORTIFIED_SITE` | A defended site you assault and then own | Keep, Mage Tower |
| `ADVENTURE_SITE` | A site you spend an action to *enter and fight* for a reward | Monster Den, Spawning Grounds, Dungeon, Tomb, Ancient Ruins, Maze, Labyrinth, Ziggurat, Pyramid |
| `SETTLEMENT` | A friendly site you *interact* at (recruit / heal) | Village, Monastery, Refugee Camp, Oasis |
| `RESOURCE_SITE` | A site giving a passive start/end-of-turn benefit | Crystal Mines, Deep Mines, Magical Glade |
| `SPECIAL_TILE` | A location tile placed *over* a map space | Hidden Valley Tile, Necropolis Tile, Graveyard Tile |
| `TERRAIN_FEATURE` | A map terrain feature, not a site you occupy | Walls |

Note the one deliberate inconsistency: the **Hidden Valley Tile** is functionally a Magical Glade
(same Healing Essence + Imbued With Magic text) but is categorised `SPECIAL_TILE`, not
`RESOURCE_SITE`, because the rulebook introduces it as a "location tile" placed over a space
alongside Necropolis/Graveyard (Expansion Rulebook p.21) — its structural nature wins over its
functional twin.

The **Oasis** is likewise a judgment call: it grants a Magical-Glade-like start-of-turn bonus (Move 2
if you start your turn there), which would fit `RESOURCE_SITE`, but its dominant identity is a
village-like *interaction* site (recruit Units, buy healing, buy and sell mana crystals), so it is
categorised `SETTLEMENT`.

---

# BASE (Quick Reference Sheet page 1)

### Crystal Mines
`id: crystal_mines` · `category: RESOURCE_SITE` · `expansion: BASE` · QRS p.1

- **Mining:** If you end your turn on a mine, gain one mana crystal of the color that the mine
  produces to your Inventory.

### Magical Glade
`id: magical_glade` · `category: RESOURCE_SITE` · `expansion: BASE` · QRS p.1

- **Healing Essence:** If you end your turn on a magical glade, you can throw away one Wound card
  from your hand or discard pile. This is not the same as Healing and the effect cannot be combined
  with other Healing effects.
- **Imbued With Magic:** If you start your turn on a magical glade during the Day, you gain a gold
  mana token. If you start your turn on a magical glade during the Night, you gain a black mana
  token.

### Marauding Orcs
`id: marauding_orcs` · `category: RAMPAGING_ENEMY` · `expansion: BASE` · QRS p.1

The QRS spells the title "Maurauding Orcs"; the correct spelling "Marauding Orcs" is used here, to
match `docs/rules/enemy-tokens.md`.

- **When Revealed:** Place a green Orc enemy token face up on this space.
- **Effect:** No one can enter a space that is occupied by an Orc enemy token. Orcs can be provoked
  into combat by a player who moves from one space adjacent to them to another space adjacent to
  them.
- **Action:** You can challenge Orcs from an adjacent space as your action.
- **Reward:** If you defeat the Orcs, discard their token and gain Reputation +1.

### Draconum
`id: draconum` · `category: RAMPAGING_ENEMY` · `expansion: BASE` · QRS p.1

- **When Revealed:** Place a red Draconum enemy token face up on this space.
- **Effect:** No one can enter a space that is occupied by a Draconum enemy token. Draconum can be
  provoked into combat by a player who moves from one space adjacent to it to another space adjacent
  to it.
- **Action:** You can challenge a Draconum from an adjacent space as your action.
- **Reward:** If you defeat the Draconum, discard its token and gain Reputation +2.

### Village
`id: village` · `category: SETTLEMENT` · `expansion: BASE` · QRS p.1

- **Recruiting:** Units with the village icon can be recruited here.
- **Healing:** You can buy 1 point of Healing for 3 Influence here.
- **Plundering:** You can plunder a village during another player's turn. You can only plunder a
  village once between each of your turns. If you do, draw two cards and get Reputation -1.

### Monastery
`id: monastery` · `category: SETTLEMENT` · `expansion: BASE` · QRS p.1

- **Recruiting:** Units with the monastery icon can be recruited here.
- **Healing:** You can buy 1 point of Healing for 2 Influence here.
- **Training:** When a monastery is revealed, put the top card of the Advanced Actions deck face up
  in the Units offer. Advanced Actions in the Units offer can be bought at any monastery for 6
  Influence.
- **Burning a Monastery:** You can try to burn a monastery as your action for the turn. If you do,
  you get Reputation -3. Draw a random violet enemy token to fight. Your Units cannot be used in
  this combat. If you defeat the enemy, mark the space with a Shield token and get an Artifact as
  your reward. The monastery is now destroyed.

### Mage Tower
`id: mage_tower` · `category: FORTIFIED_SITE` · `expansion: BASE` · QRS p.1

- **When Revealed:** Place a violet enemy token face down on this space. The token is revealed
  during the Day if a player is adjacent to it.
- **While Unconquered:** Can be assaulted and you get Reputation -1. The defending enemy is
  fortified. If successfully assaulted, mark it with a Shield token and gain a Spell as your reward.
- **While Conquered:** Any player can recruit Units and buy Spells here. Spells can be bought for 7
  Influence plus a mana that is the same color as the Spell being bought.

### Keep
`id: keep` · `category: FORTIFIED_SITE` · `expansion: BASE` · QRS p.1

- **When Revealed:** Place a grey enemy token face down on this space. This token is revealed during
  the Day if a player is adjacent to it.
- **Unconquered Keep:** Can be assaulted and you get Reputation -1. The defending enemies are
  fortified. If successfully assaulted, mark it with a Shield token. You now own that keep.
- **Other Players' Keeps:** Can be assaulted and you get Reputation -1. If the owner is not present,
  draw a random grey enemy token as the defenders. They are fortified. If successful, you get half
  Fame (rounded up) for defeating the defenders and you replace the owner's Shield token with one of
  your own.
- **Your Keep:** You can recruit Units with the keep icon here. If you end your turn on or adjacent
  to a keep you own, your Hand limit is 1 higher for each Keep you own.

### Monster Den
`id: monster_den` · `category: ADVENTURE_SITE` · `expansion: BASE` · QRS p.1

- **While Unconquered:** You may enter a monster den as your action for the turn. If you do, draw a
  brown enemy token to fight. If you fail to defeat it, leave the enemy token face up on the space.
  Next time a player chooses to enter the den, he fights this token.
- **Reward:** If you defeat the enemy, mark the space as conquered with your Shield token and get
  two random mana crystals as your reward. Roll a mana die two times to determine their color. If
  gold is rolled, you choose the color you gain; if black is rolled you get Fame +1 instead of a
  crystal.

### Spawning Grounds
`id: spawning_grounds` · `category: ADVENTURE_SITE` · `expansion: BASE` · QRS p.1

- **While Unconquered:** You may enter the spawning grounds as your action for the turn. If you do,
  draw two brown enemy tokens and fight them. If you fail to defeat them both, any undefeated tokens
  remain face up on the space and any defeated enemies are replaced with a new face down brown enemy
  token — next time a player chooses to enter the grounds, he reveals and fights these tokens.
- **Reward:** If you defeat both enemies, mark the space as conquered with your Shield token and
  gain an Artifact and three random mana crystals as your reward. Roll a mana die three times to
  determine their color. If gold is rolled, you choose the color you gain; if black is rolled you
  get Fame +1 instead of a crystal.
- **Source note:** the replacement of defeated monsters by new face-down brown tokens comes from the
  Quick Reference Sheet. The base Rule Book (p.10, Combat Outcomes 3c) only says the surviving
  monsters are returned face up and stay; it never mentions a replacement draw. **By owner ruling**
  the two do not conflict and both apply: survivors stay face up, and each defeated monster is
  replaced by a face-down brown token. Same rule in `enemy-tokens.md` ("Token pile lifecycle").

### Dungeon
`id: dungeon` · `category: ADVENTURE_SITE` · `expansion: BASE` · QRS p.1

- **While Unconquered:** You can enter a dungeon as your action for the turn. If you do, reveal a
  brown enemy token and fight it. Night rules apply for this combat and Units cannot be used. If you
  defeat the enemy, mark the space with a Shield token and roll a mana die to determine your reward.
  For gold or black, gain a Spell; otherwise, gain an Artifact.
- **While Conquered:** You can enter a conquered dungeon to fight a random brown enemy token with
  the same limitations (Night and no Units). If you defeat it, you get no reward (other than the
  Fame) and you do not mark the space with a Shield token.

### Tomb
`id: tomb` · `category: ADVENTURE_SITE` · `expansion: BASE` · QRS p.1

- **While Unconquered:** You can enter a tomb as your action for the turn. If you do, draw a red
  Draconum enemy token to fight. Night rules apply for this combat, and Units cannot be used. If you
  defeat the enemy, mark the tomb with a Shield token and gain one Spell and one Artifact as your
  reward. Otherwise, discard the enemy token.
- **While Conquered:** You can enter a conquered tomb to fight a random red enemy token with the
  same limitations (Night and no Units). If you defeat it, you get no reward (other than the Fame)
  and you do not mark the space with a Shield token. *(The QRS prints "conquered dungeon" here — a
  QRS copy-paste slip from the Dungeon entry; it means a conquered tomb.)*

### Ancient Ruins
`id: ancient_ruins` · `category: ADVENTURE_SITE` · `expansion: BASE` · QRS p.1

- **When Revealed:** Place a yellow token here face up if it is Day, face down if it is Night. A face
  down token is revealed at the start of the next Day Round, or if someone enters the space.
- **While Unconquered:** You can enter the ancient ruins as your action for the turn. There will
  either be an altar there, or enemies to fight.
- **Altar:** You can pay 3 mana of the color shown on the yellow token as tribute to the altar. If
  you do, mark the space with a Shield token and gain 7 Fame as your reward.
- **Enemies:** Draw the enemies depicted on the yellow token and fight them. Any undefeated enemies
  remain on the space and can be fought later. If you defeat the last enemy here, mark the space with
  a Shield token and get the reward depicted on the yellow token.

---

# LOST LEGION (Quick Reference Sheet page 2 · Expansion Rulebook p.5 "New Map Features")

### Walls
`id: walls` · `category: TERRAIN_FEATURE` · `expansion: LOST_LEGION` · QRS p.2 · Expansion Rulebook p.5

A wall is always between two spaces of the map (Expansion Rulebook p.5), not a space you occupy —
hence `TERRAIN_FEATURE`.

- **Movement:** To cross a wall on the map, you have to pay 1 extra Move point. Terrain discounts
  cannot negate this extra cost. Walls have no effect on movement invoked directly by an effect
  (Flight, etc.).
- **Combat:** When challenging rampaging enemies across a wall, consider the enemies to be fortified
  (walls count as site fortifications). When attacking another player or Volkare across a wall,
  consider the target to be fortified. When assaulting a fortified site across a wall, consider the
  garrison to be double fortified.
- **Provoking:** Your move does not provoke rampaging enemies if the target space of that move is
  separated from the enemy by a wall (i.e. rampaging enemies never attack you across a wall).

### Deep Mines
`id: deep_mines` · `category: RESOURCE_SITE` · `expansion: LOST_LEGION` · QRS p.2 · Expansion Rulebook p.5

- **Mining:** If you end your turn on a mine, choose and gain one mana crystal of one of the colors
  that the mine produces to your Inventory. *(Deep mines work exactly like Crystal Mines except you
  choose among the depicted colors instead of a fixed color — one of two colors in desert and
  forest, one of all four basic colors in the swamp; Expansion Rulebook p.5.)*

### Refugee Camp
`id: refugee_camp` · `category: SETTLEMENT` · `expansion: LOST_LEGION` · QRS p.2 · Expansion Rulebook p.5

- **Recruiting:** You can interact to recruit Units here. For purposes of recruiting, you may
  consider this to be any of the depicted sites. Units that require more advanced sites for
  recruitment have their cost increased. For Units that can be recruited on multiple sites, choose
  the cheapest option. *(Expansion Rulebook p.5 spells it out: recruit any Unit from the offer; a
  Unit that can be recruited in a Village costs its normal price, one recruitable only in a
  keep/mage tower/monastery costs 1 Influence more, and a city-only Unit costs 3 more. All regular
  interaction rules — including Reputation — still apply.)*

### Maze
`id: maze` · `category: ADVENTURE_SITE` · `expansion: LOST_LEGION` · QRS p.2 · Expansion Rulebook p.5

Maze and Labyrinth are "new adventure sites" (Expansion Rulebook p.5). They share the same
enter/choose-path/fight structure; the two differ only in the enemy fought and the reward tier (the
Labyrinth adds an Advanced Action).

**Path cost → reward.** The amount of Move you pay picks both the path and its reward. The QRS
text only lists the three rewards in order ("two crystals of your choice, a Spell, or an
Artifact"); the pairing comes from the Maze Site Description card pictured in Expansion Rulebook
p.5, whose reward row labels the crystals **2**, the Spell **4** and the Artifact **6**, and from
the rulebook text ("the amount of Move points you spend determines what your reward will be"; the
Shield goes on "one of the three numbers, according to the Move points you paid"):

| Move paid | Maze reward | Labyrinth reward |
|-----------|-------------|------------------|
| 2 | two mana crystals of your choice | two mana crystals of your choice + an Advanced Action |
| 4 | a Spell | a Spell + an Advanced Action |
| 6 | an Artifact | an Artifact + an Advanced Action |

Further Expansion Rulebook p.5 details: paying less than 2 Move means you failed to enter and
nothing happens; the crystals are *chosen*, never rolled (unlike a Monster Den's); you may pay the
Move with separate Move effects played now (leftover Move points from the movement part of your
turn cannot be used), and a Unit can only provide that Move if it is the one Unit you chose to take
with you.

- **Entering:** You may enter a maze as your action. If you do so, you may choose one ready
  unwounded Unit to accompany you. You cannot use any Unit other than the chosen one during the
  entire action. Then choose a path and fight.
- **Choosing Path:** Pay 2, 4, or 6 Move. (Move points left from the Move phase cannot be used for
  this.)
- **Combat:** Draw and fight a **brown** (Dungeon Monster) enemy token. Whether you defeat it or
  not, discard it afterwards (next time, a new token will be drawn). *(The QRS text literally says
  a "tan" enemy token. There is no tan pile: it means the brown Dungeon Monster pile, as Expansion
  Rulebook p.5 confirms — "a random brown monster enemy token (in a maze)".)*
- **Reward:** If you defeat it, claim your reward according to the amount of Move points you have
  paid — 2 Move: two crystals of your choice; 4 Move: a Spell; 6 Move: an Artifact (see the table
  above). Put your Shield on the corresponding spot on the map to mark this path as conquered.
- **Partially Conquered:** Another player may enter the maze, but will have to choose another path.
  No player may successfully conquer the same maze twice, and each path may be conquered only once.
- **Final Scoring:** During final scoring, each maze provides 2 Fame (toward the Greatest Adventurer
  title) for anyone who has a Shield token on it. *(Expansion Rulebook p.5; not printed on the QRS.)*

### Labyrinth
`id: labyrinth` · `category: ADVENTURE_SITE` · `expansion: LOST_LEGION` · QRS p.2 · Expansion Rulebook p.5

- **Entering:** You may enter a labyrinth as your action. If you do so, you may choose one ready
  unwounded Unit to accompany you. You cannot use any Unit other than the chosen one during the
  entire action. Then choose a path and fight.
- **Choosing Path:** Pay 2, 4, or 6 Move. (Move points left from the Move phase cannot be used for
  this.)
- **Combat:** Draw and fight a **red Draconum** enemy token. Whether you defeat it or not, discard
  it afterwards (next time, a new token will be drawn). *(Expansion Rulebook p.5: "a random Draconum
  enemy token (in a labyrinth)".)*
- **Reward:** If you defeat it, claim your reward according to the amount of Move points you have
  paid — 2 Move: two crystals of your choice; 4 Move: a Spell; 6 Move: an Artifact (see the table
  under Maze). In all three cases, you also gain an Advanced Action. Put your Shield on the
  corresponding spot on the map to mark this path as conquered.
- **Partially Conquered:** Another player may enter the labyrinth, but will have to choose another
  path. No player may successfully conquer the same labyrinth twice, and each path may be conquered
  only once.
- **Final Scoring:** During final scoring, each labyrinth provides 2 Fame (toward the Greatest
  Adventurer title) for anyone who has a Shield token on it. *(Expansion Rulebook p.5; not printed on
  the QRS.)*

---

# SHADES OF TEZLA (Quick Reference Sheet page 2 · Expansion Rulebook p.21 "New Map Location Tiles")

### Hidden Valley Tile
`id: hidden_valley_tile` · `category: SPECIAL_TILE` · `expansion: SHADES_OF_TEZLA` · QRS p.2 · Expansion Rulebook p.21

The Hidden Valley location tile "acts like a Magical Glade" (Expansion Rulebook p.21) — same Healing
Essence and Imbued With Magic text — with an added move cost.

- **Healing Essence:** If you end your turn on a Hidden Valley Tile, you can throw away one Wound
  card from your hand or discard pile. This is not the same as Healing and the effect cannot be
  combined with other Healing effects.
- **Imbued With Magic:** If you start your turn on a Hidden Valley Tile during the Day, you gain a
  gold mana token. If you start your turn on a Hidden Valley Tile during the Night, you gain a black
  mana token.
- **Movement:** The move cost of the Hidden Valley space is 2.

### Necropolis Tile
`id: necropolis_tile` · `category: SPECIAL_TILE` · `expansion: SHADES_OF_TEZLA` · QRS p.2 · Expansion Rulebook p.21

- **Eternal Night:** During the Day, Night rules apply in a Necropolis Tile.
- **Imbued With Magic:** At Night, if you start your turn on a Necropolis Tile, then you gain a
  black mana **token** (QRS p.2 — a token, not a crystal; black mana can never be held as a
  crystal).
- **Movement:** The move cost of the Necropolis space is 2.

### Graveyard Tile
`id: graveyard_tile` · `category: SPECIAL_TILE` · `expansion: SHADES_OF_TEZLA` · QRS p.2 · Expansion Rulebook p.21

- **Eternal Night:** During the Day, Night rules apply in a graveyard.
- **Imbued With Magic:** At Night, if you start your turn in a graveyard, then you gain a black mana
  **token** (QRS p.2 — a token, not a crystal, as for the Necropolis).
- **Movement:** The move cost of the Graveyard space is determined by the terrain type shown on the
  space it covers (just like a Ruins tile). The fact that Night rules apply while in a graveyard
  does not affect the Move cost of the terrain it is in (so to move into a forest space that has a
  graveyard in it will still cost 3 Move points during the Day).

---

# APOCALYPSE DRAGON (AD Rulebook — no Quick Reference Sheet)

The Apocalypse Dragon expansion has no Quick Reference Sheet, so these three Site Description cards
are transcribed from the AD Rulebook: the Oasis paragraph and the shared Ziggurat/Pyramid rules under
"New Map Features" (p.8), the floor→enemy-color table (p.8), the Ziggurat card reproduced in the p.9
example (legible at high zoom), and the p.5 component photo, which shows **all three** Site
Description cards — Oasis, Ziggurat and Pyramid — as small thumbnails. (An earlier draft of this doc
said the rulebook never shows the Pyramid card; that was wrong — it is the third card on p.5.)

How reliable each picture-derived detail is, called out here rather than resolved silently (per this
repo's rules-doc discipline):

- **Pyramid rewards — verified.** The p.5 thumbnail shows two crystals on every floor's reward icon
  (plus a Spell on floor 2 and an Artifact on floor 3), and the project author confirmed the wording
  against the physical Pyramid card: floor 1 two crystals of your choice / floor 2 a Spell and two
  crystals of your choice / floor 3 an Artifact and two crystals of your choice. This is **not** the
  Ziggurat's reward ladder (an earlier draft wrongly inferred the two were identical; issue #348).
- **Oasis prices — verified.** Read off the p.5 thumbnail and confirmed by the project author
  against the physical Oasis card; see the Oasis entry.
- **Trap table — partly legible.** Each floor's trap is chosen by rolling mana dice and picking a
  rolled color; the attack for each color is an icon row on the card. The Ziggurat row (p.9 card) is
  transcribed below as far as it can be read; the Pyramid's row on the p.5 thumbnail has the same
  layout (six die colors, same icon shapes) but no number on it is legible.

**Trap table (Ziggurat card, AD Rulebook p.9).** One entry per mana-die color, in the card's order:

| Die color | Trap attack | Confidence |
|-----------|-------------|------------|
| Blue | Ice Attack 2 | legible (blue Ice attack icon); **Unverified - check the physical component** |
| Red | Fire Attack 2 | legible; confirmed by the p.9 example text ("the Fire 2 attack from that trap" after choosing red) |
| White | a physical Attack (value unreadable) plus one ability icon | **Unverified - check the physical component** |
| Green | a physical Attack (value unreadable) plus what looks like the Poison icon | **Unverified - check the physical component** |
| Gold | Psychic Attack 4 | legible (purple Psychic attack icon); **Unverified - check the physical component** |
| Black | a physical Attack (value unreadable) plus two ability icons | **Unverified - check the physical component** |

Whether the Pyramid's trap values match the Ziggurat's is **Unverified - check the physical
component.**

### Oasis
`id: oasis` · `category: SETTLEMENT` · `expansion: APOCALYPSE_DRAGON` · AD Rulebook p.8

A new inhabited map feature; it interacts like a village and also revitalizes you. Categorised
`SETTLEMENT` for its village-like interaction despite the Magical-Glade-like Move bonus (see the
"Category taxonomy" note above).

- **Interaction:** During interaction at an oasis, you may recruit Units that can be recruited at
  villages (Units with the village icon), buy healing, and buy and sell mana crystals (AD Rulebook
  p.8). The prices are printed only on the Oasis Site Description card (AD Rulebook p.5 thumbnail):
  - **Healing:** 1 point of Healing for 3 Influence (the same price as a Village).
  - **Crystal trading:** sell a mana crystal for 2 Influence; buy a mana crystal for 4 Influence.

  Confirmed by the project author against the physical Oasis card (first read off the p.5
  thumbnail; the card's own section headings read as "Recruiting", "Healing", "Crystal Trading" and
  "Revitalized").
- **Revitalizing:** An oasis also revitalizes you; if you start your turn on an oasis, you get Move 2.
  *(The physical Oasis reminder token states the same: "Gain +2 Move for starting on the Oasis
  Site.")*

### Ziggurat
`id: ziggurat` · `category: ADVENTURE_SITE` · `expansion: APOCALYPSE_DRAGON` · AD Rulebook p.8-9

Ziggurat and Pyramid are new adventure sites fought across three ascending floors. They share the
same enter / trap / fight-or-ascend structure, differing in the enemy colors drawn per floor and in
their rewards (the Pyramid adds two crystals of your choice to every floor's reward — see the
Pyramid entry).

- **Entering:** You may enter a ziggurat as your action; as usual for an adventure site, you can
  ignore it even if you are on its space. You start on Floor 1 and continue until you leave. Units
  cannot be used (the card says so in those words) for the whole action part of your turn, neither
  to activate their abilities nor to assign damage to them. Healing may be used before combat
  starts, and **only** Wounds added to your hand during combat count toward knockout — so Wounds
  taken from the traps beforehand do not (AD Rulebook p.8; the trap consequence is an owner-confirmed
  reading).
- **Floors:** On each floor you encounter a trap and then decide whether to fight an apocalypse
  possessed enemy and leave, or ascend to the next floor. Floor 1: roll 3 mana dice, then fight an
  apocalypse possessed **green** enemy or ascend to floor 2. Floor 2: roll 2 mana dice, then fight an
  apocalypse possessed **purple** enemy or ascend to floor 3. Floor 3: roll 1 mana die, then fight an
  apocalypse possessed **brown** enemy and leave. To fight, reveal a random possessed enemy token
  together with a random enemy token of the floor's color and combine them into an *apocalypse
  possessed enemy* — the same possessed-enemy combination the Enemy Picker handles (issue #189; the
  Psychic Attack / possessed-token rules live with the Enemy Picker, not here), not re-specified in
  this entry.
- **Traps:** After rolling, choose one of the colors rolled (on floor 3 there is only one die, so no
  choice) and face the corresponding trap shown on the Site Description card. Block its attack or
  assign its damage as if in combat. A trap cannot be prevented from attacking, but effects that
  reduce the value of an attack still apply. The per-color attacks are in the trap table at the top
  of this section (partly unverified).
- **Reward:** If you defeat the enemy, claim that floor's reward — Floor 1: two random mana crystals;
  Floor 2: a Spell; Floor 3: an Artifact (Ziggurat card, AD Rulebook p.9; the p.9 example also says
  floor 1 pays "two random mana crystals") — and mark that floor with your Shield token on the
  corresponding number. Because you defeated an apocalypse possessed enemy, you also gain an
  Apocalypse Faction token. If you do not defeat the enemy, discard the tokens and the action ends
  with no reward.
- **Partially Conquered:** You may not enter the same ziggurat again once you have conquered a floor
  of it. Another player may enter, but may not leave on a floor already marked, and may not ascend to
  a floor if that floor and all floors after it are already marked. If all three floors are marked, no
  one may enter it again.
- **Final Scoring:** During final scoring, each ziggurat provides 2 Fame (toward the Greatest
  Adventurer title) for anyone who has a Shield token on it.

**Worked example (AD Rulebook p.9).** Coral enters a ziggurat as her action. Floor 1: she rolls three
mana dice (green, green, red), picks red and chooses **not** to block its Fire 2 trap, so she takes a
Wound into her hand (allowed: a trap is blocked *or* its damage is assigned, as in combat). Arythea
has already claimed floor 2 of this ziggurat, so Coral may not leave on floor 2. Her choices are
therefore: fight an apocalypse possessed **green** enemy on floor 1 and leave, or ascend **through**
floor 2 to floor 3 — meeting the floor-2 trap *and* the floor-3 trap on the way — and then fight an
apocalypse possessed **brown** enemy and leave. She stays on floor 1; winning would pay that floor's
reward, two random mana crystals (each rolled on a mana die, `quests.md` "Gaining a random mana
crystal"). What the example settles: a floor someone else has already marked can still be passed
through, and you still face its trap on the way up; you just can't stop and fight there.

### Pyramid
`id: pyramid` · `category: ADVENTURE_SITE` · `expansion: APOCALYPSE_DRAGON` · AD Rulebook p.5, p.8

The Pyramid shares the Ziggurat's enter / trap / fight-or-ascend structure, partial-conquest and
2-Fame final scoring (AD Rulebook p.8 states these rules for both sites together). It differs in two
ways: the enemy colors drawn per floor (**gray / white / red** instead of green / purple / brown, per
the AD Rulebook p.8 floor→color table), and the rewards, which add two crystals of your choice to
every floor (Pyramid card on the AD Rulebook p.5 component photo, confirmed by the project author
against the physical card).

- **Entering:** You may enter a pyramid as your action; as usual for an adventure site, you can ignore
  it even if you are on its space. You start on Floor 1 and continue until you leave. Units cannot
  be used for the whole action part of your turn, neither to activate their abilities nor to assign
  damage to them. Healing may be used before combat starts, and **only** Wounds added to your hand
  during combat count toward knockout (AD Rulebook p.8).
- **Floors:** A pyramid works like a ziggurat, differing in the colors of the enemies you fight (and
  in its rewards, below). Floor 1: roll 3 mana dice, then fight an apocalypse possessed **gray** enemy or ascend
  to floor 2. Floor 2: roll 2 mana dice, then fight an apocalypse possessed **white** enemy or ascend
  to floor 3. Floor 3: roll 1 mana die, then fight an apocalypse possessed **red** enemy and leave.
  To fight, reveal a random possessed enemy token together with a random enemy token of the floor's
  color and combine them into an apocalypse possessed enemy (as with the Ziggurat).
- **Traps:** After rolling, choose one of the colors rolled (on floor 3 there is only one die, so no
  choice) and face the corresponding trap shown on the Site Description card. Block its attack or
  assign its damage as if in combat. A trap cannot be prevented from attacking, but effects that
  reduce the value of an attack still apply. *(Per-color values: see the trap table at the top of
  this section; whether they match the Ziggurat's is unverified.)*
- **Reward:** If you defeat the enemy, claim that floor's reward — Floor 1: two mana crystals of your
  choice; Floor 2: a Spell and two mana crystals of your choice; Floor 3: an Artifact and two mana
  crystals of your choice — and mark that floor with your Shield token on the corresponding number. Because you defeated an apocalypse possessed enemy, you also gain an
  Apocalypse Faction token. If you do not defeat the enemy, discard the tokens and the action ends
  with no reward.
- **Partially Conquered:** You may not enter the same pyramid again once you have conquered a floor of
  it. Another player may enter, but may not leave on a floor already marked, and may not ascend to a
  floor if that floor and all floors after it are already marked. If all three floors are marked, no
  one may enter it again.
- **Final Scoring:** During final scoring, each pyramid provides 2 Fame (toward the Greatest
  Adventurer title) for anyone who has a Shield token on it.

---

## Status

First-draft transcription from the QRS + Expansion Rulebook + AD Rulebook, **pending verification by
the project author against the physical Site Description cards** (same sourcing caveat as
`docs/rules/enemy-tokens.md`). The `category` taxonomy in particular is an app-side grouping open to
revision (see above). For the three Apocalypse Dragon sites, the Pyramid rewards are verified against
the physical card, and so are the Oasis prices; still open is most of the trap table
(white / green / black values, and whether the Pyramid's traps match the Ziggurat's) — all detailed in
the Apocalypse Dragon section above and worth checking against the physical Site Description cards.

---

## Additional rulings (Walkthrough)

Rulings for the **base-game** sites that the Ultimate Edition **Walkthrough**
(`Mage-Knight-Board-Game-Ultimate-Edition-Walkthrough.pdf`, chapters VII "Revealing New Tiles" and
VIII "Night Rules") spells out but the Site Description cards / QRS entries above leave out. They
add detail; none of them contradicts a card above. General rules these lean on (end-of-turn order,
safe spaces, rewards, Night mana) are in `round-and-turn-structure.md` and `reference-tables.md`;
city rules are in `cities.md`.

### Village (Walkthrough p.9)
- Plundering is **not an action**. You do it **after your turn has ended**, during another
  player's turn: announce it, take Reputation -1, draw two cards, and plan your next turn with them.
- The village is unaffected: you can still recruit and buy Healing there, and if you stay you may
  plunder it again after your next turn (losing Reputation each time).
- You may also plunder the village you're on **before your first turn of a Round**.
- Recruiting a Unit does **not** refill the Unit offer; it is refilled only at the start of the next
  Round.

### Crystal Mines (Walkthrough p.13)
- The crystal arrives **after you announce the end of your turn**, so you can't use it that turn.
- Staying on the mine for consecutive turns gives a crystal each turn, up to the limit of 3 crystals
  of one colour.
- If you **announce the End of the Round** you don't play a turn, so you get nothing from the mine
  (and likewise no Wound removal on a Magical Glade).

### Magical Glade (Walkthrough p.12)
- Healing Essence is **not regular Healing**: it can't heal Units, but unlike regular Healing it
  can take the Wound from your **discard pile**.
- The Imbued With Magic mana token must be used **before the end of that turn** or it disappears.
- A Resting (or exhausted) Hero still gets the end-of-turn benefit of the space they're on
  (Walkthrough p.12, "Resting" / "Exhaustion").

### Keep (Walkthrough pp.13-14)
- A garrison revealed by a Hero moving adjacent **during the Day** stays **face up, even at
  Night**. A garrison not revealed before Night falls stays **face down all Night** unless someone
  assaults the keep.
- Unlike rampaging enemies, the garrison **doesn't restrict movement** on adjacent spaces and
  **can't be attacked from an adjacent space** - you must move onto the keep (an assault).
- Entering the keep **ends your movement** immediately - you can't pass through an unconquered keep.
- A **failed** assault: return to the space you moved in from. You may try again next turn (another
  Reputation -1).
- The garrison is fortified as if it had the Fortified icon: Ranged Attacks can't target it in the
  Ranged and Siege phase (Siege only, or wait for the Attack phase). A garrison token that **also**
  has the Fortified ability is fortified twice - not even Siege Attacks work in that phase.
- Rampaging enemies provoked by the assaulting move **join the fight**; they are **not** fortified,
  and you don't need to defeat them to conquer the keep. (Recommended: deal with them first, or
  approach without provoking them.)
- You **can't recruit** at a keep on the turn you conquer it - the assault was your action.
- Hand-limit example: owning three keeps and ending your turn on or next to any one of them gives
  +3.
- **Another player's keep:** if the owner is **in** it, assaulting it is a Player vs. Player attack.
  If not, draw a random grey garrison; on success you get **half Fame (rounded up)** and replace
  their Shield with yours; on failure **discard** the drawn token (a new random one defends next
  time) and return to the space you attacked from. Every such attempt costs Reputation -1, owner
  present or not.

### Mage Tower (Walkthrough p.14)
- Works like a neutral keep with a **violet** garrison: revealed when someone is adjacent by Day,
  hidden at Night unless assaulted; fortified defenders; Reputation -1 per assault. (Example from the
  book: a tower on desert costs Move 5 to assault by Day.)
- Your Shield on a conquered tower only records that **you broke its garrison** - it doesn't make
  the tower yours. **Any** player may interact there afterwards.
- The conquest reward Spell is **chosen at the end of your turn** from the 3-card Spell offer, goes
  **on top of your Deed deck**, and the offer is refilled (remaining cards shift down, the new card
  enters at the **top**). Rewards are claimed **before** you draw, so you'll likely draw the Spell
  at once.
- Buying a Spell needs 7 Influence **and** a mana of the Spell's colour - remember only one Source
  die per turn.

### Monastery (Walkthrough p.15)
- The Advanced Action drawn when a monastery is revealed goes to the **Unit offer**, not the Advanced
  Action offer; it can be learned at **any** monastery. Several can be bought in one turn if several
  are available.
- Advanced Actions in the Unit offer aren't refilled mid-Round. At the End of the Round unbought ones
  go to the **bottom** of the Advanced Action deck, and one new card is added per monastery on the
  map that **hasn't been burned**.
- Burning is your **action** - not possible after interacting there (or after any other action).
  Your Units can neither be activated nor be assigned damage in that fight.
- Win: an **Artifact** at the end of your turn, Shield on the space, and the monastery becomes an
  empty space. The Advanced Action it already put in the Unit offer **stays** (learnable elsewhere),
  but it adds **no** new card at the next Round. Lose: nothing happens beyond the Reputation loss
  (and any Wounds).
- Gaining an Artifact: draw **two**, keep one on top of your Deed deck, put the other on the
  **bottom** of the Artifact deck. Gaining several in one turn: draw that many **plus one**, keep
  the ones you gain in any order, return one to the bottom.

### Monster Den (Walkthrough p.15)
- An adventure site can be **ignored** entirely - you may move through or stop on it, even with an
  undefeated enemy token there, as long as you don't announce you're entering.
- Entering is your action for the turn (not possible after another action, e.g. fighting a
  rampaging enemy).
- The two reward crystals are claimed at the end of your turn, rolled on a **spare** mana die (not
  one from the Source). **Gold** lets you choose the colour **even at Night**; **black** gives Fame +1
  instead of that crystal.
- If you lose, you **stay on the space**; the undefeated token goes back on the space face up (or
  face down if you prefer, but then anyone may look at it at any time).
- Entering an adventure site never changes Reputation.

### Dungeon (Walkthrough p.15)
- Your Units **won't go in** - no Unit abilities, no assigning damage to Units.
- **Night rules** apply even by Day: no gold mana; black mana is usable (e.g. for Spells' strong
  effects).
- On a failed fight, **discard** the enemy token; the next visitor draws a new one.
- A conquered dungeon can be entered again by the same or another player: a new random brown enemy,
  same conditions, Fame only - no Shield, no reward.

### Ancient Ruins (Walkthrough p.16, p.18)
- A face-down (Night) ruins token is revealed at the start of the next Day **or when someone moves
  onto the space** - and that player can still decide whether to enter after seeing it.
- **Altar:** paying the 3 mana gives the 7 Fame **immediately**; discard the ruins token and mark the
  space with your Shield. If you can't or won't pay, nothing happens.
- **Enemies:** if you don't defeat both, the undefeated ones stay (you may leave them face up, but
  keep the ruins token visible so they aren't mistaken for rampaging enemies or garrisons).
  **Defeated enemies are not replaced.** Whoever defeats the **last** enemy removes the ruins token,
  marks the space with their Shield and claims the reward at the end of their turn.
- **Orcs and Draconum met in ruins give no Reputation** when defeated.
- Rewards: **Artifact** (as at a monastery: draw 2, keep 1); **Spell** (from the Spell offer, as at
  a mage tower); **Advanced Action** (from the **Advanced Action offer**, not the monastery cards in
  the Unit offer; refill the offer); **four crystals** (one of each basic colour); **Unit** (any one
  Unit from the offer, free, regardless of where it can normally be recruited; you still need a free
  Command token or must disband a Unit - and you may resolve a Level up gained this turn first to
  get the Command token).
- Red and white enemy tokens can turn up in ruins, including Cold Fire attackers (only Cold Fire
  Blocks are efficient against Cold Fire; only Units with **both** Fire and Ice resistance resist
  it).

### Core tile sites (Walkthrough p.16)
- **Spawning Grounds** play like a Monster Den, **Tomb** like a Dungeon, and **Draconum** like
  Marauding Orcs - with stronger enemies and bigger rewards. Each similar pair is printed on the two
  sides of one Site Description card.

### Night visibility (Walkthrough p.18)
- Ruins tokens are placed face down at Night (see above).
- Keep and mage tower garrisons not already revealed stay hidden until assaulted.
- **Cities** are revealed whenever a Hero is adjacent, Day **or Night** (`cities.md`).
- Rampaging enemies are always visible.
