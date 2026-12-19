# Round and turn structure

Sources:
- `Mage-Knight-Board-Game-Ultimate-Edition-Rule-Book-September-2018.pdf` (abbreviated **Rule Book**): "Game Flow" p.1, setup diagram p.2 (Tactic cards), "Game Setup" p.3, "One Round of the Game" p.4, "A Player's Turn" p.6, "Movement" p.7 (7d safe space), "End of the Turn" p.11, "Wounds and Healing" p.11, "Player versus Player Combat" p.12, "Summary" and "Turn Sequence Overview" pp.23-24.
- `Mage-Knight-Board-Game-Ultimate-Edition-Walkthrough.pdf` (abbreviated **Walkthrough**): p.7 (first Round, ending the Round), p.12 (Resting, Exhaustion), p.13 (Reverting, Tactics), p.17 (Level ups, Skills), p.18 (End of the Round, preparing a new Round, choosing Tactics).
- Corroboration only: `Mage-Knight-The-Apocalypse-Dragon---Rulebook-WEB.pdf` p.45 (Tactic names/numbers in a worked example) and p.7 (Long Night).

This is the base-game skeleton that every scenario doc and the Dummy Player / Volkare / Proxy Player docs lean on ("End of the Round", "Round Order", "Tactic selection", "Forced Withdrawal", "the lowest card of the Advanced Action offer"...). Scenario docs override parts of it - the scenario always wins.

## Game flow (Rule Book p.1)

1. **Choose a scenario** and any variants (all players must agree - see `base-variants.md`).
2. **Hero selection.** Decide an order for picking Heroes; in that order each player takes a Hero and all its components. As each player picks, they put their **Round Order token** into a column: first picker at the top, last picker at the bottom.
3. **Set up** the game (Rule Book p.3; numbers in `reference-tables.md`, map in `map-shapes.md`), applying the scenario's exceptions.
4. **Play Rounds** until the scenario's end conditions are met or the Round limit is reached.
5. **Score** per the scenario.

Rounds are **Day** or **Night**, alternating Day, Night, Day, Night... (the first Round is Day unless a variant says otherwise - `base-variants.md`, "Daytime Variability").

## One Round (Rule Book p.4)

### 1. Prepare the Round (skipped for the first Round - setup already did it)

In this order:

a. **Flip the Day/Night board** (Day ↔ Night).

b. **Reset the Source:** reroll **all** mana dice in the Source. At least **half** the dice must show a basic colour (red, blue, white, green); if not, reroll **all the black and gold dice together** until that holds. Then the dice that can't be used this Round are **depleted** (black dice by Day, gold dice by Night - set them on the darker part of the Source) (Rule Book p.5; Walkthrough p.18).

