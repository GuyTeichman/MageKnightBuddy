package com.guyteichman.mageknightbuddy.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * The mandatory catalogue-validation test ADR-0007 requires: it loads and checks the *entire*
 * shipped `sites.json` on every `make test`, converting what would otherwise be a runtime parse/typo
 * failure on the phone into a CI failure. It also spot-checks sites against values reasoned out by
 * hand from `docs/rules/sites.md` (not read off the JSON), so a wrong transcription is caught, not
 * just a malformed file. Mirrors `TokenCatalogueTest`.
 */
class SiteCatalogueTest {

    // The 24 in-scope map-features, grouped by expansion, per docs/rules/sites.md's attribution
    // table. Asserted as name sets so a site tagged with the wrong expansion is caught, not just a
    // wrong grand total.
    private val baseNames = setOf(
        "Crystal Mines", "Magical Glade", "Marauding Orcs", "Draconum", "Village", "Monastery",
        "Mage Tower", "Keep", "Monster Den", "Spawning Grounds", "Dungeon", "Tomb", "Ancient Ruins",
    )
    private val lostLegionNames = setOf("Walls", "Deep Mines", "Refugee Camp", "Maze", "Labyrinth")
    private val shadesNames = setOf("Hidden Valley Tile", "Necropolis Tile", "Graveyard Tile")
    private val apocalypseNames = setOf("Oasis", "Ziggurat", "Pyramid")

    // The app-side category grouping, per docs/rules/sites.md's "Category taxonomy" table. Asserted
    // per category so a mis-categorised site is caught.
    private val categoryRosters = mapOf(
        SiteCategory.RAMPAGING_ENEMY to setOf("Marauding Orcs", "Draconum"),
        SiteCategory.FORTIFIED_SITE to setOf("Keep", "Mage Tower"),
        SiteCategory.ADVENTURE_SITE to setOf(
            "Monster Den", "Spawning Grounds", "Dungeon", "Tomb", "Ancient Ruins", "Maze", "Labyrinth",
            "Ziggurat", "Pyramid",
        ),
        SiteCategory.SETTLEMENT to setOf("Village", "Monastery", "Refugee Camp", "Oasis"),
        SiteCategory.RESOURCE_SITE to setOf("Crystal Mines", "Deep Mines", "Magical Glade"),
        SiteCategory.SPECIAL_TILE to setOf("Hidden Valley Tile", "Necropolis Tile", "Graveyard Tile"),
        SiteCategory.TERRAIN_FEATURE to setOf("Walls"),
    )

    // --- Structural validation (ADR-0007's "the whole catalogue parses and is internally consistent")

    @Test
    fun `the shipped catalogue parses and is non-empty`() {
        assertTrue(SiteCatalogue.sites.isNotEmpty(), "sites.json parsed to an empty list")
    }

    @Test
    fun `every site id is unique`() {
        val ids = SiteCatalogue.sites.map { it.id }
        assertEquals(
            ids.size,
            ids.toSet().size,
            "duplicate site id(s): ${ids.groupingBy { it }.eachCount().filter { it.value > 1 }.keys}",
        )
    }

    @Test
    fun `every site has at least one section and no blank heading or body`() {
        SiteCatalogue.sites.forEach { site ->
            assertTrue(site.sections.isNotEmpty(), "${site.id} has no sections")
            site.sections.forEach { section ->
                assertTrue(section.heading.isNotBlank(), "${site.id} has a blank section heading")
                assertTrue(section.body.isNotBlank(), "${site.id} has a blank section body")
            }
        }
    }

    @Test
    fun `art filenames are unique and non-blank where present`() {
        // art is null until Sub-issue C (issue #235); once set it doubles as the asset filename base
        // (ADR-0007), so it must be unique. The domain test can't reach app/ assets, so it checks
        // uniqueness, not file existence - just as TokenCatalogue relies on unique ids.
        val arts = SiteCatalogue.sites.mapNotNull { it.art }
        arts.forEach { assertTrue(it.isNotBlank(), "a site has a blank (non-null) art filename") }
        assertEquals(arts.size, arts.toSet().size, "duplicate art filename(s): $arts")
    }

