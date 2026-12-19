# Apocalypse Dragon — Coral, FAQ rulings, components and index

Source: `Mage-Knight-The-Apocalypse-Dragon---Rulebook-WEB.pdf` ("Apocalypse Dragon rulebook"): table of contents p.3, components pp.4–6, Coral's Set Aside rule p.7, FAQ pp.46–47, credits p.47.

The leftover pieces of the Apocalypse Dragon rulebook that have no other home: the new Hero Coral, FAQ rulings not tied to a scenario doc, what's in the box, the new map tiles, and a section/page index so citations to the rulebook can still be followed in a personal copy once the PDF is removed from the repo. Other AD rules live in:

- `apocalypse-dragon.md` — possessed enemies, Psychic Attack/Block (pp.5–8, 47–48)
- `sites.md` — Oasis, Ziggurat, Pyramid (pp.8–9)
- `faction-reward-tokens.md` — Faction tokens (p.6)
- `quests.md` — Quests (pp.12–15, 47)
- `dragon-and-horsemen.md` — the Apocalypse Dragon, the Four Horsemen, Destroyed Sites, and their scenario logic (pp.10–11, 28–36)
- `proxy-player.md` — Proxy Player (pp.16–19)
- the scenario docs (`first-reconnaissance.md`, `for-the-council.md`, `against-the-apocalypse.md`, `against-the-horsemen.md`, `against-the-dragon.md`, `apocalypse-is-here.md`, `the-fractured-lands.md`, `solo-conquest-challenge.md`)

## Coral

### Set Aside — Quick-Witted (p.7)

Coral is played like any other Hero. One of her two unique Basic Action cards, **Quick-Witted**, has a new keyword, **Set Aside**:

- At the start of each Round, **before** shuffling your Deed deck, take this card out and set it aside — it is **not** shuffled into the deck.
- While it is set aside, **any time you would draw a card** from your Deed deck (including each card of your opening hand for the Round) you may put this card into your hand **instead** of drawing.
- If your Deed deck is **empty** while it is still set aside and you would draw, you **must** take it.
- Another effect can still shuffle it into the deck (e.g. the Night Tactic "Long Night").

Not relevant to the Dummy/Proxy Player flip procedure, which never draws hands (an AI Coral's deck is simply 16 cards — see `proxy-player.md`'s unique-card table).

### Coral FAQ (pp.46–47)

- **Tempered Steel:** playing its basic effect in your **Attack phase** gives just the Attack value — so it can e.g. pick up the Ambush bonus if you played Ambush earlier that turn. **PvP:** treat the basic effect as Block 2 in the Melee Attacks phase and then Attack 1 on your next attack, **or** Block 1 then Attack 2.
- **Coordinated Attack (Skill):** to decide whether an attack is "of a different value" and gets +1, compare its **original** value (before +1) with the original values of the attacks already played. The Skill's own Attack 1 counts, so e.g. a card played sideways for Attack 1 gets no +1. Example: against a High Dragon (Armor 9): Coordinated Attack (1) + a sideways card (1, no bonus) + Determination (2+1) + Improvisation (3+1) = 9.
- **Combat Healer (Skill):** you still may not assign damage to the same Unit twice in one combat — but a Wound the Skill prevented doesn't count as an assignment. E.g. wound Utem Swordsmen for their Block 6, prevent that Wound with the Skill, and you may still assign damage to them later in the same combat.
- **Commandeer Vessel (Skill):** a **coastline space** is a space on the **edge of the map** that extends from the coastline on the portal tile. Moving along revealed coastline spaces works like **Wings of Wind**: decide how many Move points to spend and which space you end in; you are not considered to have been in the spaces in between. Unlike Wings of Wind you may do it **several times** in one turn and explore in between, just like normal moving and exploring — so you'll usually move one coastline space at a time. The p.46 diagrams show four map shapes with their coastline spaces marked along the outer edge; they are not transcribed here. (In Against the Horsemen every map-edge space counts as coastline — `against-the-horsemen.md`.)
  - **What the p.46 diagrams show (read from the pictures, Apocalypse Dragon rulebook p.46):** four example maps of
    different shapes, each starting from the portal tile at the bottom left with the map growing away from it. Every
    space marked "C" (coastline) lies on the map's **outer edge**: the marks start on the portal tile's own coastline
    spaces and run outward along **both** long sides of the map, across revealed tiles and not-yet-revealed tile
    positions alike. Spaces inside the map, including those on the borders between two tiles, are never marked. Along
    the **far end** of the map (the edge opposite the portal) the marks stop: on at least one diagram the far-end
    spaces carry no "C" except where the side edges reach them. **Unverified - check the physical component** for the
    far-end reading (the diagrams are small); the side-edge reading is clear.
- **Improve Fate & Change Fate:** the card you discard may **not** be a Wound.