c. **New Unit offer:**
   - Put every Unit card still in the offer on the **bottom of its own deck** (Regular / Elite).
   - Put any Advanced Action cards in the Unit offer (from monasteries) on the **bottom of the Advanced Action deck**.
   - Deal new Units equal to **number of actual players + 2** (a Dummy Player doesn't count - `dummy-player.md`).
     - If **no Core tile** has been revealed yet: deal **Regular (silver)** Units only.
     - If **at least one Core tile** has been revealed: **alternate Elite (gold) and Regular**, starting with Elite (Elite, Regular, Elite, ...).
   - Add **one Advanced Action card per monastery on the map that has not been burned**.

d. **Refresh the Advanced Action offer:** remove the card in the **lowest position** and put it on the **bottom of the Advanced Action deck**; shift every other card **down** one position; draw a new card into the **top** position. (Solo/cooperative: the removed card goes into the Dummy Player's deck instead - `dummy-player.md`.)

e. **Refresh the Spell offer** the same way. (Solo/cooperative: the Dummy Player also gains a crystal of the removed Spell's colour - `dummy-player.md`.)

f. **Collect Tactic cards:** take back every Tactic card from the previous Round and display the set for the new Round (Day Tactics for a Day Round, Night Tactics for a Night Round), face up.

g. **Each player:**
   - Flips all **Banner Artifacts** and **Skill tokens** in their play area face up. May take any Banner off the Unit it's assigned to. (The Rule Book p.4 calls this "discard"; Rule Book p.5, 8b and Walkthrough p.18 make clear what happens: the Banner is shuffled back into the Deed deck in the next step. Otherwise it stays on the Unit for the new Round.)
   - **Readies all Units**, including Wounded ones (Wounded Units stay Wounded).
   - **Shuffles all their Deed cards** (hand + discard pile + remaining deck - Walkthrough p.18) into a new Deed deck. Wounds in hand get shuffled in too (Rule Book p.11).
   - **Draws up to their Hand limit.** The limit may be raised by being on or next to an owned keep or a conquered city where they have a Shield (use only the **higher** of the two bonuses - see `cities.md`, `sites.md`), and by any "next time you draw cards" Hand-limit effect that happened on that player's **last turn of the previous Round** (such effects carry over).

### 2. Choose Tactics (Rule Book p.4, 3)

a. **Pick order:** **lowest Fame picks first**, then second-lowest, and so on. **Tie:** the player whose **Round Order token is lower** (played later last Round) picks first.
   - **First Round:** everyone has 0 Fame, so the tie-break decides: the player who picked their Hero **last** picks their Tactic **first**. (In First Reconnaissance the Round Order tokens are randomised at setup instead - Walkthrough p.13.)

b. Each player takes **one** displayed Tactic card, then follows any "**when you take this Tactic**" instruction on it.

c. **Rearrange the Round Order tokens** by Tactic number: **lowest number on top** (plays first), highest at the bottom.

d. **Unclaimed Tactics are set aside** for this Round.

Timing: effects usable "before your turn / on another player's turn" **cannot** be used before Tactic selection is finished (Rule Book p.6, 1c). Players choose Tactics knowing everything set-up revealed: the Units in the offer, the monsters on the map, the Source dice and their own hand (Walkthrough p.13).

Scenario overrides are common - who picks first, whether used Tactics are removed from the game, how a Dummy / Volkare / Proxy Player picks. See the scenario's doc and `docs/context-dummy-player.md` ("Tactic Selection").

#### How Tactic cards work (Walkthrough p.13)

- The big number is the **turn order** for the Round: lower goes earlier. Roughly, **the higher the number, the bigger the card's advantage** - and the later you play.
- Three kinds of effect:
  - **Immediate** ("when you take this Tactic"): do it at once; you may then turn the card face down.
  - **Once per Round**: keep it face up; flip it face down when used.
  - **Permanent for the Round**: keep it face up all Round.
- There is a **Day** set and a **Night** set. At setup the Day Tactics are displayed and the Night Tactics are set aside unshuffled (Rule Book p.3).

#### Tactic cards visible in the PDFs

The PDFs don't reproduce the Tactic cards as such; the Day names and numbers can be read off the Rule Book p.2 setup picture (text partly hidden), and three are confirmed by name-and-number in the Apocalypse Dragon rulebook p.45 worked example ("Tactic card 5 Great Start", "4 Planning", "3 Mana Steal"). All twelve cards below — names, numbers and effects — are verified against the Tactic card scans in the TTS mod (issue #383). Effects are paraphrased.

| Set | # | Name | Effect |
|---|---|---|---|
| Day | 1 | Early Bird | No effect text (consistent with "lower number = less advantage"). |
| Day | 2 | Rethink | When you take it: discard up to 3 cards from your hand (Wounds allowed), then draw that many cards; then shuffle your discard pile back into your Deed deck. |
| Day | 3 | Mana Steal | When you take it: take one mana die showing a **basic** colour from the Source and put it on this card. You may use that mana on any one of your turns this Day; if you do, reroll the die at the end of that turn and return it to the Source. |
| Day | 4 | Planning | At the end of each of your turns, if you have at least two cards in hand before you draw, draw as if your Hand limit were 1 higher. (Rule Book p.11, 7b also names "the Day Tactic card Planning" as a Hand-limit source.) |
| Day | 5 | Great Start | When you take it: immediately draw 2 cards. |
| Day | 6 | The Right Moment | Once this Day, during your turn, you may announce that you'll take another turn immediately after this one; if you do, flip the card face down. (Walkthrough p.17 refers to "Right Moment" giving two turns in a row.) |
| Night | 1 | From the Dusk | No effect text. |
| Night | 2 | Long Night | Once this Night, if your Deed deck is empty: shuffle your discard pile and put **3 random cards** from it back into your Deed deck (not the whole pile); then flip this card face down. Usable even in the middle of end-of-turn drawing — once the deck is empty, follow the card, then keep drawing (Rule Book p.11, 7d). |
| Night | 3 | Mana Search | Once per turn, before you use mana from the Source: reroll up to two Source dice; if any gold (depleted at Night) dice are there, you must pick those first. |
| Night | 4 | Midnight Meditation | Once this Night, before any of your turns: shuffle up to 5 cards from your hand (Wounds allowed) into your Deed deck, then draw that many; then flip this card face down. |
| Night | 5 | Preparation | When you take it: search your Deed deck for any one card, put it into your hand, then shuffle the deck. |
| Night | 6 | Sparing Power | Once before the start of each of your turns, choose one: put the top card of your Deed deck face down under this card, **or** flip this card face down and put every card under it into your hand. |

An earlier draft described Long Night as shuffling the whole discard pile into the deck; the card puts back only 3 random cards. The app models each pile as cards 1-6 (`docs/context-dummy-player.md`, **Tactic Card**), which matches the six Night cards above.

### 3. Play turns (Rule Book p.4, 4)

a. Turns go **top to bottom** through the Round Order tokens, then wrap back to the top.

b. **Announcing the End of the Round:** a player whose **Deed deck is empty at the start of their turn** may announce the End of the Round **instead of** playing their turn. Every **other** player then takes **one last turn**, and the Round ends. Details:
   - **May** announce only if their Deed deck is empty at the start of their turn (Rule Book p.6, 3a).
   - **Must** announce if their Deed deck **and** hand are both empty at the start of their turn (p.6, 3b).
   - Deck empty but cards in hand: their choice - announce, or play the turn with what they hold (p.6, 3c).
   - Hand and deck empty but someone else **already** announced: they must **forfeit** the turn (p.6, 3d).
   - Can't announce on a turn where they have to flip their Round Order token back (p.6, 2d) - see below.
   - The announcing player's turn **ends immediately**: they don't get the benefit of the space they're on (no mine crystal, no Magical Glade Wound removal) (Rule Book p.6, 4; Walkthrough p.13).

c. **After every player's turn**, check the scenario's end conditions. Meeting them usually gives everyone one last turn before the game ends.

d. If the End of the Round has been announced **and** the scenario's end conditions are also met, players get their final turns according to **whichever happened first**.

e. **After your last turn in a Round you may not play any effect**, not even ones normally usable during another player's turn.

f. On your **last turn** of a Round, any effect that raises your Hand limit "the next time you draw cards" **carries over** to the start of the next Round.

### 4. End of the Round / end of the game (Rule Book p.4, 5)

If the scenario's conditions are met or the Round limit is reached, the game ends and the scenario's scoring is applied; otherwise prepare the next Round.

## One turn (Rule Book p.6)

### Before your turn and on other players' turns

- Some Tactics, Skills and the village (plundering) offer effects labelled "**before your turn**" or "**on another player's turn**" - the same thing for game purposes. You may use them while others play, just before your turn, before your first turn of the Round (even if you play first), between two of your own consecutive turns, or in reaction to another player announcing an effect (resolved before that effect - but never in the middle of resolving one).
- You **can't** use them: during your own end-of-turn sequence; before Tactic selection is finished; after your last turn of the Round.
- No **other** effects may be played outside your own turn.
- If such an effect draws cards, the "is my deck empty / is my hand empty" checks are made **after** it.

### Flipped Round Order token (Rule Book p.6, 2)

If your Round Order token is **face down** at the start of your turn, **flip it back and skip the turn**. This happens when, since your last turn:
- you took part in a **Cooperative City Assault** (`cities.md`), or
- in a fully competitive game, you were the **defender** in Player vs. Player combat and chose to **fully attend** it (Rule Book p.12).

Either way, any of **your cooperative or interactive Skill tokens** still in effect expire now. You **can't announce the End of the Round** on a turn you skip this way.

### Forfeiting

If you forfeit your turn (to announce the End of the Round, or because you must), the turn ends at once - not even the benefits of your space apply.

### Regular turn or Rest

If you don't forfeit, choose **Regular turn** or **Rest**. Either way you must **play or discard at least one card** during or at the end of the turn - unless your hand was empty at the start of the turn while your deck still had cards.

Any time between the start of your turn and announcing its end - even before choosing Regular turn vs Rest - you may play **special** effects, and **healing** effects except during combat. Move and Influence effects may technically be played at any time too, but movement and exploring only happen in the **Movement** phase; movement effects played outside it are ignored.

#### Regular turn: movement, then one action

1. **Movement** (optional) - move and/or explore (`map-shapes.md`; move costs in `reference-tables.md`).
2. **Mandatory action**, if the movement caused one:
   - ended on a space with another player → you must start **Player vs. Player** combat (when allowed - otherwise Forced Withdrawal; Rule Book p.7, 8e);
   - entered a **fortified site** (keep, mage tower, city) → you must fight its garrison (an assault);
   - were attacked by **rampaging enemies** you provoked → you must fight them.
3. Otherwise **at most one voluntary action**:
   - **interact** with locals at an inhabited site (village, monastery, your own keep, a conquered mage tower or city);
   - **enter an adventure site** (ruins, dungeon, tomb, monster den, spawning grounds) - usually a fight;
   - **challenge** one or more rampaging enemies (orc marauders, draconum) on adjacent spaces;
   - **burn** the monastery you are on (a fight);
   - or do nothing.
- Only **one** action per turn (mandatory or voluntary), and only **one combat** per turn. No moving or exploring after the action.
- **Unspent Move and Influence points vanish** the moment the action phase starts.

#### Resting (Rule Book p.6, 7; Walkthrough p.12)

No movement, no combat, no interaction. Which Rest you take depends on your hand:

- **Standard Rest** - you hold at least one non-Wound card: **discard one non-Wound card and any number of Wound cards**. This is not healing - discarded Wounds go to your discard pile and come back next Round.
- **Slow Recovery** - you hold **only** Wound cards (the Walkthrough calls this being **exhausted**): reveal your hand to prove it, then **discard one Wound** to your discard pile.
- Playing all your non-Wound cards earlier in the turn changes which Rest you take.
- While Resting you may still play special and healing effects, use Units' healing/special abilities, and you still get your space's end-of-turn benefit (mine, glade) (Walkthrough p.12).

### End of turn (Rule Book p.11; summary p.23)

Announce that your turn is over, then:

1. **Return mana dice** you used to the Source, **rerolling** each first (black by Day / gold by Night lands on the depleted side). Do this first - others need it to plan.
2. Tell the next player they may start (they may insist on waiting until you're completely done). You finish the rest **while they play**; you can't play effects during your end-of-turn sequence.
3. **Forced Withdrawal** if you're not on a **safe space** (below).
4. **Clear your Play area:** return all mana **tokens** (used or not) to the bank - crystals in your Inventory stay; put every card played this turn on your discard pile (thrown-away cards leave the game; thrown-away Wounds go back to the Wound pile).
5. **Benefits of your space:** Magical Glade (throw away one Wound from hand **or discard pile**; never heals Units); crystal mine (gain a crystal of its colour unless you already hold 3 of that colour). See `sites.md`.
6. **Combat rewards**, in any order you like:
   - **Crystals:** add to your Inventory (nothing if you already hold 3 of that colour). For a **random** crystal roll a mana die: **black → 1 Fame instead**; **gold → you choose the colour** (even at Night - Walkthrough p.15).
   - **Artifacts:** draw **that many + 1** from the Artifact deck, put **one** on the **bottom** of the Artifact deck and the rest on **top of your Deed deck** in any order.
   - **Spells / Advanced Actions:** choose from the corresponding **offer**, put on top of your Deed deck, then replenish the offer (shift down, new card on top). Advanced Actions sitting in the **Unit** offer can't be taken this way.
   - **Units:** take **any** Unit from the Unit offer, regardless of type or cost. With no free Command token you must disband a Unit or give up the reward - **unless** a Level up this turn gives you a new Command token, in which case you may process the Level up first.
7. **Level up** (below), once per Fame-track row crossed this turn.
8. **Draw cards:**
   - First you may discard any number of **non-Wound** cards from your hand (at least one if you played no card this turn - summary p.23).
   - Draw up to your **Hand limit** (right-hand number on your top Level token), raised by: on or adjacent to a keep you own (+ the number of keeps you own); on or adjacent to a conquered city where you have a Shield (+1, or +2 as its leader); **only the higher** of those two; plus the Day Tactic **Planning**.
   - Over your Hand limit already? You don't discard down - you just draw nothing.
   - Deck runs out while drawing: **stop**. Don't reshuffle the discard pile unless you hold the Night Tactic **Long Night** (which may be used mid-draw, and puts only 3 random discard-pile cards back into the deck).

### Safe space and Forced Withdrawal (Rule Book p.7, 7d; p.11, 2)

A space is **safe** if all of these hold:
- it is **accessible under normal conditions** (no special effects needed - so not a lake or mountain);
- it is **not an unconquered fortified site** (keep, mage tower, city) and **not a keep owned by an opponent**;
- it holds **no other Hero** - except on sites that allow several Heroes (**the portal**, a **conquered city**).

**Forced Withdrawal:** you must end your turn on a safe space. If you aren't on one, **backtrack along the path you moved** until you reach a safe space, taking **one Wound into your hand per space** you backtrack.

When Forced Withdrawal comes up:
- special movement let you end on inaccessible terrain or similar (Rule Book p.7, 7b-7c);
- you ended on another player's space where PvP isn't allowed: their Round Order token is face down; the End of the Round was announced; the scenario's end was triggered; cooperative game or PvP switched off; the other player is your teammate (Rule Book p.7, 8e; `team-rules.md`);
- after a **failed assault** on a fortified site, or a PvP draw, you return to the space you attacked from - that return is **not** Forced Withdrawal, but if that space isn't safe, Forced Withdrawal applies from there (Rule Book p.10, 3d; p.12).

Related: no figure stays on the **portal** at the end of a turn - if you end there, your figure is taken off the map and put back on the portal at the start of your next turn (Rule Book p.7, 8d; Walkthrough p.8). That is why several Heroes can "share" it.

### Level up (Rule Book p.11, 6; Walkthrough pp.5-6, 17)

Fame is gained immediately (e.g. as each enemy is defeated), but levels are **not** gained immediately: at the end of your turn, after rewards and before drawing, gain **one level per Fame-track row your Shield token crossed** this turn, resolving them one at a time. (Thresholds: `reference-tables.md`.)

- **Odd levels (3, 5, 7, 9) - Level-token icon:** remove your **top Level token** (revealing your new Armor and Hand limit), flip it to its shield side, and put it in your Unit area as a new **Command token** (Command limit +1). No choices.
- **Even levels (2, 4, 6, 8, 10) - Skill + Advanced Action icon:** you gain one Skill and one Advanced Action. Reveal the **top two Skill tokens** of your own Skill pile, then either:
  - **keep one** of them (the other goes to the **Common Skill offer**) **and** take **any one** Advanced Action from the Advanced Action offer; **or**
  - **take another player's Skill token from the Common Skill offer** (if there is one), put **both** your revealed Skills into the Common Skill offer, **and** take the Advanced Action in the **lowest position** of the offer. You can't use this to take back one of your own Skills you previously passed on (Walkthrough p.17).
  - Either way: the new Skill goes face up in front of you (usable from your next turn - Walkthrough p.17), the Advanced Action goes **on top of your Deed deck**, then refresh the Advanced Action offer (shift down, new card on top).
- **Level 10 is the cap.** Fame past the last row (119) continues from the first space of the track, with **no further Level ups** (Walkthrough p.17).
- Solo games: each time you gain a Skill, also reveal one of the Dummy Player's Skills into the Common Skill offer (`dummy-player.md`).
- Final scoring ignores Level ups (Walkthrough p.19).

### Reverting (Rule Book p.5; Walkthrough p.13)

Unless the group agrees otherwise (not recommended), a player may take back actions and decisions during their turn. You can't revert past the moment **new information** appeared (a tile, enemy token or card revealed), a **die was rolled**, or another player **reacted** to your action (usually in PvP). From then on, everything before it stands.

## Status

Text rules transcribed from the Rule Book and Walkthrough. Tactic-card names and effects are verified against the Tactic card scans in the TTS mod (issue #383); Night Tactics 2-6 are not in any PDF.
