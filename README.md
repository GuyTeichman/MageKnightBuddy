# MageKnightBuddy

An Android companion app for solo games of the *Mage Knight* board game. It does the bookkeeping the
solo rules ask of you; it does not play the game or model the map.

## What it does

The app has four tabs:

- **Scoreboard**: an end-of-game score calculator (a page per scoring category, with a "?" rules
  explanation next to each rule-based field) and a list of every game you have scored on this device, each with its
  category-by-category breakdown.
- **Dummy Player**: runs the automated opponent's deck for you, in any of its three forms: the
  standard Dummy Player, Volkare (The Lost Legion), or the Proxy Player (Apocalypse Dragon).
- **Enemies**: replaces the face-down enemy, ruin and faction reward token piles. Tap a pile to draw;
  the app keeps track of what is left in each pile and what is still on the board.
- **Sites**: a searchable reference of every map site, what you can do there, and how.

A Settings screen (the gear icon on every tab) has backup and restore of your scores, a reset, and
the credits.

## Supported content

Mage Knight Ultimate Edition (the base game, The Lost Legion, Krang, and Shades of Tezla) and the
Apocalypse Dragon expansion. All eight Knights: Tovak, Goldyx, Norowas, Wolfhawk, Arythea, Krang,
Braevalar and Coral.

The score calculator covers 16 solo scenarios: Conquest (Solo Conquest), Solo Conquest Challenge,
Solo Blitz, First Reconnaissance, For the Council, The Hidden Valley, The Realm of the Dead,
Against the Dragon, Against the Horsemen, Apocalypse is Here, The Fractured Lands, Life and Death,
The Lost Relic, Against the Apocalypse, Volkare's Quest, and Volkare's Return.

## Install

The app is not on the Play Store. To install it:

1. On your phone, open the [Releases page](https://github.com/GuyTeichman/MageKnightBuddy/releases)
   and download `app-debug.apk` from the latest release.
2. Open the file and allow your browser or file manager to install unknown apps when Android asks.

Requires Android 8.0 or newer. The APK is debug-signed, so Android may warn about it.

## Not an official product

MageKnightBuddy is an unofficial, fan-made companion app. It is not affiliated with, endorsed, or
sponsored by WizKids or NECA. *Mage Knight*, its expansions, and all related names, art, and rules
text are © their respective owners: the game is designed by Vlaada Chvátil (Apocalypse Dragon by
Phil Pettifer) and published by WizKids. The app reproduces official art and rules text for
reference; the reasoning is recorded in
[ADR-0010](docs/adr/0010-bundled-official-art-licensing-stance.md), and the in-app Credits list the
designers, artists and publisher.

## Build from source

The project is native Kotlin with Jetpack Compose, built with Gradle. Day-to-day tasks go through
the `Makefile`:

```
make doctor    # check that make, the JDK and the Android SDK are found
make test      # run the unit tests
make build     # build the debug APK and install it on a connected device or emulator
make help      # list every target
```

You need GNU Make 4.0 or newer, a JDK 17 to 23, and the Android SDK. Windows needs a little extra
setup; see [docs/design/dev-setup.md](docs/design/dev-setup.md) for the full checklist.

## Documentation map

- [CONTEXT.md](CONTEXT.md): the domain glossary, split by tab into `docs/context-*.md`.
- [docs/design/architecture.md](docs/design/architecture.md): module layout, what each tab does,
  and what is out of scope.
- [docs/design/workflow.md](docs/design/workflow.md): the issue, branch, pull request and release
  process.
- [docs/rules/](docs/rules/): the game rules the app implements, with rulebook page citations.
- [docs/adr/](docs/adr/): architecture decision records.
- [CLAUDE.md](CLAUDE.md): working instructions for AI coding agents on this repo.

Bugs and ideas go to [GitHub Issues](https://github.com/GuyTeichman/MageKnightBuddy/issues).

## License

Copyright (C) 2026 Guy Teichman

This project is licensed under the GNU Affero General Public License v3.0. See [LICENSE](./LICENSE) for the full text.

The Mage Knight rulebook and walkthrough PDFs included in this repository are the property of their respective publisher, are included for reference only, and are **not** covered by the project's license.