Coral's Skill list and card texts are **not** printed in the rulebook (only small pictures on p.5); they come from her Skill Description cards and her deck.

## Other FAQ rulings (p.47)

- **Scroll of Seeking (Faction token):** "inhabited site" means any village, monastery, keep, mage tower, city, oasis, or refugee camp (Lost Legion). The token's text itself is in `faction-reward-tokens.md`. (The Quests rules use the same definition — `quests.md`.)
- **The Fractured Lands:** teleporting is **not** moving, so it doesn't trigger movement-keyed effects such as Krang's Savage Harvesting. (Also recorded in `the-fractured-lands.md`.)
- The possessed-enemy, Psychic Attack and Quest FAQ entries are recorded in `apocalypse-dragon.md` and `quests.md`.

## What's in the box (pp.4–6)

| Group | Component | Count |
|---|---|---|
| Apocalypse Dragon | painted miniature of the 5-headed Apocalypse Dragon | 1 |
| | large Apocalypse Dragon tokens, one per head (War, Death, Famine, Pestilence, Control) | 5 |
| | Round Order token (the Dragon's / Horsemen's) | 1 |
| | Destroyed Site tokens | 16 |
| Four Horsemen | Horseman enemy tokens | 4 |
| | Horseman cards | 4 |
| Coral | painted miniature | 1 |
| | Round Order token | 1 |
| | Hero card | 1 |
| | Basic Action cards | 16 |
| | Skill Description cards | 2 |
| | Skill tokens | 11 |
| | Level tokens | 6 |
| | Shield tokens | 20 |
| Map | Countryside (green) tiles 15, 16, 17 | 3 |
| | non-city Core (brown) tiles \*11\*, \*12\* | 2 |
| | Site Description cards (Oasis, Ziggurat, Pyramid) | 3 |
| Enemies | possessed enemy tokens | 12 |
| Faction tokens | Faction tokens, 12 each for the Apocalypse Cult and the Council of the Void | 24 |
| | Faction token Reference cards | 2 |
| Quests | Quest cards | 30 |
| | Quest markers | 31 |
| | neutral Shield tokens | 10 |
| | Quest Score markers, one per Hero (including Heroes from earlier expansions) | 8 |
| | Quest Reminder and Scoring card | 1 |
| Campaign | Campaign book | 1 |
| | pad of Campaign sheets (competitive sheets, and cooperative/solo sheets) | 1 |
| Other | Proxy Player card | 1 |
| | Against the Apocalypse Scenario card | 1 |

Setup note (p.5): add the new Countryside and Core tiles to your existing map-tile piles.

The **Against the Apocalypse Scenario card** appears only as an illegible thumbnail on p.6; its contents (row order, restore requirements, rewards) are not in the rulebook — see `against-the-apocalypse.md`. The **Campaign book** is a separate book; only its first page is sampled on p.6 (campaigns chain scenarios along a storyline, let you keep certain cards between scenarios, can be played competitively, cooperatively or solo with slightly different scoring, and are tracked on a campaign sheet). Its contents are not in this PDF.

## New map tiles (p.5 picture)

The five new tiles are shown in one small picture, unlabelled individually. The tile numbers below assume the picture's order matches the caption's order (15, 16, 17 left to right on the top row; \*11\*, \*12\* left to right below). Each tile is a centre space plus six surrounding ones. **Unverified - check the physical component** (tile numbers, and every site/terrain reading below).

| Tile | Centre | Top-left | Top-right | Right | Bottom-right | Bottom-left | Left |
|---|---|---|---|---|---|---|---|
| 15 (Countryside) | desert, oasis | hills | hills, mage tower | plains | desert | desert, marauding orcs | wasteland, crystal mine (red and green crystals pictured) |
| 16 (Countryside) | mountain | plains, village | lake | hills, ziggurat | plains, marauding orcs | forest | forest, magical glade |
| 17 (Countryside) | hills, crystal mine (blue and white crystals pictured) | lake | swamp | plains, keep | wasteland | desert, ziggurat | desert, oasis |
| \*11\* (Core non-city) | lake | forest | wasteland, pyramid | desert | wasteland | plains, village | swamp, an adventure site (a bone/skull-ring icon — not identified) |
| \*12\* (Core non-city) | wasteland, draconum | hills | desert, oasis | desert, pyramid | mountain | forest | swamp, monastery |

Cross-checks: the two ziggurat tiles are Countryside and the two pyramid tiles are Core, matching Against the Apocalypse's setup and `solo-conquest-challenge.md`'s Coral row (the Ziggurat tiles are 16 and 17). The tile shown in the p.14 "Child Seer" quest example has the same layout as \*12\* above.

## Table of contents (p.3)

Section titles with their printed page numbers (PDF page = printed page).

