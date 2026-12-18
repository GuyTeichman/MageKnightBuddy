# Map shapes, tile deck and tile placement

Sources:
- `Mage-Knight-Board-Game-Ultimate-Edition-Rule-Book-September-2018.pdf` (abbreviated **Rule Book** below): "Game Setup for the Full Game" p.3 (tile deck, starting tile), the setup diagram p.2, "Movement" p.7 paragraph 5 (exploring and placement limits), "General Principles - Map Shape" p.14 (the four named shapes and their diagrams), "Variants - Map Variability" p.16.
- `Mage-Knight-Board-Game-Ultimate-Edition-Walkthrough.pdf` (abbreviated **Walkthrough**): pp.2-3 (components, initial position, coastline), p.8 (exploring), p.9 (exploring examples).

Every scenario doc in this folder lists a **Map Shape** (Wedge / Fully Open / Open limited to 4 or 3 columns) and a tile count per type, but relies on the conventions below for what those words mean. This doc is that shared reference.

## Map tiles (components)

- Every map tile is a cluster of **seven hexagonal spaces** (a centre hex plus its six neighbours). Tiles are separated by their back (Walkthrough p.2):
  - **Starting tile** - two-sided. Each side shows the magic portal and a **coastline**; the coastline differs per side and is what defines the map's shape. Sea spaces can't be occupied. The sides are marked with a small **A** or **B** in a lower corner.
  - **Countryside tiles** (green back) - **11** tiles, numbered.
  - **Core tiles** (brown back) - **8** tiles: **4 city tiles** (a city in the centre space) and **4 non-city tiles**. All share the same back, so whether a Core tile is a city tile is checked from its face (the City icon in the middle).
- The Ultimate Edition expansions add more tiles of both kinds; their own docs cover that.

## Building the tile deck (Rule Book p.3)

The scenario says how many tiles of each type to use (Countryside / Core city / Core non-city).

1. **Countryside (green):** pick the required number **at random**.
2. **Core (brown):** split all Core tiles into city and non-city tiles, then randomly pick the required number of **non-city** tiles and, separately, the required number of **city** tiles.
3. Shuffle the chosen Core tiles together. Shuffle the chosen Countryside tiles and **put them on top** of the Core tiles. That single face-down stack is the **Tile deck**.

Consequence: every Countryside tile is explored before any Core tile, and where the city tiles fall among the Core tiles is random.

