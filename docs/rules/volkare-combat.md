# General Volkare: figure, army and combat

Source: `Mage-Knight-Board-Game-Ultimate-Edition-Expansion-Rule-Books-September-2018.pdf` (The Lost Legion expansion), pages 7–9 ("General Volkare", "Combat Situations", "Simultaneous Planning"). The PDF is an image-only scan; everything below was read from page renders at zoom 3 or higher.

These are the **common rules for every scenario or variant that features Volkare** — Volkare's Return (`volkares-return.md`), Volkare's Quest (`volkares-quest.md`) and the Volkare's Camp in Place of a City variant (`lost-legion-variants.md`). A scenario's own text overrides them where it says so (p.7 intro).

App scope: the Dummy Player tab's Volkare mode narrates Volkare's card reveals only and never resolves combat (see [ADR-0004](../adr/0004-volkare-narrates-cards-not-simulates-board.md)). This doc exists so the rules survive once the PDFs leave the repo, and because the army table below is what an Enemy Picker "draw Volkare's army" feature would need.

## Components (p.7)

- **Figure** — a miniature on a clix base (a rotating dial, the same mechanism as the city figures). The dial is set to Volkare's **level** and its window shows how many enemy tokens of each colour make up his army.
- **Large token** — a round token showing Volkare himself; it carries his six possible attacks (see "Volkare's own attack") and the Arcane Immunity icon. Keep it beside the map and place his army's tokens around it. The point of the arrangement: to defeat Volkare you must defeat **all** of his troops.
- **Scenario cards** — each Volkare scenario has a card summarising its special rules and Volkare's behaviour. Keep it next to the map (the scenario docs say how to orient it).
- **Volkare's Camp tile** — a Core map tile. Some scenarios require it; in others it can stand in for a city (the Camp variant); otherwise leave it out of the game.
- **Volkare's Deed deck** — in some scenarios Volkare has his own deck that decides what he does. The scenario says how to build it. Shuffle it very thoroughly (so he acts unpredictably), keep it face down beside his token; revealed cards form his face-up discard pile.
- **Mana die** — Volkare usually needs one ordinary mana die of his own, kept on or near his token.

## Volkare's figure on the map (p.7)

Depending on the scenario, the figure is either static (like a city) or moves by scenario rules. When it moves:

- It ignores terrain, walls and sites, and can enter any terrain; Move costs do not apply to it. The scenario simply says "Volkare moves one space in that direction" and he does.
- His movement never provokes rampaging enemies.

## Volkare's army by level (p.7)

Volkare's **level** comes from the scenario's difficulty table. The clix dial covers **levels 4 to 15**. Volkare is never below level 4.

His army is typically a few white or grey tokens (the remains of his Lost Legion) plus some red and many green tokens (his Draconum and Orc Khan allies). Unless the scenario says otherwise, **his tokens are face down**.

Number of enemy tokens of each colour, as printed on p.7 (every cell re-read from the page; a blank on the page is written 0 here):

| Level | White | Grey | Red | Green | Total |
|---|---|---|---|---|---|
| 4 | 0 | 1 | 1 | 2 | 4 |
| 5 | 1 | 0 | 1 | 2 | 4 |
| 6 | 1 | 0 | 1 | 3 | 5 |
| 7 | 1 | 0 | 2 | 2 | 5 |
| 8 | 1 | 1 | 2 | 2 | 6 |
| 9 | 1 | 1 | 2 | 3 | 7 |
| 10 | 1 | 1 | 2 | 5 | 9 |
| 11 | 2 | 0 | 2 | 5 | 9 |
| 12 | 2 | 0 | 2 | 6 | 10 |
| 13 | 2 | 0 | 2 | 7 | 11 |
| 14 | 2 | 0 | 3 | 6 | 11 |
| 15 | 2 | 1 | 3 | 6 | 12 |

