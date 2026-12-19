# Player versus Player combat

Sources:
- `Mage-Knight-Board-Game-Ultimate-Edition-Rule-Book-September-2018.pdf` (abbreviated **Rule Book**): "Player versus Player Combat" pp.12-13 (the full rules), "Movement" p.7 (8a-8e: moving through and ending on other players' spaces), "Combat with Enemies" p.8 (1a another player's keep; 2e no mixed combats), "A Player's Turn" p.6 (2b, 6b), "Summary" p.23 and "Enemy Token Abilities - Unit Resistances" p.24.
- `Mage-Knight-Board-Game-Ultimate-Edition-Walkthrough.pdf` (abbreviated **Walkthrough**): p.2 and p.8 (leave PvP out of the first game), p.19 ("Player vs. Player Combat" overview, tactical notes, the two main differences from enemy combat), p.20.
- `Mage-Knight-Board-Game-Quick-Reference-Sheet.pdf` (abbreviated **QRS**) p.2 (Unit resistances in PvP).

PvP combat is not something the app models; this doc exists so the rule is recorded now that the PDFs are no longer in the repo. Scenario docs and variants decide whether PvP is allowed at all (see "Where PvP is switched off" below).

Vocabulary used throughout (Rule Book p.12, 2 and "Ranged and Siege Attacks" 1):
- **Aggressor** - the player who started the fight. **Defender** - the player who was attacked. These labels stay fixed for the whole combat.
- **Attacker** / **blocker** - whoever is currently making an attack, and the other player. These roles swap back and forth inside each phase, regardless of who is aggressor or defender.

## Starting a PvP combat (Rule Book p.12, 1; p.7, 8; p.8, 1a and 2e)