    // --- Component counts & rosters (the "count matches the physical component count" check)

    @Test
    fun `the catalogue has exactly the 24 in-scope map-features`() {
        assertEquals(24, SiteCatalogue.sites.size, "expected 24 in-scope sites")
        assertEquals(
            baseNames + lostLegionNames + shadesNames + apocalypseNames,
            SiteCatalogue.sites.map { it.name }.toSet(),
        )
    }

    @Test
    fun `each expansion's roster matches, and no other expansion is present`() {
        fun namesIn(expansion: SiteExpansion) =
            SiteCatalogue.sites.filter { it.expansion == expansion }.map { it.name }.toSet()

        assertEquals(baseNames, namesIn(SiteExpansion.BASE))
        assertEquals(lostLegionNames, namesIn(SiteExpansion.LOST_LEGION))
        assertEquals(shadesNames, namesIn(SiteExpansion.SHADES_OF_TEZLA))
        assertEquals(apocalypseNames, namesIn(SiteExpansion.APOCALYPSE_DRAGON))
        // A site tagged with an expansion we haven't rostered above should fail loudly, not slip in.
        assertEquals(
            setOf(
                SiteExpansion.BASE,
                SiteExpansion.LOST_LEGION,
                SiteExpansion.SHADES_OF_TEZLA,
                SiteExpansion.APOCALYPSE_DRAGON,
            ),
            SiteCatalogue.sites.map { it.expansion }.toSet(),
        )
    }

    @Test
    fun `each category's roster matches`() {
        categoryRosters.forEach { (category, expectedNames) ->
            val actual = SiteCatalogue.sites.filter { it.category == category }.map { it.name }.toSet()
            assertEquals(expectedNames, actual, "category $category roster mismatch")
        }
        // Every category present is one we declared an expected roster for.
        assertEquals(categoryRosters.keys, SiteCatalogue.sites.map { it.category }.toSet())
    }

    // --- Spot-checks. Every expected value below is reasoned out by hand from docs/rules/sites.md,
    // not read off sites.json, so a wrong transcription is caught (per CLAUDE.md's TDD guidance).

    private fun headingsOf(id: String): List<String> =
        assertNotNull(SiteCatalogue.byId(id), "missing site $id").sections.map { it.heading }

    private fun bodyOf(id: String, heading: String): String {
        val site = assertNotNull(SiteCatalogue.byId(id), "missing site $id")
        val section = assertNotNull(
            site.sections.firstOrNull { it.heading == heading },
            "$id has no \"$heading\" section",
        )
        return section.body
    }

    @Test
    fun `Crystal Mines is a single-section base resource site`() {
        val mine = assertNotNull(SiteCatalogue.byId("crystal_mines"))
        assertEquals(SiteExpansion.BASE, mine.expansion)
        assertEquals(SiteCategory.RESOURCE_SITE, mine.category)
        assertEquals(listOf("Mining"), mine.sections.map { it.heading })
    }

    @Test
    fun `Mage Tower is a fortified base site with a While Conquered section`() {
        val tower = assertNotNull(SiteCatalogue.byId("mage_tower"))
        assertEquals(SiteCategory.FORTIFIED_SITE, tower.category)
        assertEquals(listOf("When Revealed", "While Unconquered", "While Conquered"), tower.sections.map { it.heading })
    }

    @Test
    fun `Keep's last section is Your Keep and explains the hand-limit bonus`() {
        assertEquals(
            listOf("When Revealed", "Unconquered Keep", "Other Players' Keeps", "Your Keep"),
            headingsOf("keep"),
        )
        assertTrue(bodyOf("keep", "Your Keep").contains("Hand limit"))
    }

    @Test
    fun `Village has the three interaction sections`() {
        assertEquals(listOf("Recruiting", "Healing", "Plundering"), headingsOf("village"))
    }

