# The Lost Legion variant rules

Source: `Mage-Knight-Board-Game-Ultimate-Edition-Expansion-Rule-Books-September-2018.pdf` (The Lost Legion expansion, Scenario Book "I. Variant Rules"), pages 10–11, plus the Volkare's Camp card pictured on p.3. The PDF is an image-only scan; everything below was read from page renders at zoom 3.

The Scenario Book introduces these as optional rules to mix into other scenarios. Each heading carries the format the rulebook prints next to it. None of them is implemented in the app. Two of them do touch things the app models:

- **Volkare's Camp in Place of a City** affects scoring (the camp counts as a city; pursuit Shields add Fame) — entered through the existing city inputs, see "Scoring" below.
- **Control Over the Offers** and **More Players → Tactics in cooperative scenarios** interact with the Dummy Player's end-of-round and Tactic rules (`dummy-player.md`, `docs/context-dummy-player.md`).

The general Volkare rules these variants lean on (army by level, his attack, assaulting him, cooperative assault) are in `volkare-combat.md`.

Designer note (Expansion Rule Books p.10, Scenario Book intro): some variants and scenarios use this
expansion's content, others only add variety or adjust base-game mechanics. The designers present Mage
Knight as an open game system - they playtested many options, kept the ones they liked, and encourage
players to experiment, combine the variants and scenarios, or invent their own.

## Volkare's Camp in Place of a City (any format) — p.10

Volkare's Camp is a Core map tile. In **any scenario that doesn't already include Volkare but has unconquered enemy cities** (the rulebook names Conquest, Solo and Cooperation scenarios), the camp can replace one city. This is also the rulebook's suggested way to face Volkare in a **competitive** game (p.12), since all three Volkare scenarios are solo/cooperative only.

### Game setup

Three recommended ways to prepare the Core tiles:

1. **Deal one city tile fewer and add the camp**; shuffle all Core tiles together. Recommended for your first games with Volkare (it guarantees he appears).
2. **Deal one city tile fewer, shuffle the Core tiles, and put the camp at the bottom.** Recommended for early cooperative or solo games where the last city is high level — the camp becomes the final trial.
3. **Shuffle the camp in with the city tiles and pick the required number of city tiles at random.** The recommended standard method once you know the variant — you can't be sure Volkare is in the game until the cities are revealed.

### Revealing the camp

- When the camp tile is revealed, put the **Volkare's Camp card** and Volkare's **large token** next to the map.
- Set Volkare's clix dial to the **city level** the scenario specifies (or the one you chose as difficulty). Draw enemy tokens of the colours the dial shows and place them around his token (army table: `volkare-combat.md`).
- Put Volkare's figure on his camp. **He never moves** — he stays there until the players conquer the camp or the game ends.
- His tokens are revealed exactly like a city garrison: face down until someone is adjacent to the camp, **by Day or Night alike**.

### Assaulting the camp

- Assault Volkare in his camp as you would a city, alone or cooperatively (rules: "Assaulting Volkare" and "Cooperative assault on Volkare" in `volkare-combat.md`), except that **you lose no Reputation**.
- The camp space costs **2 Move**, as cities do.
- The camp is protected by **walls** on some sides: assaulting from such a direction costs 1 more Move, and the enemies (or the share assigned to the player attacking across the wall) are fortified. (Wall rules: `lost-legion-rules.md`, "Walls".)
- On top of the normal Volkare combat rules (don't forget his own attack), mark defeated troops with Shield tokens **on Volkare's large token**:
  - **1 Shield for each red or white token** you defeat;
  - **1 Shield for every two grey or green tokens** you defeat, rounded down (three greens = 1 Shield, same as two greens or one green + one grey).
- Not all troops defeated → nothing else happens. You go back to your original space; you or someone else can fight the remaining troops later, **as with cities** (so the surviving tokens stay, and earlier Shields stay on the token).
- All troops defeated → Volkare is captured and the camp is conquered. The assaulting player (or the player who called the cooperative assault) moves onto the camp space.
- The **camp leader** is decided by the Shields on Volkare's token, by the same rules as a city leader. It need not be the player who moved onto the camp. (The camp card on p.3 adds the city-style tie-break: the player who placed a Shield there first. That card's text is small in the scan — treat this tie-break as **Unverified - check the physical component**; the base city rule it mirrors is the same.)

### Conquered camp

Once conquered, the camp gives three advantages — **on the camp space and on every space adjacent to it**:

