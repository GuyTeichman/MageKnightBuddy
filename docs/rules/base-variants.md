# Base game variants

Source: `Mage-Knight-Board-Game-Ultimate-Edition-Rule-Book-September-2018.pdf` (abbreviated **Rule Book**), "Scenario Book - II. Variant Rules", pp.16-17, and "Scenario List - City Levels", p.18.

Optional rules from the base Rule Book. Expansion variants (Lost Legion, Krang, Shades of Tezla, Apocalypse Dragon) live in their own docs. Several scenario docs refer to these by name (e.g. "the four competitive Spells", "Night Arrival", "Megapolis").

## How to use variants (Rule Book p.16)

- Play your first few games with the standard rules only.
- Use a variant only if **all players agree**.
- Agree and announce the scenario **and** the variants **before the game starts** - before Hero selection.
- Don't use too many at once; it's easy to forget which apply.
- A variant your group always uses may be adopted as a standard rule (then these points stop applying to it).
- Drop your usual variants when teaching new players: play **The First Reconnaissance** with no variants.

## Friendly Game (Rule Book p.16)

For groups that aren't very competitive, or mixed-experience groups. Use any of these:

- **No Interactive Spells** - remove the four Spells that hinder other players: **Mana Meltdown, Mana Claim, Mind Read, Energy Flow**, cards **#109-112**: Mana Meltdown #109, Mana Claim #110, Mind Read #111, Energy Flow #112 (the book lists only the names and the range together; the one-to-one mapping is read off the Spell card scans in the TTS mod, issue #383). These are the same "four competitive Spells" that the solo and cooperative scenario docs remove at setup.
- **No Interactive Skills** - remove the Skills that affect other players: those marked with the interactive icon (their description on the Skill Description card also has a darker background).
- **No Player vs. Player Combat** - players may not attack each other. A player who ends their movement on another player's space (except a city or the portal) is subject to **Forced Withdrawal** (`round-and-turn-structure.md`).
- **Friendly Mana** - during the **Day**:
  - you can't use a **gold** die as a basic colour if an unused die **of that colour** is in the Source (with a red die available, you must take the red die to power a red card, not the gold one);
  - you can't **reroll or reset** a gold die while any **non-gold** die remains in the Source.

## Map Variability (Rule Book p.16)

- **Map Shape and Number of Tiles** - the scenario's map shape and tile counts are only recommendations. Choose other shapes (`map-shapes.md`) or tile numbers (even the number of cities) to get more/less interaction or more/less to explore.
- **Random Tiles Orientation** - normally a tile's orientation is fixed. With this variant, each revealed tile (at setup or in play) is **rotated randomly**: add it to the map **face down** (so nobody sees its orientation), then flip it over along an axis that is **chosen before** seeing the tile. The corner symbols must still connect, but now circles may connect to stars, making irregular shapes.
- **Random Cities** - whenever a city tile is revealed, **draw a random City card** and put **that** city on the tile's central space, whatever colour the space shows. Usable even in scenarios that name a fixed city (e.g. the Green city in Druid Nights): use the tile the scenario names, but put a random city on it when it is revealed - the scenario usually fixes the tile for its surroundings, not for the city's colour.

## Auctioning the Heroes (Rule Book p.16)

Normally the first player to choose a Hero is compensated by picking their first Tactic **last**. If that's not enough compensation for a strong Hero:

1. Randomly determine the Hero-selection order as usual.
2. When a player picks a Hero, they ask the others whether they agree. If everyone agrees, they take the Hero and their selection is over.
3. Any player who **hasn't picked a Hero yet** may object and offer to **sacrifice 1 or more Fame** to get that Hero instead. The original picker must **match** the offer or give the Hero up.
4. If more players are interested, each new offer must be **higher**. It goes round like an auction, except that players **earlier** in the selection order only need to **match** the current offer, not beat it.
5. When nobody raises, the player who offered the most (ties: the one earlier in selection order) takes the Hero and loses that Fame. Everyone else loses nothing; selection continues with the next player (or the same player again if they lost the auction).
6. **Negative Fame:** mark it by putting the Shield on the **last row** of the Fame track, counting back from the end - e.g. space **118** means **-2** (so 119 = -1). The Hero is still level 1, and nothing happens when the token passes the end of the last row; it simply continues on the first row.
7. **First-Round Tactics** are picked in **reverse Hero-selection order**, regardless of Fame (to compensate whoever came last in the auctions).

## Daytime Variability (Rule Book p.16)

Normally scenarios go Day, Night, Day, Night...

- **Night Arrival** - start with a **Night** Round. Harder: mana is harder to use, forests are slower, and you can't see who defends keeps and mage towers or what's in ruins. Recommended: at setup, reroll the mana dice until **no gold and no black** shows.
- **Darkness is Coming** - start with a **Day** Round. At the **end of each Round**, roll **two mana dice**: if **either** shows **black**, Night falls and **every remaining Round is Night** until the end of the game. Otherwise the next Round is **another Day**, and you roll again at its end.

## Rampage! (Rule Book p.17)

A side quest that can be added to any scenario. The kingdom is under heavy raids and people distrust everyone.