    @Test
    fun `Monastery can be burned for an Artifact`() {
        val monastery = assertNotNull(SiteCatalogue.byId("monastery"))
        assertEquals(SiteExpansion.BASE, monastery.expansion)
        assertTrue("Burning a Monastery" in monastery.sections.map { it.heading })
        assertTrue(bodyOf("monastery", "Burning a Monastery").contains("Artifact"))
    }

    @Test
    fun `the two rampaging enemies grant their printed Reputation rewards`() {
        assertEquals(SiteCategory.RAMPAGING_ENEMY, assertNotNull(SiteCatalogue.byId("marauding_orcs")).category)
        assertTrue(bodyOf("marauding_orcs", "Reward").contains("Reputation +1"))
        assertTrue(bodyOf("draconum", "Reward").contains("Reputation +2"))
    }

    @Test
    fun `Ancient Ruins offers an Altar worth 7 Fame`() {
        assertTrue("Altar" in headingsOf("ancient_ruins"))
        assertTrue(bodyOf("ancient_ruins", "Altar").contains("7 Fame"))
    }

    @Test
    fun `Maze fights a brown enemy while Labyrinth fights a Draconum for an extra Advanced Action`() {
        val maze = assertNotNull(SiteCatalogue.byId("maze"))
        assertEquals(SiteExpansion.LOST_LEGION, maze.expansion)
        assertEquals(SiteCategory.ADVENTURE_SITE, maze.category)
        assertTrue(bodyOf("maze", "Combat").contains("brown"), "Maze fights a brown enemy token")

        assertTrue(bodyOf("labyrinth", "Combat").contains("Draconum"), "Labyrinth fights a Draconum")
        // The Labyrinth's distinguishing reward: the Advanced Action on top of the Maze's rewards.
        assertTrue(bodyOf("labyrinth", "Reward").contains("Advanced Action"))
    }

    @Test
    fun `Maze and Labyrinth pair each path cost with its reward`() {
        // Path cost -> reward, per the Maze card's 2/4/6 reward row (Expansion Rulebook p.5).
        listOf("maze", "labyrinth").forEach { id ->
            val reward = bodyOf(id, "Reward")
            assertTrue(reward.contains("2 Move: two crystals of your choice"), "$id: 2 Move pays two crystals")
            assertTrue(reward.contains("4 Move: a Spell"), "$id: 4 Move pays a Spell")
            assertTrue(reward.contains("6 Move: an Artifact"), "$id: 6 Move pays an Artifact")
        }
        // The Labyrinth's shield goes on the path's numbered spot, the same as the Maze's (QRS p.2).
        assertTrue(bodyOf("labyrinth", "Reward").contains("corresponding spot on the map"))
    }

    @Test
    fun `Walls is a Lost Legion terrain feature, not a site you occupy`() {
        val walls = assertNotNull(SiteCatalogue.byId("walls"))
        assertEquals(SiteExpansion.LOST_LEGION, walls.expansion)
        assertEquals(SiteCategory.TERRAIN_FEATURE, walls.category)
        assertEquals(listOf("Movement", "Combat", "Provoking"), walls.sections.map { it.heading })
    }

    @Test
    fun `Deep Mines lets you choose the crystal color`() {
        val deepMines = assertNotNull(SiteCatalogue.byId("deep_mines"))
        assertEquals(SiteExpansion.LOST_LEGION, deepMines.expansion)
        assertTrue(bodyOf("deep_mines", "Mining").contains("choose"))
    }