All other tiles go back in the box (but see "When the Tile deck runs out" below - they're the reserve).

**Exception - First Reconnaissance** (Walkthrough p.2; summarised in `first-reconnaissance.md`): Countryside tiles are sorted by their printed number with tile 1 on top instead of shuffled (2 players: remove the bottom 3; 3 players: remove the bottom 2; 4 players: use all 11).

## Starting tile and the tiles revealed at setup (Rule Book p.3, p.14)

- The scenario says whether the starting tile goes **A side** or **B side** up. The shape names imply the side: **Wedge = side A**; **Fully Open** and **Open limited to 4 / 3 columns = side B**.
- Reveal tiles from the **top of the scenario's Tile deck** (they are not extra tiles - Rule Book p.14 note) and place them as in the diagrams below: **two** tiles with side A, **three** tiles with side B.
- Tiles are always **oriented the same way as the starting tile** (the number printed in one of a tile's corners points the same way as the letter on the starting tile). Nobody chooses a tile's orientation (Rule Book p.7, 5d; Walkthrough p.3).
- Six corners of each tile carry a half-symbol (a circle or a star); correctly placed tiles join these into complete circles or stars with their neighbours (Walkthrough p.3). This is how you check that a tile is in one of the legal **fixed positions** (Rule Book p.7, 5a).
- For every site on a tile revealed at setup, follow the site's "when revealed" text (Rule Book p.3) - see `sites.md`.

## The coastline

The coastline printed on the starting tile is imagined to continue **indefinitely along both sides**, forming the edge of the map. **No tile may ever be placed behind the coastline** (Walkthrough p.3; Rule Book p.7, 5a). A space whose only unexplored neighbours lie behind the coastline can't be used to explore (Walkthrough p.9). The open shapes additionally say where the coastline "breaks" to run straight (see below).

## Exploring: revealing a new tile during play (Rule Book p.7, paragraph 5)

- Only during the **Movement** phase of a Regular turn (never while Resting, never after the turn's action). Exploring is not an action (Walkthrough p.8).
- You must **occupy a space adjacent to a position where a new tile can legally be added**. Exploring from your current space without moving is allowed (Walkthrough p.9).
- Cost: **2 Move points** per tile.
- The new tile is the **top tile of the Tile deck**. If your space borders two available positions, you must say which one you are exploring **before** revealing. You may explore both, one after the other, for 4 Move points (Walkthrough p.9).
- After revealing you may keep moving and keep playing cards for more Move points (leftover Move points carry on), but you may not go back and power an already-played card with mana (Rule Book p.7, 6).
- Placement limits by tile back (Rule Book p.7, 5e):
  - **Countryside (green):** the new tile must end up **adjacent to at least two other tiles**, **or** adjacent to a tile that itself borders at least two other tiles.
  - **Core (brown):** the new tile must end up **adjacent to at least two other tiles**.
  - These limits exist to stop the map growing narrow "fingers" (Walkthrough p.20).
- Then resolve the "when revealed" text of every site on the new tile (`sites.md`); a revealed monastery adds an Advanced Action card to the **Unit** offer; a revealed city tile places its city - see `cities.md`.
- First Reconnaissance only: +1 Fame per tile revealed (Walkthrough p.9, p.20 - "No Fame for Revealing" in every other scenario).

### When the Tile deck runs out (Rule Book p.7, 5e)

If the Tile deck is empty when a player tries to explore:

1. They may use a **random Countryside tile that was removed from the game during setup**.
2. Once **all** Countryside tiles have been placed, they may use **removed non-city Core tiles** instead. (Removed **city** tiles are never used this way.)
3. A tile placed this way must be **adjacent to at least three other tiles** - it can only fill a hole, never extend the map outward.
4. If there are no tiles left in the box, no more tiles can be explored.

## Named map shapes (Rule Book p.14)

Each scenario recommends a shape per player count. The book's diagrams are drawn with the coastline on the **left** and the map growing to the right; the sketches below are rotated so the map grows **upwards**, with the coastline at the bottom. In every sketch, `[A]` / `[B]` is the starting tile, `[s]` is a tile revealed at setup, and `[ ]` is a position that can be explored later. Shading in the book's diagrams (darker near the start, fading further out) only suggests the map continuing; it carries no rule.

The diagrams were read off the p.14 pictures at high zoom; tile positions below were derived by measuring tile centres on the rendered page and fitting them to the tile grid, so the **adjacency pattern** is what to trust, not the exact on-table angle.

### Wedge (starting tile A)

```
row 4:   [ ] [ ] [ ] [ ] [ ]      ... keeps widening by one tile per row
row 3:     [ ] [ ] [ ] [ ]
row 2:       [ ] [ ] [ ]
row 1:         [s] [s]
row 0:           [A]
        ~~~~~~~~ coastline (continues along both outer edges) ~~~~~~~~
```

- Like a stacked pyramid of bricks: each tile touches its row neighbours and the two tiles diagonally above it. Row *n* has *n* + 1 tiles. The two outer diagonals (the first and last tile of every row) run along the coastline, and nothing may be placed outside them.
- **Extra rule: Core (brown) tiles may not be placed on the coastline**, i.e. in the leftmost or rightmost lane of tiles (the first or last tile of a row). This keeps the cities from ending up too far apart.
- Character: starts tight, then opens quickly and can get wide.
- Recommended for 2-3 players. Not recommended when players have different experience levels: with 3 players an inexperienced player can get blocked at the start, and with 4 the risk is higher still.
- **"Wedge with no limitations"** (used by First Reconnaissance, Rule Book p.18): the same shape **without** the Core-tiles-off-the-coastline rule - p.14 defines the Wedge as "the starting scenario's map plus one extra rule".

### Fully Open (starting tile B)

```
            c-2  c-1  c0   c+1  c+2
row 6:      [ ]       [ ]       [ ]
row 5:           [ ]       [ ]
row 4:      [ ]       [ ]       [ ]
row 3:           [ ]       [ ]
row 2:      [ ]       [s]       [ ]
row 1:           [s]       [s]
row 0:                [B]
        ~~~~~~~~~~~~~~ coastline ~~~~~~~~~~~~~~
            (each column continues upward indefinitely)
```

- Start with side B and **three** tiles revealed adjacent to it (the two diagonally above it and the one directly above it).
- The coastline opens out at a much wider angle than the Wedge, but **at most 5 parallel columns** of tiles are allowed. Picture it as: the coastline on each side runs diagonally outward for **two tiles** from the starting tile (B → the row-1 tile → the row-2 tile in the outer column), then breaks and runs straight, parallel to the columns.
- Within a column, tiles stack directly on top of each other (two half-rows apart); a tile also touches the tiles diagonally above and below it in the neighbouring columns.
- Recommended for a comfortable 4-player game; with fewer players it's a bit too vast and later interaction may be thin.

### Open map limited to 4 columns / 3 columns (starting tile B)

Same as Fully Open, but with fewer columns. With 4 columns the map opens **more to the right than to the left** (right = facing away from the coast).

```
4 columns:       c-1  c0   c+1  c+2          3 columns:    c-1  c0   c+1
row 6:                [ ]       [ ]           row 6:             [ ]
row 5:           [ ]       [ ]                row 5:        [ ]       [ ]
row 4:                [ ]       [ ]           row 4:             [ ]
row 3:           [ ]       [ ]                row 3:        [ ]       [ ]
row 2:                [s]       [ ]           row 2:             [s]
row 1:           [s]       [s]                row 1:        [s]       [s]
row 0:                [B]                     row 0:             [B]
```

- 4 columns: for 3 players who don't want a crowded start, or for 4 players who want more interaction.
- 3 columns: for 2-3 players who want tight interaction all game. With 3-4 players here, someone can rush ahead and leave the others with too little worth exploring and conquering.

## Variants that change the map (Rule Book p.16)

Covered in `base-variants.md` → "Map Variability": choosing a different shape or tile counts than the scenario recommends, **Random Tiles Orientation**, and **Random Cities**.

## Status

The four shape definitions, the placement limits and the deck-exhaustion rule are transcribed from the Rule Book text. The ASCII sketches are transcriptions of the p.14 diagrams (and match the p.2 setup picture's side-A and side-B insets); the A / B side is the part most worth a physical check, since the B-side sketches assume the three setup tiles sit in the positions the p.14 picture shows.
