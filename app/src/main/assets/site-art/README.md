# Site art

Icon art for the **Sites** tab (issue #235), one JPEG per `Site.id` in the catalogue
(`domain/src/main/resources/sites.json`). The UI loads `site-art/<Site.art>` from assets and shows it
in the list-row thumbnail and, at a modest framed size, in the detail header (`SiteArt.kt` in
`app/.../ui/sites/`). A site whose `art` is `null` falls back to a category-hinting placeholder icon;
every site currently has art, so the placeholder is only a safety net now. Assets, not `res/drawable`,
so the set is keyed by the catalogue's `art` filename and grows by adding a file, not code — see
[ADR-0007](../../../../../docs/adr/0007-token-catalogue-as-json-in-domain-resources.md).

Two tests keep this folder honest: the domain `SiteCatalogueTest` checks the `art` filenames are
unique/non-blank, and `SiteArtAssetsTest` (Robolectric, so it can read the merged assets) checks
every referenced file is actually bundled and that no bundled image is unreferenced.

## Present so far

**All 24** in-scope sites, including `graveyard_tile` (which had no distinct art before) and the
three Apocalypse Dragon sites `oasis` / `ziggurat` / `pyramid` (issue #261).

## Source & provenance

Each image is the **site's reference icon, extracted from the official Mage Knight _Quick Reference
Sheet_** (`Mage-Knight-Board-Game-Quick-Reference-Sheet.pdf`, not kept in this repo; © 2015 WizKids/NECA —
the publisher's own player aid, the same document `docs/rules/sites.md`'s wording tracks). That PDF is
an Adobe InDesign export in which every placed graphic is an embedded 300 ppi JPEG, so each site's
icon comes out as its own image — no page-rasterizing or hand-cropping. Pipeline (reproducible from
the publisher's PDF):

1. `pdfimages -png` pulls every embedded image (with proper CMYK→RGB conversion). The site icons are
   the ~100–151 px vignettes, one beside each site heading across the sheet's two pages.
2. Each icon is centred on a square canvas filled with its own cream background colour (so every tile
   is a uniform, seamless cream square) and re-encoded to a 300×300 JPEG (quality 90).

This replaces an earlier approach that cropped the site illustrations out of a Tabletop Simulator
mod's Site Description cards: those crops carried the card's parchment texture and stray rules-icon
bleed, framed each site inconsistently, and left `graveyard_tile` without distinct art. The
quick-reference icons are purpose-made, uniform in style and framing, and cover all 21 base/expansion
sites in one pass. They are small (~150 px source), which is why the detail header shows each at a
modest framed size rather than full-bleed.

### Apocalypse Dragon sites (`oasis`, `ziggurat`, `pyramid`)

The Quick Reference Sheet predates the Apocalypse Dragon, so its three sites have no QRS icon. Their
art instead comes from the **Apocalypse Dragon rulebook** (`Mage-Knight-The-Apocalypse-Dragon---Rulebook-WEB.pdf`,
also © WizKids), which carries the same painted site vignettes. Same *final* style as the QRS icons
(a centred vignette on a warm cream square, 300×300 JPEG q90) via a slightly different extraction, because
the AD PDF stores these as JPEG2000 images with a separate soft-mask rather than plain JPEGs:

1. `pdfimages -png` (p.8 "New Map Features") pulls each vignette plus its soft-mask; the three site
   images are the ~175×150 RGB ones (Oasis pond, Ziggurat, Pyramid).
2. Each vignette is composited over its soft-mask (for the clean feathered edge), trimmed to content,
   scaled to ~85% of the tile (matching the base icons' fill), and centred on a cream square
   (`#F6E3BE`, the base set's average fill) → 300×300 JPEG q90.

The TTS mod also has these three as map tiles, but — exactly as the base pass found — the rulebook
vignettes frame more consistently with the rest of the set than a mod-tile crop would.

## Licensing

All art is official WizKids / Vlaada Chvátil art. Unlike the earlier fan-mod crops, this comes from
WizKids' **own** published PDF (a community-distributed player aid, not a third-party reproduction) —
arguably cleaner provenance, but the same posture applies: keep bundling, mitigated by in-app
attribution and a non-affiliation disclaimer, as decided in
[ADR-0010](../../../../../docs/adr/0010-bundled-official-art-licensing-stance.md) (issue #193);
revisit only if the project goes commercial or to an official app store.
