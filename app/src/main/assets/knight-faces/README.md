# Knight face avatars

Tight, face-centred square crops of the 8 Knights, one per `domain/.../Knight.kt` entry, shown as
circular avatars by `KnightFace` (`app/.../ui/components/KnightFace.kt`). Used by the Score
Calculator's scenario picker and the Scoreboard cards (issue #171 / #285).

Files are named by the lower-cased `Knight` enum constant (`arythea.jpg`, `tovak.jpg`, ...); the
composable and `KnightFaceAssetsTest` both derive that path from `Knight.faceAsset`, so a missing or
misnamed file fails the test.

This README also records where the Knight and Volkare **shield icons** in `res/drawable/` came from
(last section), since that folder cannot hold a README of its own.

## Source and provenance

Each is a square crop of the matching card in `art-sources/knight-cards/` (at the repo root; kept
outside `assets/` so the full cards don't ship in the APK), resized to 400x400 (JPEG q88). The
crop is centred on the character's face; because `KnightFace` clips to a **circle**, the square's
corners are discarded, so each box only needs the face centred on the disc. Crop boxes (fractions of
the 1000x1400 card, as `centre-x / centre-y / half-size`, the first and third of card width, the
second of card height):

| Knight    | cx    | cy    | half  |
|-----------|-------|-------|-------|
| tovak     | 0.66  | 0.185 | 0.225 |
| goldyx    | 0.68  | 0.225 | 0.245 |
| norowas   | 0.70  | 0.250 | 0.215 |
| wolfhawk  | 0.68  | 0.193 | 0.19  |
| arythea   | 0.66  | 0.186 | 0.18  |
| krang     | 0.67  | 0.330 | 0.25  |
| braevalar | 0.68  | 0.265 | 0.26  |
| coral     | 0.70  | 0.205 | 0.21  |

To regenerate, re-run the Pillow crop script with these boxes against the `art-sources/knight-cards/` sources and
eyeball each output (the boxes were tuned by eye, so a source change needs a re-check).

## Licensing

Derived from the `art-sources/knight-cards/` art, so identical posture: official WizKids/Vlaada Chvátil art,
kept under the stance in [ADR-0010](../../../../../docs/adr/0010-bundled-official-art-licensing-stance.md)
(issue #193) - bundled, mitigated by in-app attribution and a non-affiliation disclaimer. Cropping
changes nothing about the licence; revisit only if the project goes commercial or to an official app
store. See [`art-sources/knight-cards/README.md`](../../../../../art-sources/knight-cards/README.md)
for the per-card source detail.

## Shield icons (`app/src/main/res/drawable/*_shield.png`)

The nine shield icons (one per Knight, drawn by `KnightShieldIcon`, plus `volkare_shield.png` on the
Volkare picker and header) are Android drawables, and `res/drawable/` cannot hold a README, so their
provenance is recorded here. All nine are 512x512 PNGs with a transparent background, and all are
official Mage Knight art (WizKids / Vlaada Chvátil and the game's artists), under the same
[ADR-0010](../../../../../docs/adr/0010-bundled-official-art-licensing-stance.md) stance as the rest
of the bundled official art. The record below comes from the commits and PRs that added them; where
it is thin, that is said plainly.

- **Arythea, Tovak, Krang, Braevalar, Wolfhawk, Goldyx, Norowas** (issue #69, PR #90): each Knight's
  shield-token texture from the Tabletop Simulator mod "Mage Knight Plus (Highly Scripted)" (Workshop
  ID `1721301081`): the `DiffuseURL` texture of the `Custom_Model` in each Knight's "Shield Tokens"
  bag (found per issue #65), downloaded from the Steam CDN and alpha-matted against its black
  background. PR #109 replaced all seven with versions the project author cleaned up by hand.
- **Coral** (issue #69, PR #162): not in the mod's version used at the time. The commit records only
  that the image was "supplied pre-cropped with a clean alpha channel" at 513x513 and resized to
  512x512. A later comment on PR #72 and `art-sources/knight-cards/README.md` say Coral's card art is a
  photo of the author's own Apocalypse Dragon component, from the same source as her shield art; so
  it is most likely from that photo, but the commit itself does not say so. (Issue #69 had first
  proposed a crop of Apocalypse Dragon rulebook p.5; that crop is not what was committed.)
- **Volkare** (`volkare_shield.png`; commits `79b6787` and `2e28303`): a circular crop of Volkare's
  official portrait, described in the commit as "the Lost Legion box/rulebook illustration". The
  repo does not record which of the two it was cropped from, or in what form (scan, PDF or photo).