- Every Hero **starts at -2 Reputation** (the book adds "i.e. a -1 penalty to interaction"; for how positions map to printed modifiers see `docs/context-scoring.md`).
- **At the end of each Day:** roll a mana die for **each space where a rampaging enemy was defeated**. On a **warm** colour - **red, green or gold** - draw a **new enemy** onto that space (of the type that space normally holds: the usual green orc or red draconum token).
  - On **gold**, also add one **brown** enemy on that space next to the green/red token. You must fight **both** there; the space counts as holding a rampaging enemy while **at least one** of the tokens remains. You gain **Reputation +1 per enemy token** defeated.
- **At the end of each Night:** the same, but the **cold** colours - **white, blue or black** - trigger it, and **black** adds the extra brown enemy.
- Not stated: whether a space that already holds a re-spawned enemy gets rolled for again. The wording ("each space where a rampaging enemy was defeated") reads most naturally as spaces that are currently **empty** because their enemy was defeated.

### More Rampage! (Rule Book p.17)

An even harsher version:
- Every Hero **starts at -4 Reputation** (the book: "a -2 penalty to interaction").
- At the end of each Day or Night, roll for each defeated rampaging enemy as above, but the rampaging (green/red) token is **always** added; a warm colour (by Day) or cold colour (by Night) **also** adds the brown one.

## Interactive Combat (Rule Book p.17)

Another player oversees your fight and makes a small hidden choice. Recommended especially for two players.

- Applies whenever a player starts a fight against a **single enemy** (rampaging, a dungeon monster, the last defender left in a city, etc.).
- The player who played **before** the fighting player takes a spare mana die and secretly sets it to a colour, hiding it under their hand:
  - **White:** the enemy has **+1 Armor in the Ranged and Siege Attack phase**.
  - **Red:** the enemy has **+1 Attack**.
  - **Blue:** the enemy has **+1 Armor in the Attack phase**.
  - In each of those three cases the enemy is worth **+1 Fame** when defeated.
  - **Black** (or green or gold, by mistake): no bonus and no extra Fame.
- Revealing: at the start of the Ranged and Siege Attack phase, reveal the die if it is white, otherwise say "It is not white". At the start of the Block phase, reveal it if red, otherwise say "It is not red". At the start of the Attack phase, reveal it if not yet revealed, whatever its colour.
- Designer note (p.17): watch the fighting player's style. White can stop them shooting the enemy down at range, red can make a nasty special attack worse, and the +1 Armor can even let a (resistant) enemy survive - but if the player would have used a big enough Attack or Block anyway, the bonus just hands them +1 Fame.

## More Deckbuilding (Rule Book p.17)

Two variants for tuning your deck more during the game; not for your first few games. Heroes grow stronger faster, so consider raising city levels.

**Running out of Advanced Actions** (both variants, especially with 4 players or when cards that gain extra Advanced Actions come out early): the **monastery** part of the Unit offer is hit first - deal none there if none are left. If there aren't enough to replenish the Advanced Action offer, use as many as there are. If none are left, a player who should take one gets nothing.

### Action Upgrades

1. At the end of **each Night except the final one** (twice in a standard 6-Round scenario), reveal **number of players + 1** Advanced Action cards.
2. Each player scores their deck's strength, using the first three lines of the Achievements scoring:
   - **2 points** per Artifact or Spell;
   - **1 point** per Advanced Action;
   - **1 point** per two crystals;
   - Units: **points equal to each Unit's level** (Wounded Units count half, rounded down).
3. Add **3 points for every level you are above the lowest-level player**, and announce the total.
4. Starting with the **lowest** total (ties: lower Fame; still tied: whoever played **later** in the last Round), each player **may** take one of the revealed Advanced Action cards into their deck. If they do, they must **throw away** one of their own **Action** cards (Basic or Advanced), and the new card must either be the **same colour** as the thrown-away card or **share at least one type icon** (upper-left corner) with it.
5. Unpicked cards go to the **bottom** of the Advanced Action deck.
6. Shuffle decks well before the next Round.

Suits slower-paced groups: it gives a planned break once or twice a game to review your deck (and, if you agree, others' decks).

### Drafting at the Start

1. After Heroes are distributed - but **before** the map is set up, the dice rolled, or the offers revealed - deal **four** Advanced Action cards at random to each player.
2. Each player keeps one, sets it aside, and passes the rest **clockwise**. Repeat until each player has **three** set aside; shuffle the leftover cards back into the Advanced Action deck.
3. Keep the drafted cards secret and safe (ideally off the table so they don't get shuffled into your deck by accident).
4. At the end of **each Day Round**, when shuffling decks, each player shuffles **one** of their drafted cards into their deck.
5. Usable in scenarios with fewer than six Rounds - players just don't get to use all their cards.

## City Levels and Megapolis (Rule Book p.18)

- **City Levels:** experienced players may raise the scenario's city levels, especially with Cooperative City Assault. Even a level 11 city can fall to one well-prepared player. See `cities.md`.
- **Megapolis:** two cities joined into one big city - see `megapolis.md`.

## Status

All variants transcribed from Rule Book pp.16-18 text. Two interpretation notes are flagged inline (which number is which of the four interactive Spells; which spaces Rampage! rolls for).