- **Hand limit**: every player with at least one Shield on the camp (Volkare's token) adds to their Hand limit the number of **keeps they own anywhere on the map**, while they are on or adjacent to the camp. For the **camp leader** the camp also counts as a **keep**, so near the camp or any of their keeps their Hand limit is +1 plus the number of keeps they own.
- **Recruiting**: any Unit recruitable at a **keep** or a **village** can be recruited at the camp, and also on any space adjacent to it (including a village space) — you may start an interaction on those spaces and recruit as if you were in the camp. You may also spend Influence to add Regular (silver) Units to the offer: **1 Influence per Unit added**. For interaction at the camp or adjacent spaces you also get **extra Influence equal to the number of your own Shields on Volkare's token**.
- **Pursuing**: orcs and Draconum still hide around the camp. On the camp or an adjacent space you may start a combat with a drawn **green** token, a drawn **red** token, or **both** (your choice). Defeating them gives Fame only, nothing else. If you defeat at least one of the drawn tokens, mark the space with your Shield; **nobody can pursue on that space again**.

### Scoring

- The **camp leader counts as a city leader**, and **a Shield on Volkare's token counts as a Shield on a City card**.
- **Each Shield placed on the camp or an adjacent space by pursuing adds 1 Fame to the Greatest Conqueror category.**

For the app (owner decision, issue #378): the camp scores like a city, so the Score Calculator has **no separate input** for this variant. Enter it through the existing city inputs:

- A conquered camp counts as a **conquered city** (e.g. Solo Conquest's "Cities Conquered" and the all-cities bonus — the camp replaced one of the cities, so conquering every city includes the camp).
- **Pursuit Shields** have no field of their own. In solo play no Titles are awarded, so which line the Fame lands on doesn't change the total: add **1 per pursuit Shield** to your Fame total. Don't count them as Greatest Conqueror Shields — that input is 2 Fame per Shield on a keep, mage tower or monastery, which would double-count them.

### Sub-variants

- **With Random Cities** (base-game variant, Ultimate Edition Rule Book p.16): treat the camp space like any other city tile and the Volkare's Camp card like any other City card. Be aware that Volkare is easier to beat without all the walls, and some cities get hard to conquer when double fortified.
- **Megapolis** (base-game variant, Ultimate Edition Rule Book p.18): Volkare **cannot** be part of a Megapolis, unless you write your own rules for it. If you play with high-level cities, simply set Volkare very high too.

## Adjusting Volkare's Level (cooperative or solo vs. Volkare) — p.10

For games against Volkare, where his level is the chosen difficulty. If after a few turns or Rounds the game proves much easier or harder than expected:

- **At the end of each Round**, the players may raise or lower Volkare's level by **up to the number of real players** in the game.
- **All players must agree**; otherwise the level stays.
- Remember to adjust his army to the new level.
- Allowed **only before the first real fight with Volkare** (before his troops are revealed for the first time). After the first fight his level is fixed.

Note for scoring: Volkare's Return/Quest scoring uses the chosen **Combat level** (30/40/50) and **Race level** (×1/×1.5/×2), not his numeric level, and the rulebook does not say whether an adjusted level should change which Combat level you score at. **Unverified** — the text is silent on it.

## More Players (cooperative or competitive) — p.11

With the fifth Hero (Wolfhawk) and the other added components, one more player can join: **5-player competitive** and **4-player cooperative** games. Expect a slower, longer game.

- You can add one player to most base-game scenarios. Follow that scenario's normal rules, and remember to add **one extra die to the Source and one extra Unit card to the Unit offer** for the new player.
- **Map tiles**: if the scenario's tile counts depend on player count, take the settings for the previous highest player count and, for the extra player, add:
  - 2 countryside tiles;
  - 1 non-city Core tile;
  - 1 city tile — unless the number of cities doesn't depend on the number of players. If this means you need **5 city tiles**, you must use the Volkare's Camp in Place of a City variant (the game has only four city tiles), with the camp as the fifth.
- **Tactics in cooperative scenarios**: in a **four-player cooperative** scenario, **do not remove Tactics** during the game, even if the scenario says to.

## Control Over the Offers (solo) — p.11

In solo play (against a Dummy Player or Volkare) the Spell and Advanced Action offers change very slowly. This variant gives access to more cards:

- At the end of each Round you still remove the **bottom-most card of each offer**, as in the base game (and process the Dummy Player accordingly — the Dummy's end-of-round step uses those cards, see `dummy-player.md`).
- In addition, you **may** also remove the **middle card of one or both offers**. So in total you replace two to four cards.
- Decide before you start revealing the new cards. If you forget, just remove the bottom-most cards only.

The rulebook doesn't say what happens to the removed middle cards; read literally they leave the offer like the bottom card does, but they are not given to the Dummy Player. **Unverified** — the text is silent on it.

## Slowing Down the Leader (competitive) — p.11

For competitive games where one player runs away with the Fame lead. These variants penalise the Fame leader and/or help those behind. Pick one, and agree on it **before players choose Heroes** (some Heroes cope better with certain disadvantages). The rulebook suggests also considering a Hero auction (base-game variant "Auctioning the Heroes", Ultimate Edition Rule Book p.16), and warns that Fame is only one measure of who is really ahead.

### Magical Seals

Two versions, depending on how much you want to hold the Fame leader back.

- **Mild Seals**: at the start of the game, take one mana token of each basic colour (red, blue, green, white) and place them randomly, one each, on the **first space of rows 3, 5, 7 and 9** of the Fame track. While a token is there, **no player may enter that row**: they stay on the last space of the previous row. At any time, any player may **remove the lowest blocking token by paying one mana of its colour**. (Players behind in Fame will gladly leave that to the leader.)
- **Heavy Seals**: as Mild, but use **two tokens of each basic colour** (eight tokens) placed randomly on the **first space of rows 3 to 10**, plus **one gold mana token on the first space of row 2**, which works the same way except it can be removed by paying mana of **any** colour. The rulebook notes Heavy Seals combine well with Hero auctioning: starting one or two Fame behind matters less, since other players are more likely to break the first lock.

"Lowest blocking token" means the token on the lowest-numbered row still sealed, so seals come off in order. The rulebook does not say what happens to Fame gained while a player is held at a seal — whether it is lost or counted once the seal is removed. **Unverified** — the text is silent on it.

### Envy and Pity

- At the end of each **Day** Round, the player with the **most Fame adds one Wound to their deck** (nobody does if there's a tie for most).
- At the end of each **Night** Round, the player with the **least Fame may remove one Wound from their deck** (if tied, all tied players may).
- **Intense variant**: both happen at the end of **every** Round.

### Ghostly Attacks

Unlike the two above, this only triggers when a player gets too far ahead in Fame (or someone falls too far behind).

- **Preparation**: at the start of the game, place a **brown** (Dungeon Monster) token and a **red** (Draconum) token face down on the Fame track. You may keep them on the first Fame row nobody has reached yet, as a reminder to check whenever someone levels up.
- **Level-up check**: whenever a player gains a level, compare their level with everyone else's. They are fine if they are **no more than 1 level above any other player and no more than 2 levels above the last player**. Otherwise they are attacked — use the highest line that applies:

| Player's lead | Attacker |
|---|---|
| 2 levels above any other player, or 3 above the last player | the brown monster |
| 3 levels above any other player, or 4 above the last player | the red Draconum |
| 4+ levels above any other player, or 5+ above the last player | both |

  Rulebook hint: something happens only if there is an empty Fame-track row between this player and the others, or the last player is three rows behind.

  Notes from the rulebook: a player is never attacked on their first level-up (a player with negative Fame still counts as level 1). On their second level-up they are attacked if no other player has gained a level yet. On their third they are attacked if no one has gained two levels, or if some player has gained no level at all; if nobody else has gained a level yet, the Draconum attacks — and so on. In a two-player game the first condition is all that matters. With more players only a player far ahead of all the others is attacked (by either condition or both), but if one player lags far behind, several others may be attacked when they level up, because the second condition is met.

  ("Higher than any other player" means higher than **every** other player, i.e. the lead over the second-highest player; the rulebook's own note "only a player who gets too far ahead of all others gets attacked" confirms this reading.)
- **The attack**: the check is made as the player is about to gain a level. As soon as they finish their End of Turn sequence (including the level-up), they reveal the token(s) about to attack them and put them in front of themselves; the track tokens are immediately replaced with new face-down tokens of the same colours.
  - Before the player's next turn (by Round Order), the enemies attack. The player may choose whether to attend the combat fully, under the same conditions, limits and benefits as when attacked by Volkare (`volkare-combat.md`, "Attention to the combat"). In particular, a player whose Round Order token is face down cannot attend fully.
  - Only the first three combat phases are played: **Ranged and Siege Attack, Block, Assign Damage**. Enemies killed in the Ranged and Siege phase disappear; enemies blocked in the Block phase disappear; the rest disappear after dealing their damage (including special abilities). **There is no Attack phase, and no Fame or other reward** is gained even if the player kills or destroys them by some effect. Killing them at range is just one way to avoid their attacks.
  - The point: a player too far ahead must spend resources or take Wounds on their Hero or Units for no gain, which slows them down.
