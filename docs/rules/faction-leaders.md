# Faction leaders (Large Faction Leader tokens / Avatars of Tezla)

Source: `Mage-Knight-Board-Game-Ultimate-Edition-Expansion-Rule-Books-September-2018.pdf` (Shades of
Tezla expansion), p.21 ("Large Faction Leader Tokens" through "Cooperative Attacks on Faction
Leaders") and p.28 (Shades of Tezla FAQ, "Avatars"). Component photos on p.19 and p.21.

Shades of Tezla adds **two large round faction leader tokens**, one per faction, each representing a
different Avatar of Tezla. The scenarios give each one a scenario-specific name:

| Faction | Leader token | Named in |
|---|---|---|
| Elementalists | Tezla's Spirit | `life-and-death.md` |
| Elementalists | the High Priestess | `hidden-valley.md` |
| Dark Crusaders | Dark Tezla | `life-and-death.md` |
| Dark Crusaders | the Necromancer | `realm-of-the-dead.md` |

Not used by The Lost Relic. The faction-token and random-faction rules these scenarios also use are
in `shades-of-tezla-rules.md` and `faction-reward-tokens.md`.

## The token and its level (p.21)

- Each leader token is a wheel divided into **12 numbered levels**. Each level shows that level's
  **Armor** (with any resistances) and **Attack(s)** (with any abilities), and the number of
  follower enemy tokens it comes with (see "Per-level stat wheels" below).
- The scenario states the leader's **initial level**. At the start of the game mark it by placing a
  **mana crystal** on that level of the token; this crystal is the **level marker**. The leader's
  current Armor and Attack values are always the ones printed at the level marker's position.
- **Both leaders have Arcane Immunity** (the ability is printed in the centre of each token, not
  per level).

## Followers (p.21)

- A leader comes with a number of ordinary enemy tokens, as the scenario's rules say. In all three
  Tezla scenarios that use leaders, the number comes from the leader's level (the "relevant number of
  enemy tokens ... according to the faction leader's level" — Life and Death p.22, and the matching
  sentences in Realm of the Dead / Hidden Valley); the per-level counts are printed on the token's
  rim (see below).
- Use **only that faction's enemy tokens** for a leader's followers (Elementalist tokens for the
  Elementalist leader, Dark Crusader tokens for the Dark Crusader leader).
- Followers are fixed by the leader's **initial** level at the start of the scenario. When a leader
  later drops a level, **no new enemies are added** (and none are removed).
- Followers are placed face up with the leader when its location tile (Hidden Valley or Necropolis)
  is placed; you must move into that space to attack the leader and its followers — it is not a safe
  space (Life and Death p.22; same wording in Realm of the Dead and Hidden Valley).

## Counting as an enemy (p.21, FAQ p.28)

- A leader counts as an enemy token for cards that count enemies, e.g. **Flame Wave** (p.21) and
  **Forked Lightning** (FAQ p.28).
- For **Chivalry** (Lost Legion) it counts only if it is **defeated**, i.e. reduced below level 1
  (FAQ p.28).
- Krang's **Puppet Master** skill can take an Avatar, but only its **level 1** Attack(s) and Armor
  can be used (FAQ p.28). See `krang.md` for how Puppet Master treats enemy tokens in general.
- The FAQ also rules that the **Defend** ability can raise the Armor of an Arcane Immune enemy
  (FAQ p.28) — relevant when a Defend follower protects its leader. Defend itself is defined in
  `enemy-abilities.md`.

## Combat versus a faction leader (p.21)

Leaders are attacked and blocked much like any other enemy. Each successful attack reduces the
leader's level; once it is reduced **below level 1** it is defeated.

### Attacking

- To reduce a leader by **one** level you must make a successful attack: a total Attack value
  **equal to or greater than its current Armor**. When you do, put **one of your Shield tokens on
  the leader's current level**. **Do not move the level marker yet.**
- You may reduce it by **several levels at once** by playing an Attack equal to or greater than a
  **multiple** of its Armor: Attack ≥ 2 × Armor reduces 2 levels, ≥ 3 × Armor reduces 3, and so on.
  Mark each level it will lose with one of your Shield tokens, starting with its current level and
  working down.