| Section | Page |
|---|---|
| Expansion Overview | 2 |
| The Apocalypse Dragon (components) | 4 |
| The Four Horsemen (components) | 4 |
| Coral – New Playable Hero | 5 |
| New Map Tiles | 5 |
| New Enemy Tokens | 5 |
| Faction Tokens | 6 |
| Campaign | 6 |
| Quest Cards | 6 |
| **New Rules** | 7 |
| Coral | 7 |
| Possessed Enemy Tokens | 7 |
| New Map Features | 8 |
| The Apocalypse Dragon | 10 |
| Destroyed Sites | 11 |
| The Four Horsemen | 11 |
| Quests | 12 |
| Gaining A Random Mana Crystal | 15 |
| **Proxy Player** | 16 |
| At The Start Of The Game | 16 |
| When Picking Tactics | 16 |
| Mana Dice and Units | 16 |
| The Proxy Player's Turn | 16 |
| **Rules From Expansions** | 20 |
| Rules From: The Lost Legion Expansion | 20 |
| Rules From: Shades Of Tezla Expansion | 20 |
| Starting At A Higher Level During A Campaign | 21 |
| **Scenario Book** | 22 |
| Scenario List | 22 |
| First Reconnaissance, Cooperative | 22 |
| First Reconnaissance, Solo | 23 |
| Solo Blitz | 24 |
| For the Council, Overview / Competitive | 24 |
| For the Council, Cooperative / Solo | 25 |
| Against the Apocalypse, Overview / Competitive | 26 |
| Against the Apocalypse, Cooperative | 27 |
| Against the Apocalypse, Solo | 28 |
| Against the Horsemen, Overview | 28 |
| Against the Horsemen, Competitive / Cooperative / Solo | 30 |
| Against the Dragon, Overview | 31 |
| Against the Dragon, Competitive / Cooperative | 33 |
| Against the Dragon, Solo | 34 |
| Apocalypse is Here, Overview | 34 |
| Apocalypse is Here, Competitive | 36 |
| Apocalypse is Here, Cooperative | 37 |
| Apocalypse is Here, Solo | 38 |
| The Council versus the Apocalypse, Competitive | 38 |
| The Fractured Lands, Overview / Competitive / Cooperative | 40 |
| The Fractured Lands, Solo | 41 |
| Solo Conquest Challenge | 41 |
| **Variant Rules** | 43 |
| Greatest Quester | 43 |
| The Apocalypse Dragon In Place Of A City | 43 |
| Apocalypse Dragon: Randomized Levels of Heads | 43 |
| Mage Knight In A City | 43 |
| Order of Choosing Tactic Cards (Competitive) | 44 |
| Multiple Dummy Players (Cooperative or Solo) | 45 |
| Alternatives When Gaining A Random Mana Crystal | 45 |
| **FAQ** | 46 |
| Coral | 46 |
| Scenario: The Fractured Lands | 47 |
| Credits | 47 |
| **Quick Reference** | 48 |

The printed table of contents gives p.44 for "Order of Choosing Tactic Cards (Competitive)", but the section actually
starts on **p.45** (p.44 is all Mage Knight In A City). Citations in these docs use the actual page.

## Setting and story (flavour, pp.2, 4–6)

No rules content; kept so the expansion's background survives without the PDF.

- **The Dragon (pp.2, 4):** in the Age of Mists, more than a thousand years before Tezla, the Apocalypse
  Cult and the four-armed, mind-controlling Shyft stole an egg from the Draconum and hatched the
  five-headed Apocalypse Dragon. Four heroes, later called the Dragonslayers, defeated it, but an egg
  survived. Centuries later the egg fell back into the Cult's hands; the Four Horsemen now ride the land
  performing a ritual to empower the reborn Dragon.
- **Coral (p.5):** a Xandressan sailor and treasure hunter from the Atlantean Empire, daughter of Dagon
  (who defected to the Apocalypse Cult) and younger sister of Pearl (lost fighting the Cult in the North
  after "the breaking"). She joins the Council of the Void to fight the Cult.
- **New tiles (p.5):** the Cult lives in harsh terrain, hiding in ziggurats and pyramids; an oasis can
  offer respite.
- **Possessed enemies (p.5):** creatures taken over by spirits, relics or spells, serving another power
  that may grant them new abilities.
- **Faction tokens / Quests / Campaign (p.6):** faction tokens are minor one-use magical items taken from
  their guardians; quests are requests from locals in need; a campaign follows the Council of the Void
  waking the Mage Knights from their pocket dimension for a day of action.

## Credits (p.47)

- Original game design: Vlaada Chvátil
- Expansion game design: Phil Pettifer
- Artist: Gong Studios
- Graphic design: Daniel Solis, Richard Dadisman
- Playtesters: Lior Kiperman, Mikkel Oberg Will, Pawel Bulacz, Paul Snuggs
- © 2025 WizKids/NECA, LLC (Hillside, NJ; wizkids.com). WizKids and related marks and logos are trademarks of WizKids.