(The Total column is added here; it is not printed.) The token colours are the ordinary enemy piles: white = City Garrisons, grey = Keep Guardians, red = Draconum, green = Marauding Orcs — see `enemy-tokens.md`.

### Levels the dial does not show

- **Above 15 (even levels)**: set the dial to **half** the required level and give him **twice** the tokens it shows. The rulebook's example: level 16 → set the dial to 8, which shows 1 white, 1 grey, 2 red, 2 green → Volkare gets 2 white, 2 grey, 4 red, 4 green.
- **Even higher or odd levels**: the rulebook leaves it to the players ("it is your scenario and your difficulty choice"). Its example for **level 36**, giving two options of similar but not identical difficulty:
  - set the dial to 12 and triple the tokens → 6 white, 0 grey, 6 red, 18 green; or
  - add up the armies for levels 15 + 15 + 6 → 5 white, 2 grey, 7 red, 15 green.

  Both printed results agree with the table above (12 × 3 = 2/0/2/6 × 3; 15 + 15 + 6 = (2+2+1)/(1+1+0)/(3+3+1)/(6+6+3)), which is an independent check on the table reading.
- The multiplayer difficulty tables go as high as level 50 (Volkare's Quest, Legendary, 4 players). The rulebook notes that armies of this size were defeated in playtesting.

## Combat versus Volkare (p.7)

Combat with Volkare happens in two ways, each defined per scenario: **Volkare attacks a player**, or **a player attacks Volkare** (an assault).

However it starts, it is ordinary combat: the same four phases (Ranged and Siege Attack, Block, Assign Damage, Attack) and the same rules as fighting enemy tokens. The player faces **all** the enemy tokens in his army (unless the army is split in a cooperative fight, below).

- **Fortification**: unlike a city garrison, Volkare's troops are **not** fortified by default. They are fortified only if you attack Volkare while he is on a fortified site, or across a wall. So normally you can freely combine Ranged and Siege attacks in the Ranged and Siege Attack phase against tokens without the Fortified ability; only tokens that have Fortified themselves need Siege.

### Volkare's own attack

Volkare fights alongside his troops. **Before the combat**, roll his mana die and put it on his large token next to the matching mana symbol: that column is the attack he uses against you in this combat.

- Every one of his attacks is **Brutal** and has **Assassination** (damage from it cannot be assigned to Units, so the Hero must take all of it, plus any extra effects; it can still be blocked with Units' help — see `enemy-abilities.md` / `enemy-tokens.md` for the ability definitions).
- The element, strength and any extra ability depend on the colour rolled. Read from the token picture on p.7 (and the same token on p.3):

| Die colour | Attack | Extra ability (besides Brutal + Assassination) |
|---|---|---|
| Red | Fire 3 | none |
| Blue | Ice 3 | none |
| Green | Physical 4 | Poison |
| White | Physical 3 | one more icon, which looks like Swift — **Unverified - check the physical component** |
| Black | Physical 3 | one more icon, which looks like Paralyze (a pale human figure) — **Unverified - check the physical component** |
| Gold | Cold Fire 3 | none |

  The strengths and elements are clearly legible; the token is only about 150 px wide in the 150 dpi scan, so the small extra-ability icons under the white and black columns could not be read with certainty. The Brutal (skull) and Assassination (dagger) icons appear under all six columns.
- Treat his attack like any enemy attack: block it in the Block phase, or take its damage as Wounds in the Assign Damage phase (and suffer Poison or Paralysis if it has them). Because of Assassination, none of it can go to Units.

### Defeating Volkare

- Volkare himself **cannot be targeted** by your attacks, in either the Ranged and Siege Attack phase or the Attack phase. You defeat him by defeating **all of his troops**.
- The only way to avoid his attack is to kill all his troops in the Ranged and Siege Attack phase; he is then defeated immediately.
- **Arcane Immunity** (icon on his token): Volkare is immune to every special effect that would destroy him, stop him attacking, or otherwise affect him. (This protects Volkare himself; his army tokens have only their own printed abilities.)

### Combat with Volkare at a glance

1. Roll his die to fix his attack.
2. **Ranged and Siege Attack phase** — any number of Ranged/Siege attacks, each against one or more of his troops (never him). Eliminate them all and Volkare is defeated; combat ends.
3. **Block phase** — the remaining tokens and Volkare himself attack; block any of these attacks one by one, in any order.
4. **Assign Damage phase** — assign damage from every unblocked attack (including Volkare's) one by one, in any order, remembering his Brutal and Assassination.
5. **Attack phase** — any attacks of any type against his troops (never him). Eliminate them all and Volkare is defeated.

## Combat situations (p.8)

### Volkare attacks a player

- As with his movement, he attacks regardless of terrain and map features, and his attack never provokes rampaging enemies.
- He **ignores site fortifications**: it does not matter if the player is on a fortified site or attacked across a wall. (A Mage Knight who accepts his challenge meets him on open ground.) The same holds when he assaults a player across a wall — the player gets no wall benefit, because Volkare ignores map features (p.5, "Walls").
- Scenarios usually give the attacked player two options: flee, with a scenario-defined penalty (see each scenario doc), or face him — described here.
- **Attention to the combat**: a player attacked by Volkare chooses whether to take their full turn in advance to attend the combat fully, exactly as when attacked by another player:
  - **Take the turn**: flip their Round Order token face down, use everything as if it were their turn, then perform their end-of-turn sequence — and skip their next turn.
  - **Don't take the turn**: they cannot use their normal one die from the Source, nor any Skill usable once per turn, and they do not perform an end-of-turn sequence.
- There is no limit on Volkare's ability to attack: he can attack a player whose Round Order token is already face down (because they joined a cooperative assault, or were attacked by another player). Such a player has no choice — they fight without taking their turn.
- **Outcome**: either all his troops are eliminated (he is defeated) or not. What follows is up to the scenario.

### Assaulting Volkare

- A player attacks Volkare as **their action for the turn** by moving into his space, as if attacking another player. The *Underground Attack* Spell may be used for this.
- It **counts as an assault** (e.g. for the Heroes Unit's refusal to join assaults on fortified sites — see `lost-legion-rules.md`), but the player **loses no Reputation** for it — the locals don't yet know whether Volkare is friend or foe.
- The combat is as above, except:
  - Rampaging enemies provoked by the player's movement also join the battle. Keep them separate; failing to kill them does **not** affect the outcome against Volkare.
  - If Volkare is on a fortified space, or the player attacks him across a wall, his troops are fortified.
- **Outcome**:
  - Volkare **not defeated** → the attacker returns, free of charge, to the space they attacked from. If that space is not safe, they are subject to Forced Withdrawal (base-game rule, Ultimate Edition Rule Book p.11: backtrack your move until you reach a safe space, adding a Wound to your hand for each space moved while backtracking).
  - Volkare **defeated** → remove his figure from the map and move the attacker into his space.
  - In both cases the scenario says what happens next.

### Cooperative assault on Volkare

Agreed and set up the **same way as a cooperative assault on a city** (base game), and all its conditions apply unless stated otherwise: every participant must agree to the attack and to the proposed distribution of enemies, all except the active player forfeit their next turn, and every participant must be **adjacent to Volkare's space**. (When Volkare moves around the map, this is harder to synchronise.)

**Distributing enemies** — players get more control than in a city assault:

1. Split Volkare's army into **elite** troops (white and red tokens) and **common** troops (grey and green tokens), and count each group.
2. Agree how many elite and how many common tokens each player will face. Every token must be assigned.
3. Shuffle each group and deal it out randomly. Players choose only *how many* elite and common tokens they face, never exactly which colours (e.g. how many reds versus whites).

**Course of the battle**:

- As in a cooperative city assault, players resolve their parts **one at a time**, starting with the active player and continuing in Round order. Each first moves to Volkare's space (no other movement is allowed) and then fights their share.
- Each share is a separate, ordinary fight, and **Volkare takes part in every one** — each player has to face his attack. **Roll his die only once**, after the enemies are distributed and before the first player starts, so everyone faces the same attack.
- Fortification can differ between players: one may face fortified troops because they attack across a wall, another not. If Volkare is on a fortified space, everyone faces fortified troops. Effects that ignore site fortifications, and effects that affect "all enemies", affect only that player's own share.
- Each player must also fight any rampaging enemies their own movement provokes. If two players would provoke the same one, the player earlier in the Round order fights it.

**Outcome**:

- To defeat Volkare every one of his troops must be eliminated. If **any** player fails to clear their share, Volkare is not defeated and **all** players return to their original spaces.
- If every player clears their share, Volkare is defeated collectively: remove his figure, move the player who **initiated** the cooperative assault into his space; the others return to their original spaces.
- In both cases the scenario says what happens next.
- **Special case**: a player who clears their whole share in the Ranged and Siege Attack phase ends their part there and does **not** face Volkare's attack, even if Volkare is not defeated because another player failed.

### Cooperative defense (p.8)

In some cooperative scenarios Volkare attacks players on spaces where player-vs-player combat isn't allowed and several figures can stand together — **cities and the portal**. Players there may agree on a cooperative defense.

- **Agreement**: the defenders must agree on how to distribute the enemies; if they don't, the defense fails (the scenario says what that means). Usually everyone agrees, but if a separate group of players (or a lone player) wants to face Volkare on their own, **the group containing the player who plays soonest after Volkare** is chosen.
- **Distribution**: as for a cooperative assault (elite and common groups dealt separately). A player assigned no enemies takes no part in the defense.
- **Attention to the combat**: as with any defense, each player chooses whether to take their turn in advance (flipping their Round Order token face down) to attend fully. A player whose token is already face down, or who has no non-Wound cards in hand, cannot choose to attend fully.
- **Course of the battle**: exactly as a cooperative assault, except players do not move, and fortifications play no role for either side.
- **Outcome**: the scenario says what happens if the players defeat Volkare (every player clears their share) and if they don't.

## Simultaneous planning (p.9)

Cooperative Volkare fights can be the biggest combats in Mage Knight, so the rulebook recommends planning them in parallel:

- After distributing the enemies, **roll Volkare's die**, then every player reveals their assigned tokens and may start planning.
- **The Source**: players may agree who will use which die. Players acting earlier may use Source-manipulating effects to help later players, but dice are not returned until the end of the turn.
- **Reverting**: the usual rules for taking back actions apply. You may plan the entire combat ahead, except where a random effect or newly revealed information occurs — everything done before that point becomes fixed (e.g. using an effect that rerolls mana dice fixes everything you did before it).
- **Summoning**: a summoner's monster appears at the start of your Block phase, so if you want to hit some enemies in the Ranged and Siege Attack phase you must do it before the summoned enemy is revealed.
- **Describing the combat**: when the first player (in Round order) has finished planning, they announce it and walk the others through their fight phase by phase, attack by attack (enemy by enemy in the Block and Assign Damage phases) — not forgetting Volkare's attack. The others should watch for overlooked enemy abilities. A player facing a summoner they won't shoot may describe only the first part (move to Volkare's space and the Ranged and Siege attacks), then reveal the summoned monsters and resume planning with that first part fixed (cards, mana, Skills used and enemies eliminated so far set aside).
- A player should not describe their part until every player before them has finished.

Sidebar ("A few words about cooperative fights"): Volkare's army is sized for the players to face him together; even split up it usually takes more than one turn (several combats) to destroy. When distributing, weigh each player's strengths — some handle fewer elite enemies better, others many weaker ones.