- The Armor used for every level of a multi-level attack is the Armor at the **current** level
  marker position (the marker has not moved). This is how the rule reads ("a multiple of their Armor
  value"); the rulebook gives no worked example.
- **All** Attack aimed at a leader in a given combat phase must be played as **one single attack**.
- That same attack may also target other enemies. If the leader or at least one of the other
  enemies in that attack is **Fortified** or has a **resistance**, those are handled the normal way
  for an attack on a group of enemies (Ultimate Edition Rule Book p.9: one resistant enemy in the
  targeted group halves every attack of the type it resists; a Fortified enemy in the group means
  only Siege attacks count in the Ranged and Siege phase). A normal group attack must reach the
  **combined** Armor of all its targets (p.9); p.21 does not spell out how the leader's
  multiple-of-Armor threshold combines with the other targets' Armor in one attack.

### Blocking

- A leader attacks like any other enemy: block its attack(s) in the Block phase, or assign their
  damage in the Assign Damage phase as normal.
- The attack(s) it makes are the ones printed at the **level marker's** position — i.e. the level it
  had when the combat started, even if Shield tokens were already placed on that level during this
  combat's Ranged and Siege phase.
- **Exception:** if **level 1** already carries a player's Shield token (so the leader has already
  been beaten in this combat), the leader **does not attack**.

### Once combat is over

- Only when combat ends does the level marker move: move it down to the **highest level that has no
  Shield token on it**. Those values are the leader's Armor and Attack the next time it fights.
- If **level 1** carries a Shield token, the Avatar is **defeated**: remove the level marker from the
  token.

### Fame and rewards

- A player gains the **Fame printed on the token for each level they defeated** (i.e. for each level
  carrying their Shield token from that combat).
