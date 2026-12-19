# Base game reference tables

Sources:
- `Mage-Knight-Board-Game-Ultimate-Edition-Rule-Book-September-2018.pdf` (abbreviated **Rule Book**): setup diagram p.2, "Game Setup" p.3, "Basic Game Concepts" pp.4-5, "Movement" p.7, "Interacting with Locals" p.8, "Combat Outcomes" p.10, "End of the Turn" and "Wounds and Healing" p.11, credits p.22.
- `Mage-Knight-Board-Game-Ultimate-Edition-Walkthrough.pdf` (abbreviated **Walkthrough**): components pp.2, 4-5; Fame/Reputation and Day/Night boards and mana p.6; movement p.8; interaction and Units p.9; Healing p.12; mage tower p.14; monastery, monster den p.15; ruins p.16; Level ups and Skills p.17; Night rules p.18.

Numbers read from a **picture** rather than from text are marked as such. Scenario docs override any of this.

## Fame track and levels

The Fame track has **10 rows, one per level**. Crossing the end of a row = gaining the next level (resolved at the end of your turn - `round-and-turn-structure.md`, "Level up"). Text anchors: "to reach level 2 you need at least 3 Fame; level 3 needs 8" (Walkthrough p.6). The full row ranges below were read off the Fame track picture (Walkthrough p.6, also Rule Book p.2) at high zoom; every row's length is two more than the previous one, which cross-checks the reading.

| Level | Fame range (row) | Row length | Gained on reaching this level |
|---|---|---|---|
| 1 | 0-2 | 3 | (start) |
| 2 | 3-7 | 5 | Skill + Advanced Action |
| 3 | 8-14 | 7 | Level token flip: new Command token + new Armor/Hand limit |
| 4 | 15-23 | 9 | Skill + Advanced Action |
| 5 | 24-34 | 11 | Level token flip |
| 6 | 35-47 | 13 | Skill + Advanced Action |
| 7 | 48-62 | 15 | Level token flip |
| 8 | 63-79 | 17 | Skill + Advanced Action |
| 9 | 80-98 | 19 | Level token flip |
| 10 | 99-119 | 21 | Skill + Advanced Action |

