# Knight identity-card art

Full Hero identity-card art for all 8 Knights this app models (`domain/.../Knight.kt`). No screen loads these files at runtime. They are the source art for the circular knight-face avatars in `app/src/main/assets/knight-faces/` (issue #285), which the app does use. They were added under issue #70 in `app/src/main/assets/knight-cards/` and shipped in the APK until the pre-release housekeeping PR (#425) moved them here, to `art-sources/`, which Gradle does not package: the repo keeps them only so the face crops can be regenerated.

## Source and provenance

- **Tovak, Goldyx, Norowas, Wolfhawk, Arythea, Krang, Braevalar**: cropped from the Tabletop Simulator Workshop mod "Mage Knight Plus (Highly Scripted)" (Workshop ID `1721301081`), specifically a shared 4000x2800px sprite sheet the mod uses for these 7 Knights' Hero cards. See issue #66's closing comment for the exact source file and crop coordinates.
- **Coral**: photographed directly from the physical Apocalypse Dragon expansion component by the project author (same source/session as her shield-token art, #69). This replaces an earlier, much lower-resolution crop from the rulebook PDF.
- All 8 re-encoded to JPEG (quality 90) and resized to 1000x1400 to keep repo size and dimensions consistent across the set - originals were uncompressed and several MB each.

## Licensing

All art is official WizKids/Vlaada Chvátil art. The 7 non-Coral cards come from a fan-made Tabletop Simulator mod (community-hosted reproduction, not the publisher's own files); Coral's is a personal photo of a physical component this project's author owns. These files no longer ship, but the face crops made from them do, so the same posture applies. The licensing posture — keep bundling this art, mitigated by in-app attribution and a non-affiliation disclaimer — is decided in [ADR-0010](../../docs/adr/0010-bundled-official-art-licensing-stance.md) (issue #193); revisit only if the project goes commercial or to an official app store.