    @Test
    fun `the three Shades of Tezla tiles are special tiles that grant black mana`() {
        listOf("hidden_valley_tile", "necropolis_tile", "graveyard_tile").forEach { id ->
            val tile = assertNotNull(SiteCatalogue.byId(id))
            assertEquals(SiteExpansion.SHADES_OF_TEZLA, tile.expansion, "$id should be Shades of Tezla")
            assertEquals(SiteCategory.SPECIAL_TILE, tile.category, "$id should be a SPECIAL_TILE")
        }
        // Hidden Valley is the Magical-Glade twin (gold by Day, black by Night); Necropolis/Graveyard
        // are Eternal-Night tiles that grant black mana.
        assertTrue(bodyOf("hidden_valley_tile", "Imbued With Magic").contains("black mana"))
        assertTrue("Eternal Night" in headingsOf("necropolis_tile"))
        assertTrue(bodyOf("necropolis_tile", "Imbued With Magic").contains("black mana"))
        assertTrue(bodyOf("graveyard_tile", "Movement").contains("terrain type"))
    }

    @Test
    fun `Necropolis and Graveyard grant a black mana token, not a crystal`() {
        // QRS p.2 prints "black mana token" for both tiles; black mana can never be a crystal.
        listOf("necropolis_tile", "graveyard_tile").forEach { id ->
            val body = bodyOf(id, "Imbued With Magic")
            assertTrue(body.contains("black mana token"), "$id grants a black mana token")
            assertTrue(!body.contains("crystal"), "$id must not grant a crystal")
        }
    }

    @Test
    fun `Oasis is an Apocalypse Dragon settlement you interact at that grants Move 2 at the start of your turn`() {
        val oasis = assertNotNull(SiteCatalogue.byId("oasis"))
        assertEquals(SiteExpansion.APOCALYPSE_DRAGON, oasis.expansion)
        assertEquals(SiteCategory.SETTLEMENT, oasis.category)
        // Section headings follow the Oasis Site Description card (scan in the TTS mod).
        assertEquals(
            listOf("Recruiting", "Healing", "Crystal Trading", "Revitalized"),
            oasis.sections.map { it.heading },
        )
        assertTrue(bodyOf("oasis", "Recruiting").contains("village"), "Oasis recruits village Units")
        // The Oasis's Magical-Glade-like twist: a start-of-turn Move bonus.
        assertTrue(bodyOf("oasis", "Revitalized").contains("Move 2"), "Oasis grants Move 2 at start of turn")
        // Prices from the Oasis Site Description card.
        assertTrue(bodyOf("oasis", "Healing").contains("1 Healing for 3 Influence"), "Oasis healing costs 3 Influence")
        val trading = bodyOf("oasis", "Crystal Trading")
        assertTrue(trading.contains("Sell crystals for 2 Influence each"), "Oasis buys crystals for 2 Influence each")
        assertTrue(trading.contains("buy them for 4 Influence each"), "Oasis sells crystals for 4 Influence each")
    }

    @Test
    fun `Refugee Camp spells out the cost increase per site type`() {
        // The Refugee Camp Site Description card shows this as an icon table (scan in the TTS mod);
        // Expansion Rule Books p.5 states the same numbers: a village Unit costs its normal price,
        // a keep / mage tower / monastery Unit 1 Influence more, a city Unit 3 more.
        val cost = bodyOf("refugee_camp", "Cost Increase")
        listOf("Village: +0", "Keep, mage tower, monastery: +1", "City: +3").forEach {
            assertTrue(cost.contains(it), "Refugee Camp cost line '$it'")
        }
    }

    @Test
    fun `Ziggurat and Pyramid list every trap by die color, Pyramid traps one stronger`() {
        // Hand-read from the Ziggurat and Pyramid Site Description cards (scans in the TTS mod;
        // the mod's own trap script agrees): each Pyramid trap is the Ziggurat trap + 1.
        val zigguratTraps = listOf(
            "Blue: Ice Attack 2", "Red: Fire Attack 2", "White: Attack 3, Swift",
            "Green: Attack 3, Poison", "Gold: Psychic Attack 4", "Black: Attack 4, Cumbersome, Brutal",
        )
        val pyramidTraps = listOf(
            "Blue: Ice Attack 3", "Red: Fire Attack 3", "White: Attack 4, Swift",
            "Green: Attack 4, Poison", "Gold: Psychic Attack 5", "Black: Attack 5, Cumbersome, Brutal",
        )
        val ziggurat = bodyOf("ziggurat", "Traps")
        zigguratTraps.forEach { assertTrue(ziggurat.contains(it), "Ziggurat trap '$it'") }
        val pyramid = bodyOf("pyramid", "Traps")
        pyramidTraps.forEach { assertTrue(pyramid.contains(it), "Pyramid trap '$it'") }
    }