- Each row starts with an icon showing its reward type: the **Level-token** icon on odd rows (the first row's icon is the same, though level 1 grants nothing), the **Skill + Advanced Action** icon on even rows (Walkthrough p.6; Rule Book p.11, 6).
- **Cap:** level 10. Fame beyond **119** wraps to the first space of the track, with no more Level ups (Walkthrough p.17). Negative Fame (Auctioning the Heroes variant) is counted back from 119 (`base-variants.md`).
- Final scoring ignores Level ups (Walkthrough p.19).

The per-row ranges were first read from a picture (the text confirms only the 3 and 8 thresholds); they and the row icons are verified against the Fame/Reputation board scan in the TTS mod (issue #383).

## Level tokens: Armor, Hand limit, Command

Each Hero has **six** octagonal Level tokens (Rule Book p.3; Walkthrough p.5): five marked **1-2, 3-4, 5-6, 7-8, 9-10**, stacked face up with 1-2 on top, plus one **blank** token that starts shield-side up in the Unit area as the first **Command token**. The top token of the stack shows the Hero's **Armor** (left number) and **Hand limit** (right number).

| Token (levels) | Armor | Hand limit | Source |
|---|---|---|---|
| 1-2 | **2** | **5** | Rule Book p.3, Walkthrough p.5 (text) |
| 3-4 | **3** | **5** | Walkthrough p.5 picture (text only says "a higher Armor") |
| 5-6 | 3 (see below) | **6** | Walkthrough p.5 text: "Once you advance to level 5, your Hand limit increases to 6" |
| 7-8 | 4 (see below) | 6 (see below) | - |
| 9-10 | 4 (see below) | 7 (see below) | - |

- Each odd-level Level up removes the top token (so only Armor **or** Hand limit increases per step - Walkthrough p.17), flips it, and adds it as a Command token. **Command tokens: 1 at start, +1 at levels 3, 5, 7, 9 → at most 5.** The 9-10 token is never flipped.
- The 5-6, 7-8 and 9-10 values marked "see below" come from the TTS mod's per-Hero Level ("Command") tokens: 5-6 = Armor 3 / Hand 6, 7-8 = 4 / 6, 9-10 = 4 / 7, identical for Arythea and Tovak (the two checked), and they agree with the 1-2 and 3-4 rows above and the one-stat-per-step rule. Those mod tokens are **redrawn by the mod author, not scans** of the cardboard (the set even adds a non-official 11-12 token), so treat them as weaker evidence than the scans used elsewhere: **Unverified - check the physical component** for the 5-6, 7-8 and 9-10 values.

## Terrain move costs (Day/Night board)

Read from the Day/Night board picture (Walkthrough p.6 at high zoom; Rule Book p.2, where a caption hides the desert value). The text confirms which terrains change: forest is harder and desert easier at Night (Rule Book p.7; Walkthrough p.18), and a city always costs 2 (Rule Book p.7).

| Terrain | Day | Night |
|---|---|---|
| Plains | 2 | 2 |
| Hills | 3 | 3 |
| Forest | 3 | **5** |
| Wasteland | 4 | 4 |
| Desert | 5 | **3** |
| Swamp | 5 | 5 |
| City (any terrain) | 2 | 2 |
| Lake | X (inaccessible) | X |
| Mountain | X (inaccessible) | X |

- You pay the cost of the space you **enter**; the space you leave doesn't matter (Walkthrough p.8).
- **Exploring** a new tile costs **2 Move** (Rule Book p.7).
- Cost-reducing effects stack in any order; a cost can go down to 0 but never below (Rule Book p.7, 7a).
- The terrain-to-number mapping was read from the board art and is verified against the Move Costs card scan in the TTS mod, which names each terrain in text (issue #383): Plains 2, Hills 3, Forest 3 / Night 5, Wasteland 4, Desert 5 / Night 3, Swamp 5, City 2, Lake and Mountain X, Exploring 2.

## Mana

### Colours (Rule Book p.5; Walkthrough p.6, p.18)

| Colour | Kind | Crystal? | Day | Night |
|---|---|---|---|---|
| Red, Blue, Green, White | basic | yes | usable | usable |
| Gold | special | **never** | usable as **any basic colour** (counts exactly as that colour) | **never usable**, even from non-Source sources |
| Black | special | **never** | **never usable** | usable to power effects - notably a Spell's **strong** effect (Spell colour + 1 black); **not** a wildcard |

- **Pure mana** = a die or a mana token in your play area; it must be used this turn or it's lost. **Crystals** = tokens in your Inventory; turn one into pure mana at any moment of your turn. Pure mana never becomes a crystal unless an effect says so.
- **Crystal limit: 3 per basic colour** (12 total). Gaining a 4th via a "gain a crystal" effect gives a mana **token** in your play area instead (Rule Book p.5); from a **mine** or a **crystal reward** you get nothing (Rule Book p.11).
- Dungeons and tombs use Night mana rules even by Day (Walkthrough p.15; `sites.md`).
- Each basic colour belongs to an element (Walkthrough p.6): **red** = fire (flames, destruction, rage), **blue** = water (frost, magic, crystals), **green** = earth (nature, protection, healing), **white** = wind (spirit, speed, mind). Gold is the sun, black is darkness. This is why red cards are stopped by Fire resistance and blue cards by Ice resistance (`enemy-abilities.md`, "Resistances").

### The Source (Rule Book pp.3-5; Walkthrough p.6)

- **Number of dice = actual players + 2** (a Dummy Player doesn't count). Unused dice stay by the bank for "roll a die" effects.
- At least **half** the dice must show a basic colour after any full reroll (setup, every new Round); otherwise reroll **all black and gold dice together** until true.
- **One die per turn** from the Source, taken at the moment you use it (no taking a die and not using it). Effects that tell you to take a die don't count toward that one.
- Used dice are **rerolled and returned** at the end of your turn.
- **Depleted dice:** black by Day, gold by Night - unusable, placed on the dark part of the Source. A die rerolled to the depleted colour stays depleted for the rest of the Round, so the Source can run dry late in a Day.

### Gaining mana and cards (Rule Book p.5)

- "Gain a mana token" → token in your play area. "Gain a crystal" → token in your Inventory (or play area if already at 3).
- A Deed card gained during or after your turn goes **on top of your Deed deck** unless stated otherwise.
- Taking a card from the **Spell** or **Advanced Action** offer: replenish at once (shift down, new card on top). Taking from the **Unit** offer (a Unit or a monastery Advanced Action): **not** replenished until the next Round.
- Artifacts and combat rewards are gained at the end of the turn.

## Reputation (interaction basics)

The layout of the Reputation track (its spaces and printed modifiers) is defined in `docs/context-scoring.md` ("Reputation Track Space") - not repeated here.

- When you **start** an interaction, add the **modifier printed on your Reputation space** to your Influence (negative modifiers subtract). Later Reputation changes that turn don't change it. It is applied **once per turn**, however many things you buy (Rule Book p.8; Walkthrough p.9).
- On the **X** space you **cannot interact at all** (Rule Book p.8).
- Common Reputation changes in the base game:

  | Event | Reputation | Source |
  |---|---|---|
  | Assault a fortified site (keep, mage tower, city - including another player's keep), win or lose | -1 | Rule Book p.8 |
  | Attempt to burn a monastery | -3 | Rule Book p.8 |
  | Plunder a village | -1 | Walkthrough p.9; `sites.md` |
  | Defeat a rampaging **orc marauder** | +1 | Rule Book p.10 |
  | Defeat a rampaging **draconum** | +2 | Rule Book p.10 |
  | Orcs / draconum met elsewhere (e.g. in ruins) | 0 | Rule Book p.10; Walkthrough p.16 |
  | Enter an adventure site | 0 | Walkthrough p.15 |

## Interaction (Rule Book p.8; Walkthrough pp.9, 14-15)

- Places: **villages, monasteries, keeps you own, conquered mage towers, conquered cities** (any player may use a conquered tower or city). Interaction is your action for the turn.
- Generate Influence with Influence cards, Skills, Units, or any non-Wound card sideways (Influence 1). Special and healing effects may also be played.
- **Prices:**

  | Purchase | Where | Cost |
  |---|---|---|
  | Recruit a Unit | a site whose icon matches one of the Unit's recruit icons | the Unit's printed cost (upper-left) |
  | 1 Healing point | village | 3 Influence |
  | 1 Healing point | monastery | 2 Influence |
  | Learn an Advanced Action (from the **Unit** offer) | monastery | 6 Influence |
  | Learn a Spell (from the Spell offer) | mage tower (and the Blue city) | 7 Influence + 1 mana of the Spell's colour |
  | City purchases | each city | see `cities.md` |

- Buy any number of things in one interaction; Reputation and city-Shield bonuses apply once.
- A newly recruited Unit can be used at once, but its own Influence ability can't pay for itself.
- With no free Command token you must **disband** a Unit (remove it from the game) to recruit; the new Unit is Ready and unwounded either way.
- You can't recruit at a keep the same turn you conquer it (the assault was your action - Walkthrough p.14).
- As with Move points, you may **alternate** playing Influence and spending it during one interaction; the Reputation modifier still counts only once (Walkthrough p.9).
- Every inhabited site's Site Description card shows that site's **recruit icon** in its upper-right corner; a Unit can be recruited there only if that icon is among the Unit's own recruit icons. With no matching Unit in the offer, nobody can recruit there (Walkthrough p.9).

## Units (Rule Book p.5; Walkthrough p.9)

- Two decks: **Regular** (silver back) and **Elite** (gold back); the back makes no difference once in play. Units sit in your Unit area, never in your deck or hand.
- One **Command token** per Unit; never more Units than Command tokens.
- States: **Ready** (Command token above the card), **Spent** (token on the card - until the end of the Round), **Wounded** (a Wound card across it). Recruits arrive Ready and unwounded.
- **Activate** a Ready, unwounded Unit: put its token on it and use **one** of its abilities (paying any mana shown in front of that ability). Effects can only boost an ability the Unit actually has.
- Card anatomy: Influence cost upper-left, **level** (Roman numeral) upper-right - its healing cost and its value for Greatest Leader -, recruit-site icons, Armor, abilities (horizontal lines mean "or").
- **Banners** (Artifacts): assign to a Unit any time on your turn (one per Unit; a new one replaces and discards the old). The Unit gets the basic effect; the strong effect is unavailable while attached. Destroyed/disbanded Unit → Banner to your discard pile. At Round end, keep it on the Unit or shuffle it into your deck.
- Spent Units aren't readied at end of turn; all Units ready at the start of each Round (Wounded ones stay Wounded).
- Unit abilities that **give mana or crystals** are special effects, so they can be activated at any point of your turn (Walkthrough p.9).
- Each Unit can be activated **once per Round**. Some advanced cards **ready** a Spent Unit early, but never during combat to let the same Unit act twice in one fight (Walkthrough p.10).
- A Spent Unit may still be disbanded to make room for a recruit; the newcomer arrives Ready either way (Walkthrough p.10).
- Some Banner abilities are usable **once per Round**: flip the Banner face down when used; it flips back up at the start of the next Round (Walkthrough pp.15, 18).

## Skills (Rule Book pp.3, 5; Walkthrough pp.5, 17)

- **11 Skill tokens per Hero**, two of them **interactive**: one **cooperative** (used only in cooperative and solo games) and one **competitive** (only in competitive games). Remove the one not needed at setup - or, if drawn, discard it and draw a replacement - leaving 10 in a face-down pile. Each Hero has **two two-sided Skill Description cards**, 10 Skills per side: the side showing the competitive Skill for competitive games, the cooperative one for cooperative/solo games.
- Gained at **even levels** (see Level up). Skills of other Heroes taken from the Common Skill offer work exactly like your own.
- Three kinds, by icon:
  - **Once per Round** (flip arrow): use on your turn, then flip face down until the next Round. Exception: **Motivation** may also be used on other players' turns (not after your last turn of the Round).
  - **Interactive** (once per Round, lasts until your next turn): announce it and put it in the middle of the table; it affects other players. At the start of your next turn (or at Round end if sooner) take it back face down; it flips up next Round.
  - **No icon:** once per turn.
- No Skill can be used more than once per turn.
- **Cooperative interactive Skills:** always started by their owner, who takes any benefit on their own turn. Cooperative games: **another** player may use the secondary effect (some trigger automatically, e.g. on the first mana of a colour or the first combat), and it's wasted if unused before the owner's next turn or the End of the Round. **Solo games:** the owner may use the secondary effect on their **next turn only**; it's wasted if unused then or if played on the last turn of the Round.
- Interactive Skills expire by **normal turn order** - when it's your turn, even if your Round Order token is face down, and not earlier if you take a turn in advance (PvP). With two consecutive turns (**The Right Moment** Tactic, **Time Bending** Spell) they expire between the two turns.
- A used **once-per-turn** Skill (no icon) is put in your Play area to show it's been used, stacked with the cards or Units it adds to (e.g. a Move Skill on your Move column, a mana-changing Skill on the mana it changes); it returns at the end of the turn. Skills never need to be drawn - they're always available (Walkthrough p.17).

## Deed cards (Rule Book p.4; Walkthrough p.4)

- Types (identical backs): **Basic Actions** (16 per Hero; each Hero's set is the same except two Hero-specific cards), **Advanced Actions**, **Spells**, **Artifacts**, **Wounds**. "Action" = Basic or Advanced. "A card" / "any card" never includes a Wound unless stated.
- **Action**: basic effect, or pay 1 mana of its colour for the strong effect. A card's colour = the colour of its strong-effect cost.
- **Spell**: 1 mana of its colour for the basic effect; at **Night**, its colour + **1 black** for the strong effect. Its colour = the basic-effect colour.
- **Artifact**: basic effect, or **throw it away** for the strong effect.
- **Wound**: can't be played at all.
- Any non-Wound card may be played **sideways** for **Move 1, Influence 1, Attack 1 or Block 1** - never Ranged/Siege, never elemental, never powered by mana, never for Healing.
- **Discard** = to your discard pile (never a Wound unless the effect allows). **Throw away** = remove from the game (a thrown-away Wound goes back to the Wound pile).
- **Telling the types apart** (Walkthrough p.4): Basic Actions carry their Hero's Shield symbol in the top-right corner, and each Hero's two unique Basic Actions show that Hero's portrait; Advanced Actions have a **golden frame** around the text and **no** corner icon; Spells have a **violet** frame and two named halves (top = basic, bottom = the strong, Night-only effect); Artifacts have a **gold** frame and text box, the darker lower part being the one-time strong effect; Wounds all share one dark red face and lie in a face-up pile.
- **Action card anatomy** (Walkthrough p.7): card-type icon top left, name, Hero symbol top right, picture, basic effect, a coloured gem (the strong-effect cost, which also tints the whole card and is "the card's colour"), strong effect. The **type icon** says when the card is normally played: **Move** during movement, **Influence** when interacting, **Combat** in combat, **Special** at any time, **Healing** at any time except in combat (`round-and-turn-structure.md`, "Regular turn or Rest").
- Most cards stack: play several with the same kind of effect in one overlapping column and add them up (Walkthrough p.7). Generating more points than you spend is allowed; the surplus is simply lost (Walkthrough p.8).

### Cards legible in the Walkthrough pictures

The PDFs never list the card decks. These are the only card texts that can be read off the Walkthrough's example pictures (Walkthrough pp.4, 8, 12, 15). Everything here is read from small pictures, sometimes partly covered by other cards: **Unverified - check the physical component.** Colours come from the card frame/gem.

| Card | Type, colour | Basic effect | Strong effect | Picture |
|---|---|---|---|---|
| Stamina | Basic Action, blue | Move 2 | Move 4 | p.8 |
| March | Basic Action, green | Move 2 | Move 4 | pp.8, 12 |
| Swiftness | Basic Action, white | Move 2 | Ranged Attack 3 | pp.4, 12 |
| Rage | Basic Action, red | Attack or Block 2 | Attack 4 | p.12 |
| Determination | Basic Action, blue | Attack or Block 2 | Block 5 | p.12 |
| Improvisation | Basic Action, red | Discard another card: Move 3, Influence 3, Attack 3 or Block 3 | Discard another card: Move 5, Influence 5, Attack 5 or Block 5 | p.8 |
| Concentration | Basic Action, green | Gain a blue, white or red mana token | Play another Action card with it and get that card's strong effect free; if that effect gives Move, Influence, Block or any Attack, add 2 (partly covered in the picture; the p.8 text confirms "Stamina with a bonus, Move 6") | pp.8, 12 |
| Mana Draw | Basic Action, white | You may use one extra mana die from the Source this turn | Take a die from the Source, set it to any colour except gold, gain two mana tokens of that colour; the die is not rerolled when returned (partly covered; the p.8 text confirms "gain 2 green mana") | p.8 |
| Fire Bolt | Advanced Action, red | Gain a red crystal | Ranged Fire Attack 3 | p.4 |
| Snowstorm / Blizzard | Spell, blue | Snowstorm: Ranged Ice Attack 5 | Blizzard: take a Wound; Siege Ice Attack 8 | p.4 |
| Golden Grail | Artifact | Heal 2; Fame +1 per Healing point from this card spent this turn | (throw away) Heal 6; draw a card each time you heal a Wound from your hand this turn | p.4 |
| Endless Bag of Gold | Artifact | Influence 4, Fame +2 | (throw away) Influence 9, Fame +3 | p.15 |
| Banner of Glory | Artifact (Banner) | Assign to a Unit: it gets Armor +1 and +1 to any attack or block it makes; Fame +1 whenever it attacks or blocks | (throw away) your Units get Armor +1 and +1 to attacks and blocks this turn; Fame +1 per Unit that attacks or blocks this turn | p.15 |

Unit card legible in the pictures (Walkthrough pp.9, 12): **Peasants** - cost 4 Influence, level I, village recruit icon, Armor 3; abilities Attack or Block 2 / Influence 2 / Move 2. **Unverified - check the physical component.**

## Effects, composite effects and costs (Rule Book pp.4-5)

- **Stacking:** cards giving the same kind of effect - even different card types - can be played together and their values added (put them in one column) (p.4, Deed cards 4).
- **Effects with a cost:** if an effect tells you to pay extra mana, **discard** a card or **throw away** a card, you can't play it unless you can pay that. Wounds never count as payment unless the effect says so: "any card" means any non-Wound card in your hand (p.4, Deed cards 6).
- **Shorthand effects** such as Move X or Heal X are defined in the rules. Effects that change a value or a rule take effect at once and last **until the end of the current turn** unless the card says otherwise (p.5, Effects 1). (Against a player they last for the whole combat - `player-vs-player.md`.)
- **Who provides effects:** Deed cards, Units, Skill tokens and some Tactic cards (p.5, Effects 1).
- **Composite effects** (p.5) - cards such as *Concentration* or *Magic Talent* that let you use the effect of another card or token as part of their own (*Maximal Effect* even several times):
  - The whole thing counts as **one** effect. Example from the book: *Maximal Effect* used with *Determination* can't split the resulting Block between different enemy attacks.
  - All limits of the copied effects still apply. For resistances, each copied effect keeps its **colour**, even though no mana of that colour was paid (so e.g. a red effect copied this way is still ignored by a Fire-resistant enemy - see `enemy-abilities.md`).
  - Special case: the *Time Bending* Spell must be **set aside** after it is played. If another card (e.g. *Magic Talent*) is used to play Time Bending's effect, **that card** is set aside instead.

## Wounds and healing (Rule Book p.11; Walkthrough p.12)

- Hero damage puts **Wound cards into your hand**; they clog your Hand limit, can't be played sideways, can't be discarded normally, and aren't discarded at end of turn. Resting moves them to the discard pile (they come back next Round); Wounds in hand at Round end are shuffled into the new deck.
- **Wounded Units** (Wound card across them) can't be activated or be assigned damage; they keep their Ready/Spent state and ready at Round end as usual.
- **Healing points** (Heal X; or bought at a village 3 / monastery 2 Influence): **1 point** throws away one Wound **from your hand** (not discard pile or deck); healing a Wounded Unit costs **points equal to its level** and removes one Wound (a poisoned Unit has two). Heal any time on your turn **except during combat**; unspent healing vanishes when combat starts. Healing points can't come from sideways cards.
- **Knock-out:** if the Wounds added to your hand during **one combat** reach your **unmodified** Hand limit, immediately discard all non-Wound cards from your hand (Wounds already in hand before the combat don't count; self-inflicted Wounds during combat do). Units can keep fighting.
- Enemy abilities that change damage (Poison, Paralyze, Brutal...) are defined in `enemy-abilities.md`.

## Base game components

From Rule Book pp.2-3 and Walkthrough pp.2, 4-6 (counts as printed in the text):

| Component | Count / notes |
|---|---|
| Heroes | 4, each with figure, Hero card (Inventory), Round Order token, 6 Level tokens, Shield tokens, 11 Skill tokens, 2 two-sided Skill Description cards, 16 Basic Action cards |
| Starting tile | 1, two-sided (A / B) |
| Countryside tiles (green back) | 11 |
| Core tiles (brown back) | 8 = 4 city + 4 non-city |
| Advanced Action cards | 28, numbered 65-92 (First Reconnaissance uses only 65-80) |
| Spell cards | not counted in the text; the four interactive ones are #109-112 (`base-variants.md`) |
| Artifact cards | not counted in the text; no offer - always drawn from the deck |
| Wound cards | a pile of identical cards |
| Unit cards | Regular (silver) and Elite (gold) decks; counts not in the text |
| Tactic cards | a Day set and a Night set (`round-and-turn-structure.md`) |
| Site Description cards | 14 |
| City cards / City figures | 4 / 4 (White, Blue, Red, Green) |
| Achievement Scoring card | 1 (the other side has city scoring) |
| Enemy and ruin tokens | sorted by back into **7 face-down piles**: 6 enemy colours + ruins (`enemy-tokens.md`) |
| Mana tokens | **15** of each basic colour, **4** gold, **4** black |
| Mana dice | **8** |
| Boards | Fame and Reputation board; Day/Night board (move costs + Source) |
| Shield tokens | per Hero; supply treated as unlimited (use substitutes if you run out) |

## Table layout and player area (Walkthrough pp.3, 5)

The Walkthrough's setup photo (p.3, the First Reconnaissance setup; the Rule Book p.2 diagram is the full-game version) lays the shared components out like this, described in words from the picture:

- **Top row, left to right:** Advanced Action deck; the **seven enemy and ruin token piles** in a row (each with a discard space above it); Spell deck; Wound pile; Artifact deck.
- **Middle:** the **Fame and Reputation board** in the centre. Under the Advanced Action deck, a vertical column of three spaces for the **Advanced Action offer**; under the Spell deck, a column of three for the **Spell offer** (in both, new cards enter at the top and older ones shift down). Far left: space for the **Common Skill offer**. Far right: the **Tile deck**, and below it the **Site Description and Scoring cards**.
- **Below the board:** the **Regular Unit deck** at the left; the **Round Order tokens** in a column just left of the **Day/Night board** (Move costs on its left, the Source on its right, the depleted-dice area in its top-right corner); the face-down **Night Tactic** pile beside the board.
- **Unit offer row:** one space per Unit card (players + 2), then, at its right end, space for Advanced Action cards put there by monasteries.
- **Bottom:** spare mana dice and the bank of mana tokens at the left; the **map** (starting tile plus the tiles revealed at setup) in the centre, with room to grow; the displayed **Day Tactic** cards at the right.

**Player area** (Walkthrough p.5 photo and its note):

- The **Hero card** (with the Level-token stack on it; its Inventory holds crystals) top left; the face-down **Deed deck** below it; the face-down pile of unused **Skill tokens** at the far left.
- The **Play area** - where cards and effects are played this turn - across the middle-top; gained **Skill tokens** go in a space to its right.
- The **Unit area** below the Play area: one slot per Command token, with the Command token above each recruited Unit.
- The **discard pile** (face up) at the far **right**, deliberately far from the Deed deck so the two never mix.
- Shield tokens, the Hero figure and the Skill Description card nearby; the hand is held, not on the table.

## Credits (Rule Book p.22)

*Mage Knight Ultimate Edition* - a game by **Vlaada Chvátil**.
- Original game design: Vlaada Chvátil.
- Development team: Vlaada Chvátil, David Korejtko, Filip Murmak, Phil Pettifer, Paul Grogan.
- Illustrations: J. Lonnee, Milan Vavroň, Octographics.net.
- Graphic design: Chris Raimo, Filip Murmak, Scott Hartman.
- Rulebook editing: Gaming Rules! - Paul Grogan and Phil Pettifer.
- Publisher: WizKids/NECA, LLC (© 2018 WizKids/NECA, LLC; WizKids and related marks and logos are trademarks of WizKids).
- Playtesting: Filip, David, Hanka, Miloš, Aneken, Vítek, Kreten, Fanda, Michal, Flygon, Paul, Falco, Glee, Rumun, Monča, Ese, Yuyka, Jéňa, Bianco, Jirka Bauma, and many others from the Czech Republic, the US and the UK.
- Special thanks (as printed): Filip Murmak; David Korejtko (playtesting and balancing); Paul Grogan, Philip Pettifer and friends (rules proofreading and language corrections); Bryan Kinsella and Wilson Price of WizKids; WizKids and Czech Games Edition (support with playtesting).
- Publisher address as printed: WizKids/NECA, LLC, 603 Sweetland Ave., Hillside, NJ 07205, USA - www.wizkids.com.

## Status

Text-sourced values are cited per section. Picture-sourced Fame row ranges and terrain costs are verified against component scans in the TTS mod (issue #383). Level token stats for levels 5-10 (except the level-5 Hand limit) are not in any PDF; the values given come from the mod's redrawn tokens and stay marked unverified.