- Defeating a leader (or reducing its level) does **not** give a faction token (unlike defeating one
  of the faction's ordinary enemies — see `faction-reward-tokens.md`).
- The Shield tokens stay on the leader token for the rest of the game. Several scenarios score them:
  "Greatest Enemy" of a faction counts Shield tokens on the leader token, and ties are broken in
  favour of the player whose Shield sits on the highest level (`life-and-death.md`,
  `hidden-valley.md`, `realm-of-the-dead.md`).

## Cooperative attacks on a faction leader (p.21)

Players may agree a cooperative assault on a leader the same way as a cooperative attack on a city.
Every condition of a cooperative city assault (Ultimate Edition Rule Book p.13, "Cooperative City
Assault") applies unless p.21 says otherwise. The city procedure is not extracted anywhere else in
`docs/rules/` yet, so its conditions are summarised here:

- **Who can start one (base p.13):** a player on their own turn, before taking an action (the
  assault becomes their action), while End of the Round has not been announced and the scenario's
  goal is not yet met, standing adjacent to the target with no other player in their space.
- **Who can join (base p.13):** a Hero adjacent to the target whose Round Order token is still face
  up and who holds at least one non-Wound card. The initiator may leave out a Hero who is eligible.
- **Proposal (base p.13):** the initiator invites Heroes and proposes how many enemies each will
  face (at least one each). If every invited player agrees the assault starts; otherwise nothing
  happens. For a city the defenders are then shuffled and dealt at random in the agreed numbers.
  How the leader token itself fits into that distribution is not stated; p.21 only adds that every
  participant suffers the leader's attacks (step 7 below).
- **During each player's combat (base p.13):** each player may use one Source die (returned when
  the whole assault ends); rampaging enemies provoked by the move into the target space join that
  player's share; effects on "all enemies" affect only that player's share.
- **Afterwards (base p.13):** participants end their turns in Round order as usual.

Page 21 then states (restating the key city conditions, plus the leader-specific ones):

1. **Agreement.** All players taking part must agree to the attack and to the proposed distribution
   of enemies between them.
2. **Cost.** Every participant except the active player **forfeits their next turn** (base p.13:
   they flip their Round Order token face down).
3. **Position.** Every participant must be **adjacent to the leader's space** when it is agreed.
4. **Resolution order.** Each player resolves their part of the combat independently, one at a time,
   starting with the **active player** and continuing in **Round order**.
5. **Movement.** Before fighting, each player must move into the leader's space; no other movement
   is allowed. Then they fight their allocated enemies.
6. **Targeting the leader.** Each participant may attack the leader but does not have to.
7. **Leader's attacks.** **Every** participant suffers the leader's attack(s) in the normal way
   (block or take damage), whether or not they attack it.
8. **Level marker.** The leader's level marker moves only once **all** participants have finished
   their combat (so every participant faces the same level's Armor and attacks).
9. **After a defeat.** If the leader is defeated in a cooperative assault, the player who
   **initiated** the assault stays in the leader's space; every other participant returns to the
   space they were in before the attack.

## Per-level stat wheels (pp.19, 21)

The per-level values are printed only on the two cardboard tokens; the rulebook shows them as small
photos (p.19, and p.21 where an emblem hides levels 11–12). The tables below were first read from
those photos and are now **verified against the full-resolution token scans in the TTS mod** (issue
#383; each wheel segment rotated upright and read individually). Corrections that check made are
called out under each table.

How to read a level: centre ring = Armor (black shield icon) plus resistance icons; middle ring =
attack(s); outer rim = coloured circles giving how many **green / brown / red** faction enemy tokens
come with a leader starting at that level. Centre of each token: the faction emblem, the Arcane
Immunity icon, and a red Fame shield reading **3** — **3 Fame per level defeated** (the TTS mod's
own token description also says Fame 3).

Icons, identified with the TTS mod's enemy-ability icon sheet: white human figure = **Paralyze**;
dagger = **Assassination**; green skull-drop = **Poison**; fang = **Vampiric**; orange/red skull =
**Brutal**; grey shield with a number = **Elusive** (the Elementalist's "6" beside Armor 3 on levels
1, 5 and 9 is Elusive 6); grey pentagon = Physical resistance; red / blue pentagon = Fire / Ice
resistance.

### Elementalist leader (blue token: Tezla's Spirit / the High Priestess)

| Level | Armor / resistances | Attack(s) | Followers G / B / R |
|---|---|---|---|
| 1 | 3 (Elusive 6), Fire res. | Fire 2, Ice 2, Cold Fire 2 | 2 / 0 / 0 |
| 2 | 5, Ice res. | Ice 4, Paralyze | 1 / 1 / 0 |
| 3 | 4, Fire + Ice res. | Cold Fire 4, Brutal | 2 / 1 / 0 |
| 4 | 4, Fire res. | Fire 4, Fire 4 | 2 / 0 / 1 |
| 5 | 3 (Elusive 6), no resistance | Fire 3, Ice 3, Cold Fire 3 | 1 / 1 / 1 |
| 6 | 4, Fire res. | Fire 5, Fire 5 | 2 / 1 / 1 |
| 7 | 4, Fire + Ice res. | Cold Fire 6, Brutal | 3 / 1 / 1 |
| 8 | 5, Ice res. | Ice 7, Paralyze | 2 / 2 / 1 |
| 9 | 3 (Elusive 6), plus a Swift (bow) icon beside the Armor | Fire 4, Ice 4, Cold Fire 4 | 2 / 1 / 2 |
| 10 | 5, Ice res. | Ice 8, Paralyze | 3 / 1 / 2 |
| 11 | 4, Fire + Ice res. | Cold Fire 8, Brutal | 2 / 2 / 2 |
| 12 | 4, Fire res. | Fire 8, Fire 8 | 3 / 2 / 2 |

Corrections from the token scan: level 1's green circle clearly reads **2** (2 / 0 / 0 — more
followers than level 2, but that is what is printed; an earlier draft marked it unreadable); the
level-9 Swift icon was not visible in the rulebook photos. Everything else matched the photo reading.

### Dark Crusader leader (red token: Dark Tezla / the Necromancer)

| Level | Armor / resistances | Attack(s) | Followers G / B / R |
|---|---|---|---|
| 1 | 5, Physical res. | 5, Brutal + Vampiric | 0 / 1 / 0 |
| 2 | 4, Physical res. | 6, Vampiric | 0 / 0 / 1 |
| 3 | 3, Physical res. | 8, Vampiric | 1 / 0 / 1 |
| 4 | 4 | Summon green, Summon green (two green summon circles) | 0 / 1 / 1 |
| 5 | 4 | 6, Poison | 1 / 1 / 1 |
| 6 | 4 | 6, Paralyze + Assassination | 2 / 1 / 1 |
| 7 | 4 | Summon brown, Summon brown | 1 / 2 / 1 |
| 8 | 4 | 8, Poison | 1 / 1 / 2 |
| 9 | 4 | 8, Paralyze + Assassination | 2 / 1 / 2 |
| 10 | 4 | Summon red, Summon red | 1 / 2 / 2 |
| 11 | 4 | 10, Poison | 2 / 2 / 2 |
| 12 | 4 | 10, Paralyze + Assassination | 3 / 2 / 2 |

Corrections from the token scan: level 1 shows **both** a Brutal skull and a Vampiric fang; level 5's
followers are **1 / 1 / 1** (an earlier draft had 2 / 1 / 1 with the green digit unreadable). All
attacks without an element are Physical. Levels 11 and 12 of both tokens, which the p.21 photo hides,
match the scans.