    @Test
    fun `Ziggurat is a three-floor Apocalypse Dragon adventure site fighting green, purple, then brown enemies`() {
        val ziggurat = assertNotNull(SiteCatalogue.byId("ziggurat"))
        assertEquals(SiteExpansion.APOCALYPSE_DRAGON, ziggurat.expansion)
        assertEquals(SiteCategory.ADVENTURE_SITE, ziggurat.category)
        // Floor enemy colors, hand-read from the Ziggurat Site Description card (rulebook p.9).
        val floors = bodyOf("ziggurat", "Floors")
        assertTrue(
            floors.contains("green") && floors.contains("purple") && floors.contains("brown"),
            "Ziggurat floors fight green, purple, and brown enemies",
        )
        // Per-floor reward tiers (Floor 1 crystals / Floor 2 Spell / Floor 3 Artifact), card p.9.
        val reward = bodyOf("ziggurat", "Reward")
        assertTrue(reward.contains("Spell") && reward.contains("Artifact"), "Ziggurat rewards a Spell and an Artifact")
        assertTrue(reward.contains("Floor 1: two random mana crystals"), "Ziggurat floor 1 pays two random crystals")
    }

    @Test
    fun `Ziggurat and Pyramid count only Wounds added to your hand during combat toward knockout`() {
        // AD Rulebook p.8: Wounds from traps (taken before the combat) do not count toward knockout.
        listOf("ziggurat", "pyramid").forEach { id ->
            assertTrue(
                bodyOf(id, "Entering").contains("only Wounds added to your hand during combat count toward knockout"),
                "$id knockout counts only combat Wounds",
            )
        }
    }

    @Test
    fun `Pyramid rewards add two crystals of your choice on every floor`() {
        // Pyramid Site Description card (AD Rulebook p.5, confirmed against the physical card):
        // unlike the Ziggurat's two random crystals, every Pyramid floor pays two chosen crystals.
        val reward = bodyOf("pyramid", "Reward")
        assertTrue(reward.contains("Floor 1: two mana crystals of your choice"), "floor 1: two chosen crystals")
        assertTrue(reward.contains("Floor 2: a Spell and two mana crystals of your choice"), "floor 2: Spell + crystals")
        assertTrue(reward.contains("Floor 3: an Artifact and two mana crystals of your choice"), "floor 3: Artifact + crystals")
        assertTrue(!reward.contains("random"), "Pyramid crystals are chosen, not random")
    }

    @Test
    fun `Pyramid shares the Ziggurat structure but fights gray, white, and red enemies`() {
        val pyramid = assertNotNull(SiteCatalogue.byId("pyramid"))
        assertEquals(SiteExpansion.APOCALYPSE_DRAGON, pyramid.expansion)
        assertEquals(SiteCategory.ADVENTURE_SITE, pyramid.category)
        // Floor enemy colors from the rulebook p.8 floor->color table (Pyramid column).
        val floors = bodyOf("pyramid", "Floors")
        assertTrue(
            floors.contains("gray") && floors.contains("white") && floors.contains("red"),
            "Pyramid floors fight gray, white, and red enemies",
        )
        // The two sites share floor structure; the enemy colors are what distinguish them, so the
        // Ziggurat's purple/brown enemies must not leak onto the Pyramid.
        assertTrue(
            !floors.contains("purple") && !floors.contains("brown"),
            "Pyramid must not reuse the Ziggurat's purple/brown enemies",
        )
    }
}