Moving near other players:
- You may **move through** a space with another player's figure freely - except a **keep owned by that player** (p.7, 8a). You may also stop on their space, reveal a tile from there, and keep moving.
- If you enter another player's space and then **don't or can't move any further**, that is automatically an **attack** on them (p.7, 8b). Entering another player's keep while they are in it ends your movement (it's an assault), so that is always an attack on them (p.7, 8b; p.8, 1a - and, being an assault on a keep, it costs **Reputation -1**).
- The attack is **your action** for the turn. You can never take any other action on a space that holds another player (p.7, 8c).
- A fight against enemy tokens and a fight against a player are separate actions, so they can never happen in the same combat or the same turn (p.8, 2e).
- You may **not** enter another player's space with a move that **provokes a rampaging enemy** (p.12, note under 1).

PvP is allowed only if **all** of these hold (p.12, 1a-1d; p.7, 8e):
1. You entered the other player's space and are not moving on.
2. The space is **not a portal and not a city** - several figures may share those and fights never happen there. (A figure ending its turn on the portal is taken off the map until its next turn; a figure in a conquered city stands on the City card - p.7, 8d.)
3. The **End of the Round has not been announced**, and the scenario's **end has not been triggered** (in both cases everyone is on their last turn).
4. The other player's **Round Order token is face up** - it is flipped down after they fully attended an earlier PvP fight or took part in a Cooperative City Assault (`cities.md`).
5. The scenario is not cooperative, the group has not agreed to play without PvP, and the other player is not your **teammate** (p.7, 8e; `team-rules.md`).

If you end your movement on another player's space when PvP is **not** allowed, you can't take any action this turn, and **Forced Withdrawal** applies to you at the end of the turn (p.7, 8e; procedure in `round-and-turn-structure.md`, "Safe space and Forced Withdrawal"). The Walkthrough (p.8) words this for a game without PvP as "ending your move there is not allowed".

## The defender's choice (Rule Book p.12, 2-3)

The defender reacts during the aggressor's turn. They may **not move** and may **not take an action** (interact, or start a different combat). First they may use any effect that is normally usable "before your turn" / "on another player's turn" (e.g. plundering a village - `sites.md`), but they **may not announce the End of the Round**. Then they choose one of two ways to attend:

| | **Fully attend** (take the next turn in advance) | **Partially attend** (keep the next turn) |
|---|---|---|
| Round Order token | Flip it **face down**. While it's face down nobody can attack them again. When their next turn comes, they flip it up and **skip that turn entirely** - they can't even announce the End of the Round on it (p.6, 2b and 2d). | Stays face up: they **can be attacked again** by other players, and they play their next turn normally. |
| Start-of-turn effects | Yes - e.g. the mana token from a magical glade they stand on. | Not mentioned - treated as not available. |
| Source die | May take **one** mana die, as on a normal turn. | **No** Source die, unless an effect says otherwise. |
| Skills | May use their Skills for any effect that fits the situation. | Only Skills usable during other players' turns. |
| After the combat | May play special and healing effects, then go through the **full end-of-turn sequence** (`round-and-turn-structure.md` - including combat rewards, Level ups, drawing back up to their Hand limit). | Their part ends **at once**: no healing, no special effects after combat, and **no** end-of-turn sequence - in particular **no drawing**. Unused mana crystals stay as they are until the end of their next regular turn. |
| Movement / exploring / action | Not allowed. | Not allowed. |
| Restriction | **Not allowed with no non-Wound card in hand.** | Always possible. |

Either way the defender can block and attack normally; the choice changes what resources they may use and what happens afterwards (p.12, note under 3b).

Interactive Skill timing: a fully attending defender is taking a turn "in advance", but their interactive Skills still expire by **normal turn order** - on their actual next turn (`reference-tables.md`, "Skills"). The flipped token also makes any of their cooperative or interactive Skill tokens still in effect expire when that skipped turn comes round (p.6, 2c).

Designer guidance (Walkthrough p.19): partial attendance is meant for an attack the defender expects to be minor and doesn't want to lose a turn over, or for when the aggressor is stronger and likely to keep attacking - holding back Move cards lets the defender run on their own next turn, whereas a full attendance spends that turn and leaves them no chance to escape before the aggressor plays again.

## Structure (Rule Book p.12, 4)

Two phases only - there is no separate Block or Assign Damage phase:

1. **Ranged and Siege Attacks** - the **defender** attacks first.
2. **Melee Attacks** - the **aggressor** attacks first.

In each phase the players **alternate**: the current attacker either makes one attack or **passes**. A phase ends when **both players pass in a row**. The whole combat ends when one player is **forced to retreat** (Melee phase), or when neither wants to attack any more - then it is a **draw** and the **aggressor must withdraw** (see "Outcome").

## One attack, step by step (Rule Book p.12 "Ranged and Siege Attacks" 3-6; p.13 "Melee Attacks" 1-2)

1. **Attacker plays attacks** (and any special effects), as in combat against enemies, totalling them in a column.
   - **Ranged and Siege phase:** only Ranged and Siege Attacks; **no cards played sideways**. If the blocker is the **defender** and the fight takes place on a **fortified site** (a keep or mage tower), the aggressor may use **Siege** Attacks only. (There is no "double fortified" case here: the rule only switches Ranged off.)
   - **Melee phase:** any mix of Attacks, including Ranged and Siege. **Fortifications are ignored.** Any card may be played sideways as **physical Attack 1** - and doing so adds a physical component to that attack (so every Block becomes efficient against it, and Units with Physical resistance get their Armor doubled - see step 3).
2. **Blocker plays Blocks** (and special effects), as in combat against enemies.
   - Block efficiency works as usual (`enemy-abilities.md`, "Attack elements and block efficiency"): efficient Blocks count fully, inefficient ones are added up, halved and rounded down. **Special case:** an attack made of several elements counts a Block as efficient if it is efficient against **at least one** of the elements in it.
   - Unlike enemy combat, a **partial block is useful**: the attack is **reduced**, not "blocked or not".
   - **Ranged and Siege phase:** the attack loses **1 point for every 2 points** of (efficiency-adjusted) Block - round down. This mirrors the **Swift** enemy ability. If the blocker uses an effect that says a blocked enemy **loses Swiftness**, the Block works fully instead (1 point per point).
   - **Melee phase:** the attack loses **1 point per point** of (efficiency-adjusted) Block.
   - Worked example from the Rule Book (Ranged phase): Fire Ranged Attack 4. An Ice Block 4 is efficient: 4 Block → attack reduced by 2 → **2** remains. A plain Block 7 is inefficient against Fire: halved to 3 → attack reduced by 1 (3 ÷ 2, rounded down) → **3** remains.
   - Same numbers in the Melee phase (derived from the rule above, not printed): Ice Block 4 leaves **0**; plain Block 7 (counted as 3) leaves **1**.
3. **What's left becomes damage, and the attacker spends it** (contrast enemy combat, where the player taking damage assigns it). Damage now rounds in the **blocker's favour**: the attacker needs a target's **full Armor** in damage to wound it, and leftovers that buy nothing are wasted.
   - **Wound an unwounded Unit:** spend damage equal to that Unit's **Armor**. If the Unit has a resistance to **at least one element** in this attack, its Armor counts **double** for this (QRS p.2; Rule Book p.24). Wounded Units can't be targeted.
   - **Wound the Hero:** spend damage equal to the Hero's **Armor** (left number of their Level token); each time, they take one Wound card into hand. Repeatable. The usual **knock-out** rule applies (`enemy-abilities.md`, "Knock-out").
   - **Melee phase only - steal an Artifact:** spend **5 damage** per Artifact. The stolen card goes into the **attacker's discard pile**. It can be taken from the blocker's **discard pile**, their **Play area**, or a **Banner on a Wounded Unit** - including a Unit wounded earlier in this same attack. It can't be taken from their hand, Deed deck, or from a Banner on an unwounded Unit. (The p.23 summary calls these "used Artifacts or Banners assigned to a Wounded Unit".)
   - **Melee phase only - force a retreat:** treat damage as Move points. Choose an **accessible, safe space adjacent** to the fight - one where the blocker would not have to assault a fortification or fight another player - and spend damage equal to that space's **unmodified Move cost** (the Day/Night board value, ignoring cost-changing effects; city spaces cost 2 - `reference-tables.md`). The blocker's figure moves there and **the combat ends at once**. This move **never provokes** rampaging enemies.
   - The attacker may leave damage unassigned, and must if no remaining target's Armor is low enough.
4. Then the other player becomes the attacker.

## Special combat effects (Rule Book p.13, "Special Combat Effects")

Most non-Attack/Block effects from enemy combat also work against a player, adapted like this:

- Effects that target **"an enemy"** may target one of the opponent's **unwounded Units** - **never the opponent's Hero**.
  - From a **red** card, or a Unit ability paid with **red** mana: no effect on a Unit with **Fire resistance**. From a **blue** card / **blue**-mana Unit ability: no effect on a Unit with **Ice resistance** (also QRS p.2 / Rule Book p.24, "Unit Resistances").
  - "**Destroy** an enemy" **wounds** the Unit instead.
  - A Unit's Armor can never be reduced **below 1**.
- **Block side effects** that act on "the blocked enemy" may target any Unit that **contributed to the attack** being blocked (if there is one). A side effect that needs a **successful** block works only if the blocker reduced the attack to **zero**.
- Effects whose strength or cost depends on the **number of enemies** count: the opponent's **Ready, unwounded Units**, plus the opponent's Units **contributing to the current attack or block**, **plus 1** for the opponent's Hero. (Shades of Tezla's FAQ applies this to *Forked Lightning* - `shades-of-tezla-rules.md`, "Cards and Skills".)
- Effects that change values or rules (e.g. ignoring fortifications) last for the **whole combat**.
- Effects that **stop an enemy from attacking** may be played while you are blocking: pick one Unit contributing to the attack and **subtract its contribution** from the attack total. That Unit stays Spent. This can't cancel the opponent's special effects or Blocks.
- Effects that let you **skip the Block and Assign Damage phases** cancel **one** attack (Ranged/Siege or Melee) instead: it deals no damage, but the cards stay played and the Units stay Spent, and the combat goes on.

