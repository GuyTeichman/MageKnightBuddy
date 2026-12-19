# Enemy abilities, attack types & combat modifiers

Ground-truth definitions of every enemy-token ability, attack type and combat modifier across the
base game and the expansions (issue #358). `enemy-tokens.md` and `docs/context-enemy-picker.md` name
these keywords and record which token has which; **this** file says what each one *does*. The Enemy
Picker narrates rather than simulates combat ([ADR-0006](../adr/0006-enemy-picker-owns-pile-state-but-models-no-map.md)),
so most of this is reference for the ability info window (`EnemyAbilityText.kt`), not logic the app
computes.

Sources and the short names used below:

| Short name | Book | Pages used |
|------------|------|-----------|
| **Rule Book** | Mage Knight Ultimate Edition Rule Book (Sept 2018) | pp.8-10 (combat), p.24 (Enemy Token Abilities summary) |
| **QRS** | Mage Knight Quick Reference Sheet | p.2 ("Enemy Token Abilities" block) |
| **Walkthrough** | Mage Knight Ultimate Edition Walkthrough | pp.11, 14, 16 (worked examples) |
| **Lost Legion** | Expansion Rule Books (Sept 2018), The Lost Legion section | p.6 |
| **Tezla** | Expansion Rule Books (Sept 2018), Shades of Tezla section | p.20 (new abilities), p.28 (FAQ) |
| **AD** | The Apocalypse Dragon rulebook | p.20 (reprints of Lost Legion rules), pp.7-8 (Psychic), p.10 |

Where two books word the same rule differently, the difference is noted inline and collected in
[Where the books differ](#where-the-books-differ) at the end. Halving always means **total first,
then divide by two, round down** (Rule Book p.9, Ranged 4a and Block 5b).

---

## Combat frame these abilities plug into

Abilities only make sense against the combat sequence, so it is restated here (Rule Book p.8,
items 3-6; pp.9-10):

1. **Draw/reveal** every enemy in the combat.
2. **Ranged and Siege Attack phase** — you may make any number of separate attacks with Ranged and/or
   Siege Attacks. Each attack targets one or more enemies and succeeds only if its total equals or
   exceeds the **sum of the Armor of all its targets**; otherwise it does nothing and nothing carries
   over. Cards cannot be played sideways here. Attack points cannot be saved for later.
3. **Block phase** — every surviving enemy attacks. You block **one enemy at a time** (you can never
   pool one Block against several enemies); a block is all-or-nothing. A blocked enemy deals no damage
   but is **not** defeated. Any non-Wound card may be played sideways as physical Block 1.
4. **Assign Damage phase** — every unblocked enemy deals damage, one enemy at a time in the order you
   choose; all damage must be assigned (see [Damage, Unit resistances and knock-out](#damage-unit-resistances-and-knock-out)).
5. **Attack phase** — as the Ranged phase, except Ranged, Siege and regular Attacks may all be
   combined, **fortifications no longer apply**, and any non-Wound card may be played sideways as
   physical Attack 1. Resistance rules are unchanged (Rule Book p.10, Attack phase 1-2).

Non-Attack/Block combat effects may be played in any phase and last until end of turn unless stated
otherwise; **no healing effects** may be played during combat (Rule Book p.8, items 5-6).

### Which enemies can be in one combat

Only **one combat per turn**, but it can include enemies from several spaces (Rule Book p.8, item 2):

- One move can provoke **two** rampaging enemies — you fight both.
- An **assault** on a fortified site is a move and may also provoke rampaging enemies: you fight the
  defenders and those rampagers together. The rampagers are **not fortified**, and you conquer the
  site by defeating the defenders alone.
- If your move started a combat, you may also **challenge** any rampaging enemies adjacent to the
  space you moved into (including those adjacent to a fortified site you are assaulting); they join
  unfortified and need not be defeated to conquer the site.
- You can **not** challenge extra enemies when entering an **adventure site**.
- You can **never** fight enemy tokens and another player in the same combat — they are separate
  actions.

### Small combat rules not tied to an ability (Rule Book pp.8-9)

- Keep each phase's played effects in **separate columns**, and in the Ranged and Attack phases one column per declared attack (p.8, 4; p.9, Ranged 7).
- **Failed attack:** if an attack's total is below the targets' combined Armor it does nothing, and its points don't carry over to later phases or turns. Before that becomes final you may add more attacks, choose different targets, or take the played cards back and cancel the attack (p.9, Ranged 6-6a; reverting rules in `round-and-turn-structure.md`).
- **Block side effects:** if a card played as a Block has effects besides its Block value, they apply **whether or not** the block succeeds, unless the card says otherwise (p.9, Block 8a).
- **Fame timing:** Fame for a defeated enemy is gained at once (move the Shield along the Fame track), but crossing a row's end does not level you up until the end of the turn (p.9, Ranged 5b; `round-and-turn-structure.md`, "Level up").

---

## Attack elements and block efficiency

An enemy attack is **physical** (grey fist, no element) or has an element: **Fire**, **Ice** or
**Cold Fire** (Rule Book p.9, Block 5; QRS p.2 "Offensive"; Rule Book p.24). A Block is *efficient*
(counts in full) or *inefficient* (halved):

| Enemy attack | Efficient Blocks | Everything else |
|--------------|------------------|-----------------|
| Physical  | any Block (physical, Fire, Ice, Cold Fire) | — |
| Fire      | Ice Block, Cold Fire Block | halved |
| Ice       | Fire Block, Cold Fire Block | halved |
| Cold Fire | Cold Fire Block only | halved |

Totalling (Rule Book p.9, Block 5b): sum all inefficient Blocks, halve, round down, then add the
efficient Blocks at full value. Sideways cards are always **physical** Block, never elemental (Block
4b). Worked example (Walkthrough p.14): against Ice Attack 5 you need Fire Block 5, or Block 10 of
any other kind, or a mix such as Fire Block 3 + Block 4 (4 halves to 2; 3 + 2 = 5, just enough).

The element also decides which **Unit** resistance applies when the attack's damage is assigned to a
Unit (see [Unit resistances](#unit-resistances)): a physically-resistant Unit gets no benefit against
a Fire Attack (Walkthrough p.14).

**Psychic Attack** (Apocalypse Dragon) is a fifth, element-less attack type with its own block rules
(Psychic Block / Influence, damage against Unit *level*). It is defined in
[`apocalypse-dragon.md` § Psychic Attack and Block](apocalypse-dragon.md#psychic-attack-and-block-p8)
and not restated here.

---

## Defensive abilities

Defensive abilities govern how the enemy is **attacked**.

### Fortified (and double fortification)

Rule Book p.9 (Ranged 3a), p.10 (Attack 1a), p.8 (1a, 2b-c); QRS p.2; Rule Book p.24; Walkthrough p.11.

An enemy is fortified if it has the **Fortified** ability (stone-tower icon) **or** it is defending a
fortified site (keep, mage tower, city). Site defenders are always fortified (Rule Book p.8, 1a);
rampaging enemies drawn into an assault are not (p.8, 2b-c).

- **Ranged and Siege phase:** if **any** target of an attack is fortified, only **Siege** Attacks may
  be played in that attack; Ranged Attacks only if none of its targets is fortified. Against an
  unfortified enemy Siege and Ranged are interchangeable and can be mixed (Walkthrough p.11).
- **Double fortified** — an enemy that is fortified twice (the Fortified ability **and** defending a
  fortified site) **cannot be targeted at all** in the Ranged and Siege phase, not even by Siege.
- **Attack phase:** fortification no longer matters — any attack works.
- Grouping consequence: put unfortified enemies in their own attack so Ranged Attacks can be used on
  them (Rule Book p.9, Ranged 7a; Walkthrough p.16).

**Walls** (Lost Legion map feature) also count as site fortification: rampagers challenged across a
wall are fortified, and a garrison assaulted across a wall is **double fortified**. The full wall rules
are in [`sites.md` § Walls](sites.md#walls) (QRS p.2).

### Unfortified

Lost Legion p.6; QRS p.2; Rule Book p.24.

The opposite of fortification: **all site fortifications are ignored** for this enemy — it is not
fortified for being the garrison of a fortified site, nor when attacked across a wall. It does not
remove the enemy's *own* Fortified ability; the books only speak of *site* fortifications (no
Unfortified token is listed with the Fortified ability in `enemy-tokens.md`, so the question does not
arise in practice).

### Resistances (Physical, Fire, Ice)

Rule Book p.9 (Ranged 4a, 7b), p.8 (5a-c); QRS p.2; Rule Book p.24; Walkthrough pp.11, 14, 16.

**Against your attacks.** If **at least one** target of an attack has a resistance, **every** attack
of the matching type in that attack is inefficient: sum them, halve, round down. Non-matching attacks
count in full.

| Enemy resistance | Your attacks that are halved |
|------------------|------------------------------|
| Physical | all physical Attacks, **including cards played sideways** |
| Fire | Fire Attacks |
| Ice | Ice Attacks |
| Fire **and** Ice (both on the same token) | Fire, Ice **and Cold Fire** Attacks |

- **Cold Fire** is halved only if at least one target has **both** Fire and Ice resistance; a target
  with just one of them does not halve Cold Fire (Rule Book p.9, 4a).
- Because one resistant target halves the whole attack, split resistant and non-resistant enemies
  into separate attacks, or kill a resistant enemy only with attacks it does not resist (Rule Book p.9,
  7b; Walkthrough p.16).
- Worked examples: Ironclads (Armor 3, Physical resistance) need physical Attack 6, or Fire/Ice
  Attack 3, or Fire 2 + physical 2 (Walkthrough p.11). Ice Golems (Armor 4, Ice + Physical resistance)
  fall to Fire Attack 4 alone, but need 8 from physical and/or Ice Attacks (Walkthrough p.14).

**Against non-Attack effects (Fire and Ice only).** When you use a **red** card, or a Unit ability
that costs **red** mana, any part of it other than Attack or Block has **no effect** on an enemy with
**Fire** resistance; likewise **blue** cards / blue-mana Unit abilities against **Ice** resistance
(Rule Book p.8, 5a-b). The Walkthrough (p.14) spells out what this means:

- an effect that targets "an enemy" cannot target such an enemy; an effect on "all enemies" skips it;
- it applies only to special effects, not Attacks: Attack 4 on a red card is a physical Attack and
  works fully against a Fire-resistant enemy; Fire Attack 4 is merely halved by Fire resistance;
  "destroy target enemy" or "all enemies get Armor -1" on a red card do nothing to it;
- effects that target something **other than an enemy** are never stopped by resistances — e.g. the
  first effect of the *Demolish* spell (ignore site fortifications) works, its second (enemies get
  Armor -1) does not affect Fire-resistant enemies (Rule Book p.8, 5c; Walkthrough p.14).

Physical resistance has no such non-Attack-effect clause.

### Elusive

Lost Legion p.6; QRS p.2; Rule Book p.24.

An Elusive enemy prints **two Armor values**; the higher is its normal Armor.

- In the **Ranged and Siege phase** the **higher** value is always used.
- In the **Attack phase** the **lower** value is used only if the enemy was **successfully blocked** —
  and if it has several attacks, **all** of them must have been blocked.
- If you did not block it — you let it deal damage (even if that damage turned out to be zero) **or**
  you **prevented it from attacking** by some effect — it keeps the higher value for the rest of the
  combat. Preventing an attack is therefore *not* a block for Elusive.
- An attack **reduced to 0 during the Block phase** counts as successfully blocked (Lost Legion p.6;
  this is how Cumbersome can unlock the lower value).
- Any Armor modifier (increase or decrease) applies to **both** values simultaneously.

### Arcane Immunity

Lost Legion p.6; AD p.20 (reprint); QRS p.2; Rule Book p.24; Tezla p.28 (FAQ).

The enemy is not affected by **any non-Attack / non-Block effect, from whatever source** (any colour,
any card type, Skills, Units). So it ignores effects that directly destroy an enemy, prevent it from
attacking, reduce its Armor, and so on. Attacks and Blocks of every element work normally. If one
effect has an Attack/Block part and another part, only the Attack/Block part applies.

**Its attacks are not protected.** An effect that reduces or otherwise changes an enemy's *attack*
can be used on the attack of an Arcane-Immune enemy. The Lost Legion's examples (p.6; omitted from the
AD reprint):

- *Burning Shield* works fully — both its effects are Block and Attack.
- *Exploding Shield*: only the Block applies; the enemy is protected from the "destroy" effect.
- *Shield Bash* (stronger effect) used to block an Arcane-Immune enemy: the Block works and the attack
  even loses Swift (that targets the attack, not the enemy), but the enemy's Armor is **not** reduced.

Further rulings:

- **Defend can raise the Armor of an Arcane-Immune enemy** (Tezla p.28 FAQ) — Defend is an enemy
  ability, not one of your effects.
- Every Apocalypse Dragon head has Arcane Immunity (AD p.10); the site-based protection from the
  Dragon's attacks on players explicitly ignores it (AD p.32). Both belong to the Dragon rules, not to
  this doc.

### Defend

Tezla p.20; QRS p.2 (printed there as "Defense"); Rule Book p.24 (flavour line only); Tezla p.28 (FAQ).

Printed with a number, "Defend N" (small numbered shield beside the Armor — see `enemy-tokens.md`).
The **first enemy you attack** in a combat — whether in the Ranged and Siege phase or the regular
Attack phase — has its Armor increased by N **until the end of that combat**. That first target may
be the Defend enemy itself or another enemy it protects.

- **Several Defend enemies:** each Defend ability must be applied to a **different** enemy token; the
  **player whose Hero is fighting** decides the order/assignment.
- A Defend enemy **defeated before its Defend has been applied** contributes nothing — its Defend is
  ignored for the rest of the combat.
- It works on Arcane-Immune enemies (Tezla p.28 FAQ).

The three Tezla p.20 examples (token stats from `enemy-tokens.md`: Elven Protectors Armor 4,
Defend 2; Centaur Outriders Armor 5; Crystal Sprites Armor 1/2 Elusive, Defend 1):

1. Elven Protectors alone defend themselves: Armor 6.
2. Elven Protectors + Centaur Outriders, attacking the Centaurs first in the Ranged phase: the
   Protectors defend them, so Ranged Attack **7** is needed.
3. Two Crystal Sprites + one Elven Protectors. The player gives one Sprite's Defend 1 to the
   Protectors and the other to one Sprite, and defeats those two together in the Ranged phase with
   Ranged Attack **8** (4+1 for the Protectors, 2+1 for the Sprite at its higher Elusive value). The
   remaining Sprite gets nothing from the Protectors' Defend 2, because the Protectors were defeated
   before it was applied. (So in one attack against several targets, different Defend bonuses can go
   to different targets.)

---

## Offensive abilities

Offensive abilities modify the enemy's own **attacks**.

### Summon (Summon Attack)

Rule Book p.9 (Block 2, 7a), p.10 (Damage 6c); QRS p.2; Rule Book p.24; Walkthrough p.11; Lost Legion
p.6; Tezla p.20.

A summoner prints a summon icon instead of an attack value; it does not attack itself.

- If the summoner is **defeated in the Ranged and Siege phase**, it never summons (Walkthrough p.11).
- At the **start of the Block phase**, for each surviving summoner draw a random **brown** token and
  add it to the combat.
- In the **Block** and **Assign Damage** phases the summoned monster **replaces** the summoner: you
  block it or take its damage, **including all its own special abilities**. No effect can target the
  summoner during these two phases.
- The summoned token is **discarded** to its pile's discard after it is blocked or after its damage is
  assigned, and **never gives Fame**.
- From the **Attack phase** on, the summoner is back in play and can be targeted and attacked.
- **Summoning Dragon** (Lost Legion) has a *double* summon: it summons two brown tokens, which must be
  blocked separately like multiple attacks (Lost Legion p.6).
- **Shades of Tezla faction tokens**: a faction summoner summons a token **of its own faction** rather
  than a regular brown one (Tezla p.20, "Sorting Enemy Tokens by Faction").
- Possessed summoners (Apocalypse Dragon): see
  [`apocalypse-dragon.md` § Summon interaction](apocalypse-dragon.md#summon-interaction-worked).

### Swift

Rule Book p.9 (Block 6a); QRS p.2; Rule Book p.24; Walkthrough p.11.

For **blocking only**, the attack value is doubled: a Swift Attack 3 needs Block 6 (block efficiency
still applies to the Blocks you play). Unblocked, it deals its normal damage (3). An effect that
removes Swift from the attack (e.g. *Shield Bash*) is an attack effect and works even through Arcane
Immunity (Lost Legion p.6).

### Brutal

Rule Book p.9 (Damage 2a); QRS p.2; Rule Book p.24; Walkthrough p.11.

If **unblocked**, it deals **twice** its attack value as damage. Blocking needs only the normal value
(Brutal Attack 3: Block 3, or 6 damage). The **Red city** gives Brutal to every defender's physical
attack (Rule Book p.10, City Assaults 1c).

### Poison

Rule Book p.10 (Damage 6a); QRS p.2; Rule Book p.24; Walkthrough p.11.

- **Unit:** a Unit that would be Wounded by a Poisonous attack gets **two** Wound cards instead of one
  and must be **healed twice** to recover. (A resistant Unit that absorbs all the damage without being
  Wounded gets none — the rule triggers only when it "would be given a Wound".)
- **Hero:** for **each** Wound card the Hero takes **into hand** from the attack, they also put one
  Wound card into their **discard pile** (a delayed effect that surfaces in later rounds).
- The **Green city** gives Poison to every defender's physical attack (Rule Book p.10, 1d).

### Paralyze

Rule Book p.10 (Damage 6b); QRS p.2; Rule Book p.24; Walkthrough p.11.

- **Unit:** a Unit that would be Wounded by a Paralyzing attack is instead **destroyed** — removed
  from the game.
- **Hero:** if the Hero takes one or more Wounds into hand from the attack, the player immediately
  **discards all non-Wound cards** from hand (the same result as a knock-out).

### Assassination

Lost Legion p.6; QRS p.2; Rule Book p.24.

If the attack is **not blocked**, none of its damage may be assigned to Units; **all** of it goes to
the Hero, **including any additional effects** (e.g. Poison, Paralyze). Units **can** still help to
block it.

### Cumbersome

Lost Legion p.6; QRS p.2; Rule Book p.24.

In the **Block phase** you may spend Move points: each Move point spent reduces **one** attack of a
Cumbersome enemy by 1. The reduction lasts through the Block phase **and** the Assign Damage phase
(QRS/Rule Book p.24: "for the rest of the turn"). An attack reduced to **0** counts as **successfully
blocked** (which matters for Elusive). **Surplus Move points from your Move phase cannot be used** —
you must play Move effects during the combat. Move and Block may be combined against the same attack:
reduce it, then block what is left (follows from the reduction lasting through the Block phase; the
books give no explicit example).

### Vampiric

Tezla p.20; QRS p.2; Rule Book p.24.

For the rest of the combat, the enemy's Armor increases by **1 for each Unit** its attacks Wound and
**1 for each Wound card** its attacks cause to be added to a player's **hand**. **By owner ruling:**
Poison's extra Wounds that go straight into the **discard pile** do not count, since they are never
added to the hand; a Wound that *was* added to the hand counts even if it is later discarded from the
hand. Reading the wording literally, a Unit counts once even if Poison gives it two Wounds. A destroyed
(Paralyzed) Unit was never Wounded, so it should not count either — **the books do not rule on this; this is a reading of
the text, not a stated rule.** Tezla p.28 FAQ: the *Vampiric Chalice* card does not stop you being
knocked out (a card ruling, not part of this ability).

---

## Enemies with multiple attacks

Lost Legion p.6; AD p.20 (reprint); QRS p.2; Rule Book p.24.

Some enemies print several attack values; each is a **separate attack**.

- In the Block and Assign Damage phases, handle them **one by one, in any order**, as if from
  different enemies. You cannot pool one Block against several of them.
- An effect that **prevents an enemy from attacking** stops **all** its attacks. An effect that
  **affects an enemy attack** affects **only one** of them (your choice).
- The enemy counts as **"successfully blocked"** (for Elusive, and for card effects such as *Disease*
  or *Counterattack*) only if **all** its attacks are blocked.
- **City garrison bonuses** apply **per attack**: Heroes (Fire Attack + physical Attack) defending the
  Blue city get the Blue city's bonus only on the Fire attack, and the Red city's Brutal only on the
  physical attack (Lost Legion p.6; city bonuses: Rule Book p.10, City Assaults 1).
- Summoning Dragon's double summon is handled the same way (see Summon).

**Whole-token vs per-attack abilities.** An offensive ability printed on a multi-attack enemy applies
to **every** attack of that enemy — **confirmed by the owner** (issue #381); no book states this in
general. What the books do say:
city-granted abilities are per attack (above); Cumbersome reduces "one attack"; a possessed enemy's
added Psychic Attack never benefits from the enemy's offensive abilities (AD pp.7-8, via
`apocalypse-dragon.md`). The project's whole-token model (`docs/context-enemy-picker.md`, "Offensive /
Defensive Ability") follows the owner's confirmation, not anything Lost Legion p.6 says.

---

## Damage, Unit resistances and knock-out

Rule Book p.9 (Assign Damage 1-5), p.10 (6-7); Walkthrough pp.11, 16.

### Assigning damage

- An unblocked enemy deals damage equal to its attack value (×2 if Brutal).
- All of it must be assigned, to unwounded Units and/or the Hero. A Unit can take damage if it is
  **not Wounded**; Ready or Spent does not matter.
- **Unit:** it gets a Wound card **whatever the amount**, then the damage is reduced by its Armor.
- **Hero:** take a Wound card into hand and reduce the damage by the Hero's Armor (left number on the
  Level token); repeat until all is assigned — one Wound per Armor's worth of damage, **rounded up**.

### Unit resistances

Rule Book p.9 (Damage 4b); QRS p.2 "Unit Resistances"; Rule Book p.24; Walkthrough pp.11, 14, 16.

A Unit resists an attack when the elements match: Physical resistance vs. a physical attack, Fire vs.
Fire, Ice vs. Ice, and **both** Fire and Ice resistance vs. Cold Fire. (Walkthrough p.16: no Unit
resists Cold Fire unless it has both.)

- **Against enemies:** damage assigned to a resistant Unit is first reduced by its Armor **without**
  Wounding it. If that absorbs everything, nothing happens. If damage remains, continue as normal:
  Wound the Unit and reduce the remainder by its Armor again. In effect it absorbs up to **twice** its
  Armor and is Wounded only if the damage exceeded its Armor.
- A Unit that was assigned damage but not Wounded thanks to a resistance **cannot be assigned damage
  again in the same combat** (it may still be activated, e.g. in the Attack phase — Walkthrough p.16).
- You cannot hold damage back from a Unit to exploit its resistance: once you assign damage to a Unit,
  it absorbs as much as it can. Walkthrough p.11 example: Guardian Golems (Armor 3, Physical resistance)
  facing Attack 5 absorb all 5 and are Wounded; you cannot give 2 to the Hero and let the Golems soak
  3. With 8 damage you may assign 6 to the Golems (Wounded) and 2 elsewhere.
- **Fire / Ice-resistant Units** also ignore the non-Attack effects of an **opponent's** red / blue
  cards or red- / blue-mana Unit abilities (QRS p.2; Rule Book p.24) — the PvP mirror of the enemy rule.
- **Player vs. Player:** if a Unit resists **at least one element included in** the opponent's
  attack, the opponent must spend **twice** as much damage to Wound it (QRS p.2; Rule Book p.24).

### Knock-out

Rule Book p.9 (Damage 5c); Walkthrough p.11.

If the number of Wound cards **added to your hand during one combat** equals or exceeds your
**unmodified Hand limit** (right number on the Level token), you are knocked out: immediately discard
all non-Wound cards from hand. Wounds from other sources during the combat (e.g. your own cards) count
too. While knocked out your Units may keep fighting, you may use Skills, and further damage to the
Hero still gives Wounds. **By owner ruling:** Poison's extra Wounds go straight to the discard pile,
not the hand, so they do not count toward knock-out; Wounds that were added to the hand still count
even if they are later discarded from it.

### Walkthrough clarifications (pp.10-11, 16)

- **"Attack or Block X"** on a card or Unit means you use it as **either** Attack X **or** Block X in the combat - never both (Walkthrough p.10).
- A plain "**Attack X**" is always a regular (melee) **physical** Attack; a card played sideways is physical Attack 1, never Ranged or Siege (Walkthrough p.10).
- **Order of assigning damage** (Walkthrough p.11): you may first assign the damage to one of your unwounded Units (it is Wounded, then the damage drops by its Armor), then to another Unit if damage remains, and so on; whatever is left after you stop choosing Units goes to the **Hero**, one Wound per Armor's worth. Units come **before** the Hero - you can't send part of the damage to the Hero first and leave the rest for a Unit (the Guardian Golems example, above).
- A Unit already **activated** earlier in the combat (e.g. for a Ranged Attack or a Block) can still be assigned damage; and a Ready Unit that takes damage without being Wounded (thanks to a resistance) can still be activated in the Attack phase (Walkthrough p.16).

---

## Ambush and Pursuit (Shades of Tezla)

Tezla p.20. Used by specific Tezla scenarios; as a **variant** they may be used in any scenario:

- **Ambush Variant:** every rampaging enemy, except those on the starting tiles, gains Ambush.
- **Pursuit Variant:** every rampaging enemy, except those on the starting tiles, gains Pursuit with
  regard to the player who revealed its map tile.

### Ambush

An Ambush enemy can attack your Hero from up to **2 spaces** away. It is provoked when **all** of:

1. your Hero moves from a space within two spaces of the enemy **directly** to another space within
   two spaces of the same enemy;
2. the space moved into is **adjacent** to the enemy, **or** there is a **revealed** space between the
   enemy and the Hero that contains **no mountains or lakes**;
3. with Lost Legion in play, the route from the enemy to the Hero (up to 2 spaces) does **not cross a
   wall**.

Challenging an Ambush rampager is unchanged — only from an adjacent space. Any movement that does not
provoke rampaging enemies (e.g. *Wings of Wind*) does not provoke Ambush either.

### Pursuit

A Pursuit enemy follows a Hero until it catches and attacks them. Mark it with that Hero's Shield
token; the scenario decides which Hero is pursued.

**Moving.** Whenever the pursued Hero **ends their movement** for the turn, each token pursuing them
moves **one space** into the revealed space **closest** to that Hero that contains no other player's
Hero and no fortified site. "Closest" = fewest revealed spaces between token and Hero. Pursuers **may**
enter mountains and lakes. On a tie, the pursued player picks the space. If the token's current space
is already at least as close as any space it could enter, it does not move.

**Attacking.** If a pursuer was **already adjacent** to the Hero before it would move, and it is able
to attack the Hero this turn, it does not move; instead the Hero fights it as their action for the
turn, just like a provoked rampaging enemy. If the Hero is assaulting a fortified site, the pursuers
join that fight the way a provoked rampager would (unfortified; see
[Which enemies can be in one combat](#which-enemies-can-be-in-one-combat)). Several pursuers that can
attack all attack together. A Hero can be attacked only in a space that does **not** contain:

- a fortified location they are not assaulting this turn, or
- a location where interaction is possible (so burned monasteries and magical glades **do not** protect).

**Undefeated pursuers** stay on their space but are **flipped face down**. The next time they would
move or attack they are flipped back up instead; on the player's following turns they pursue as
before.

---

## Reputation as a reward (Lost Legion)

Lost Legion p.6.

Some tokens print a Reputation change (e.g. +1 or -1) beside their Fame. Whenever you defeat one you
gain/lose that Reputation **in addition** to the Fame. Example: assaulting and conquering a keep
garrisoned by Heroes (Reputation -1) costs -2 Reputation in total (-1 for the assault, -1 for the
Heroes); failing to defeat them costs only the -1 for the assault. Conquering a keep held by Thugs
(Reputation +1) leaves Reputation unchanged — and if you were on the **X** space it actually rises,
because the assault's loss is applied **before** the gain for defeating the Thugs.

(Rampaging orcs/draconum give Reputation on defeat by a different, base-game rule — Rule Book p.10,
Combat Outcomes 2a — which is not a token ability.)

---

## "Abilities and Attack Types" (Lost Legion p.6) — incomplete in the source

The Lost Legion has a short note headed "Abilities and Attack Types": for the purpose of some effects
(Wolfhawk's *Know Your Prey* Skill, Tovak's *Cold Toughness* card) it says it is necessary to define
what an *enemy token ability* is — and then the definition is **not printed** in this edition (the
section ends there; the next heading is "New Enemy Token Abilities"). The AD reprint (p.20) omits the
note entirely. **Unverified - check the physical component** (or an official FAQ) for the intended
definition; nothing in this repo should claim a book-sourced answer to "is Summon / Multiple Attacks /
an element an ability?" until then.

## Icon legend (QRS p.2)

The Quick Reference Sheet prints one icon per ability next to its definition; the same icons are on the tokens (`enemy-tokens.md`, "Token face layout"). Described from the sheet at high zoom:

| Ability | Icon |
|---|---|
| Fortified | grey stone tower |
| Unfortified | the same tower crossed by a red X |
| Physical resistance | dark grey pentagon with a fist |
| Fire resistance | red pentagon with a flame |
| Ice resistance | blue pentagon with an icy shape |
| Fire **and** Ice resistance | the red and blue pentagons side by side |
| Elusive | a pale silver Armor shield with a number (the higher Armor value) |
| Arcane Immunity | purple spiked disc with a pentagram |
| Defend ("Defense" on the QRS) | plain grey heater shield |
| Fire Attack | red, burning attack badge |
| Ice Attack | pale blue, frosted attack badge with icicles |
| Cold Fire Attack | badge split between the fire and the ice look |
| Summon | tan token-shaped badge (a brown-pile token) |
| Swift | winged arrow |
| Brutal | flaming red skull |
| Poison | green drop with a skull |
| Paralyze | grey statue/bust |
| Assassination | bloody dagger |
| Cumbersome | grey boulder |
| Vampiric | pale fang with a red streak |
| Multiple Attacks | two attack badges stacked (e.g. a physical 4 over a Fire 2) |

**Unit resistances** use the same four pentagon icons (Physical / Fire / Ice / both), printed under the Unit's Armor (Walkthrough p.10). Physical attacks are drawn in a grey fist badge (Walkthrough pp.10, 14).

---

## Where the books differ

| Topic | Earlier / shorter source | Later / fuller source | Use |
|-------|--------------------------|-----------------------|-----|
| Defend | Rule Book p.24: flavour sentence only ("will defend themselves or other enemies") | QRS p.2 ("Defense") gives the first-attacked rule; Tezla p.20 adds the multiple-Defend and defeated-first rules and examples; Tezla p.28 FAQ adds Arcane Immunity | Tezla p.20 + p.28 |
| Fire Attack blocking | Walkthrough p.14: "only an Ice Block" is fully efficient | Rule Book p.9, QRS p.2: Ice **or Cold Fire** Block | Rule Book |
| Cumbersome duration | Lost Legion p.6: Block phase and Assign Damage phase | QRS p.2 / Rule Book p.24: "for the rest of the turn" | Same effect in practice (damage is the last phase it can matter in) |
| Arcane Immunity | QRS p.2 / Rule Book p.24: one-line summary | Lost Legion p.6 full text and examples; AD p.20 reprints the text without the examples; Tezla p.28 FAQ (Defend) | Lost Legion p.6 + Tezla p.28 |
| Multiple Attacks | QRS p.2 / Rule Book p.24: three-sentence summary | Lost Legion p.6 adds "affect one attack", city bonuses per attack, double summon; AD p.20 reprints all but the examples | Lost Legion p.6 |
| Paralyze/Poison on a Hero | Rule Book p.10: "a Hero assigned damage" | QRS p.2 / Rule Book p.24: "takes Wounds into hand" | Equivalent — assigning damage to a Hero always gives a Wound into hand |