Card-specific PvP rulings recorded elsewhere: *Tempered Steel* (`apocalypse-dragon-misc.md`, Coral FAQ), *Forked Lightning* (`shades-of-tezla-rules.md`).

## Outcome (Rule Book p.13, "Combat Outcome"; summary p.23)

**Someone was forced to retreat** - the other player wins and may gain Fame:

| Winner compared with the retreating player | Winner's Fame |
|---|---|
| Lower **level** | **1 + 2 per level** of difference |
| Same level, lower **Fame** | **1** |
| Same level and same or higher Fame (and therefore also any higher level) | 0 |

Worked examples (derived from the table, not printed): a level 2 winner who pushes out a level 5 Hero gains 1 + 2 × 3 = **7** Fame. Two level 3 Heroes with 10 and 12 Fame: the 10-Fame Hero gains **1** for winning; the 12-Fame Hero gains nothing.

**Draw** - the combat ended because neither player wanted to attack any more: nobody gains Fame, and the **aggressor withdraws** to the space they attacked from. That move is **not** Forced Withdrawal, but if that space isn't safe, Forced Withdrawal then applies from there (Rule Book p.13, 2a; `round-and-turn-structure.md`).

The book lists no Shield, Reputation or other reward for winning a PvP fight beyond the Fame above; what the attacks themselves did (Wounds dealt, Artifacts stolen) stands. A player's **keep** is different: if its owner is absent, assaulting it is a normal fight against a random grey garrison token (`sites.md`, "Keep"; `conquer-and-hold.md`).

## Main differences from enemy combat (Walkthrough p.19)

- **Blocking:** against enemies a Block stops the whole attack or nothing; against a player, Blocks **reduce** the attack - by half their value in the Ranged and Siege phase (like blocking a Swift enemy), fully in the Melee phase.
- **Damage:** against enemies **you** assign the damage you take, but it rounds against you (1 damage still wounds a high-Armor Unit). Against a player, the **attacker** assigns it, but it rounds in the **defender's** favour (full Armor needed per Wound; leftovers wasted).
- The Melee phase's damage can also **push the opponent off the space** (the only way a fight ends with a winner) or **steal Artifacts**.

Tactical note (Walkthrough p.19): a player with an empty hand and spent Units is an easy target. Once the End of the Round is announced nobody can be attacked, so emptying your hand is safe then; but with cards in hand and an empty Deed deck you face a choice - announce the End of the Round (and waste the cards), or play them out and stay exposed until your next turn.

## Where PvP is switched off

- **First game / First Reconnaissance:** PvP is off unless the players agree otherwise (Rule Book p.18); the Walkthrough strongly recommends leaving it out of the first game and not even explaining it (Walkthrough pp.2, 8). No PvP during the final turns after the city is revealed (Walkthrough p.19). See `first-reconnaissance.md`.
- **Variant "No Player versus Player Combat"** (Rule Book p.16): `base-variants.md`.
- **Cooperative scenarios** and **teammates** in team scenarios: never (Rule Book p.7, 8e; p.15; `team-rules.md`).
- **One to Return:** after the End of the Night is announced, nobody may start PvP (Rule Book p.22; `one-to-return.md`).
- Competitive scenarios otherwise include PvP: the Walkthrough (p.20) notes they get "rougher" once it's used; `full-conquest.md`, `conquer-and-hold.md`.
- Spaces where several figures may stand never host a fight: the **portal**, a **conquered city**, and the Against the Horsemen central glade-portal (`against-the-horsemen.md`).

## Status

Transcribed from Rule Book pp.12-13 with the p.23 summary, Walkthrough p.19 and QRS p.2. Reading notes, not printed rules:
- "Unmodified Move cost" for a forced retreat is read as the Day/Night board cost of that space in the current Round, before any cost-changing effects.
- The partially attending defender's "start of turn effects" are not listed for that option; this doc treats them as unavailable, since that option explicitly does not take the turn in advance.
- "Any unused mana crystals remain" (p.12, 3b) is restated as printed; the book does not say whether mana **tokens** gained during the fight also wait for the next turn.
