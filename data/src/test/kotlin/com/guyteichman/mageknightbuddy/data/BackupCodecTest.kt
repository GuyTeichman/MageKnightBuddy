package com.guyteichman.mageknightbuddy.data

import com.guyteichman.mageknightbuddy.domain.ForTheCouncilScoringInput
import com.guyteichman.mageknightbuddy.domain.HiddenValleyScoringInput
import com.guyteichman.mageknightbuddy.domain.Knight
import com.guyteichman.mageknightbuddy.domain.Outcome
import com.guyteichman.mageknightbuddy.domain.ReputationTrackSpace
import com.guyteichman.mageknightbuddy.domain.Scenario
import com.guyteichman.mageknightbuddy.domain.ScoringSession
import com.guyteichman.mageknightbuddy.domain.SoloBlitzScoringInput
import com.guyteichman.mageknightbuddy.domain.SoloConquestScoringInput
import com.guyteichman.mageknightbuddy.domain.StandardAchievements
import com.guyteichman.mageknightbuddy.domain.UnitTally
import com.guyteichman.mageknightbuddy.domain.breakdown
import com.guyteichman.mageknightbuddy.domain.score
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class BackupCodecTest {

    // A small For-the-Council session (its input is the shortest of any scenario), used for the
    // byte-exact wire-format assertion below.
    private val forTheCouncilSession = ScoringSession(
        scenario = Scenario.ForTheCouncil,
        knight = Knight.NOROWAS,
        playerName = null,
        input = ForTheCouncilScoringInput(
            questPoints = 12,
            reputationTrackSpace = ReputationTrackSpace.NEGATIVE_X,
        ),
        score = 2,
        outcome = Outcome.LOST,
        playedAt = Instant.parse("2026-07-19T08:00:00Z"),
    )

    // A structurally very different session (Solo Conquest has fame + a full Standard Achievements
    // block), so the round-trip test exercises more than one input shape through the codec.
    private val soloConquestSession = ScoringSession(
        scenario = Scenario.SoloConquest,
        knight = Knight.ARYTHEA,
        playerName = "Guy",
        input = SoloConquestScoringInput(
            fame = 72,
            standardAchievements = StandardAchievements(
                spellsInDeck = 3,
                advancedActionsInDeck = 2,
                units = listOf(
                    UnitTally(level = 1, healthyCount = 1, woundedCount = 2),
                    UnitTally(level = 4, healthyCount = 2, woundedCount = 2),
                ),
                shieldsOnAdventureSites = 5,
                artifacts = 4,
                crystalsInInventory = 7,
                shieldsOnConquerSites = 6,
                woundsInDeck = 3,
            ),
            citiesConquered = 2,
            roundsFinishedEarly = 1,
            cardsRemainingInDummyDeck = 8,
            endOfRoundAnnounced = false,
            questPoints = 9,
        ),
        score = 216,
        outcome = Outcome.WON,
        playedAt = Instant.parse("2026-07-18T12:34:56Z"),
    )

    @Test
    fun `encode writes the exact documented JSON wire format`() {
        val exportedAt = Instant.parse("2026-08-01T00:00:00Z")

        val json = BackupCodec.encode(listOf(forTheCouncilSession), favoriteSiteIds = emptyList(), exportedAt)

        // Hand-derived from the DTO field order (not read off the code's output): the envelope's
        // formatVersion/exportedAt/records, then the record's columns, with `input` nested as a
        // structured object whose kotlinx "type" discriminator comes first. Pinning the byte-exact
        // format is what makes the round-trip test below meaningful rather than self-referential.
        // No favoriteSiteIds key: the codec's Json omits default-valued fields (encodeDefaults=false),
        // so an empty favorites list is absent rather than an empty array (see the favorites test below).
        val expected = """{"formatVersion":5,"exportedAtEpochMillis":${exportedAt.toEpochMilli()},""" +
            """"records":[{"scenario":"for_the_council","knight":"NOROWAS","playerName":null,""" +
            """"input":{"type":"for_the_council","questPoints":12,""" +
            """"reputationTrackSpaceName":"NEGATIVE_X"},"score":2,"outcome":"LOST",""" +
            """"playedAtEpochMillis":${forTheCouncilSession.playedAt.toEpochMilli()}}]}"""
        assertEquals(expected, json)
    }

    @Test
    fun `encode writes the exact wire format for a Solo Conquest session, achievements and all`() {
        val exportedAt = Instant.parse("2026-08-01T00:00:00Z")

        val json = BackupCodec.encode(listOf(soloConquestSession), favoriteSiteIds = emptyList(), exportedAt)

        // Independently hand-derived (per CLAUDE.md's round-trip warning) so the complex shape - Solo
        // Conquest's fame + nested StandardAchievements + per-level unit list - is pinned by an
        // explicit expected value, not left resting only on the encode-then-decode equality below.
        val expected = """{"formatVersion":5,"exportedAtEpochMillis":${exportedAt.toEpochMilli()},""" +
            """"records":[{"scenario":"solo_conquest","knight":"ARYTHEA","playerName":"Guy",""" +
            """"input":{"type":"solo_conquest","fame":72,"standardAchievements":{""" +
            """"spellsInDeck":3,"advancedActionsInDeck":2,"units":[""" +
            """{"level":1,"healthyCount":1,"woundedCount":2},""" +
            """{"level":4,"healthyCount":2,"woundedCount":2}],""" +
            """"shieldsOnAdventureSites":5,"artifacts":4,"crystalsInInventory":7,""" +
            """"shieldsOnConquerSites":6,"woundsInDeck":3},"citiesConquered":2,""" +
            """"roundsFinishedEarly":1,"cardsRemainingInDummyDeck":8,"endOfRoundAnnounced":false,""" +
            """"questPoints":9},"score":216,"outcome":"WON",""" +
            """"playedAtEpochMillis":${soloConquestSession.playedAt.toEpochMilli()}}]}"""
        assertEquals(expected, json)
    }

    // A Solo Blitz session (issue #382), whose input has the same fields as Solo Conquest's but its
    // own "solo_blitz" type tag. Score hand-derived from docs/rules/solo-blitz.md: 30 Fame + Greatest
    // Knowledge 2*1 + 0 = 2 + 0 quest points + 10 (city) + 15 (all cities) + 2*30 (finished in
    // Round 2 of 4) + 4 Dummy cards + 0 (End of Round announced) + 3 unused faction tokens (1 Fame
    // each, issue #377) = 124.
    private val soloBlitzSession = ScoringSession(
        scenario = Scenario.SoloBlitz,
        knight = Knight.TOVAK,
        playerName = null,
        input = SoloBlitzScoringInput(
            fame = 30,
            standardAchievements = StandardAchievements(
                spellsInDeck = 1,
                advancedActionsInDeck = 0,
                units = emptyList(),
                shieldsOnAdventureSites = 0,
                artifacts = 0,
                crystalsInInventory = 0,
                shieldsOnConquerSites = 0,
                woundsInDeck = 0,
            ),
            citiesConquered = 1,
            roundsFinishedEarly = 2,
            cardsRemainingInDummyDeck = 4,
            endOfRoundAnnounced = true,
            questPoints = 0,
            unusedFactionTokens = 3,
        ),
        score = 124,
        outcome = Outcome.WON,
        playedAt = Instant.parse("2026-12-18T10:00:00Z"),
    )

    @Test
    fun `a backup containing a Solo Blitz session has the documented wire format and round-trips`() {
        val exportedAt = Instant.parse("2026-12-18T12:00:00Z")

        // The hand-derived score above must agree with the real scoring engine, or this fixture
        // would be pinning a wrong number.
        assertEquals(soloBlitzSession.score, ScoringSession.create(
            scenario = soloBlitzSession.scenario,
            knight = soloBlitzSession.knight,
            playerName = soloBlitzSession.playerName,
            input = soloBlitzSession.input,
            playedAt = soloBlitzSession.playedAt,
        ).score)

        val json = BackupCodec.encode(listOf(soloBlitzSession), favoriteSiteIds = emptyList(), exportedAt)

        val expected = """{"formatVersion":5,"exportedAtEpochMillis":${exportedAt.toEpochMilli()},""" +
            """"records":[{"scenario":"solo_blitz","knight":"TOVAK","playerName":null,""" +
            """"input":{"type":"solo_blitz","fame":30,"standardAchievements":{""" +
            """"spellsInDeck":1,"advancedActionsInDeck":0,"units":[],""" +
            """"shieldsOnAdventureSites":0,"artifacts":0,"crystalsInInventory":0,""" +
            """"shieldsOnConquerSites":0,"woundsInDeck":0},"citiesConquered":1,""" +
            """"roundsFinishedEarly":2,"cardsRemainingInDummyDeck":4,"endOfRoundAnnounced":true,""" +
            """"questPoints":0,"unusedFactionTokens":3},"score":124,"outcome":"WON",""" +
            """"playedAtEpochMillis":${soloBlitzSession.playedAt.toEpochMilli()}}]}"""
        assertEquals(expected, json)

        // Mixed with pre-existing scenarios, so an older-shaped record next to it is unaffected.
        val sessions = listOf(soloConquestSession, soloBlitzSession, forTheCouncilSession)
        val decoded = BackupCodec.decode(BackupCodec.encode(sessions, favoriteSiteIds = emptyList(), exportedAt))
        assertIs<BackupDecodeResult.Success>(decoded)
        assertEquals(sessions, decoded.sessions)
        assertIs<SoloBlitzScoringInput>(decoded.sessions[1].input)
    }

    @Test
    fun `encode then decode round-trips every field of structurally different sessions`() {
        val sessions = listOf(soloConquestSession, forTheCouncilSession)

        val decoded = BackupCodec.decode(
            BackupCodec.encode(sessions, favoriteSiteIds = emptyList(), Instant.parse("2026-08-01T00:00:00Z")),
        )

        assertIs<BackupDecodeResult.Success>(decoded)
        assertEquals(sessions, decoded.sessions)
    }

    @Test
    fun `encode of empty history round-trips to an empty session list`() {
        val decoded = BackupCodec.decode(
            BackupCodec.encode(emptyList(), favoriteSiteIds = emptyList(), Instant.parse("2026-08-01T00:00:00Z")),
        )

        assertIs<BackupDecodeResult.Success>(decoded)
        assertEquals(emptyList(), decoded.sessions)
        assertEquals(emptyList(), decoded.favoriteSiteIds)
    }

    @Test
    fun `decode returns Malformed for text that is not a backup document`() {
        assertIs<BackupDecodeResult.Malformed>(BackupCodec.decode("this is not json"))
        assertIs<BackupDecodeResult.Malformed>(BackupCodec.decode("""{"unrelated":123}"""))
    }

    @Test
    fun `decode refuses a backup whose formatVersion is newer than this build understands`() {
        // A well-formed envelope, but stamped with a future format version - restoring it could
        // silently mis-parse fields this build doesn't know about, so it must be refused outright.
        val future = """{"formatVersion":999,"exportedAtEpochMillis":0,"records":[]}"""

        val result = BackupCodec.decode(future)

        assertIs<BackupDecodeResult.UnsupportedVersion>(result)
        assertEquals(999, result.version)
    }

    @Test
    fun `decode reports UnsupportedVersion even when a newer file adds unknown fields`() {
        // The realistic newer-format case: a future version bumps formatVersion *and* adds fields.
        // The version gate must fire (UnsupportedVersion) rather than the strict parser choking on
        // the unknown fields first and returning Malformed - otherwise the version stamp would be
        // useless for exactly the situation it exists for. (The records:[] test above can't catch
        // this, since with no records there are no new fields for the strict parse to trip over.)
        val futureWithNewFields = """{"formatVersion":6,"exportedAtEpochMillis":0,"newTopLevelField":true,"records":[""" +
            """{"scenario":"for_the_council","knight":"NOROWAS","playerName":null,""" +
            """"input":{"type":"for_the_council","questPoints":1,"reputationTrackSpaceName":"NEGATIVE_X"},""" +
            """"score":0,"outcome":"LOST","playedAtEpochMillis":0,"newRecordField":42}]}"""

        val result = BackupCodec.decode(futureWithNewFields)

        assertIs<BackupDecodeResult.UnsupportedVersion>(result)
        assertEquals(6, result.version)
    }

    @Test
    fun `decode returns Malformed when a record references an unknown knight`() {
        // Structurally valid JSON, but "NONEXISTENT" is not a Knight - mapping it back to the domain
        // would throw, so the whole file is rejected rather than crashing (or partially restoring).
        val badKnight = """{"formatVersion":1,"exportedAtEpochMillis":0,"records":[""" +
            """{"scenario":"for_the_council","knight":"NONEXISTENT","playerName":null,""" +
            """"input":{"type":"for_the_council","questPoints":1,"reputationTrackSpaceName":"NEGATIVE_X"},""" +
            """"score":0,"outcome":"LOST","playedAtEpochMillis":0}]}"""

        assertIs<BackupDecodeResult.Malformed>(BackupCodec.decode(badKnight))
    }

    @Test
    fun `decode returns Malformed when a record references an unknown scenario`() {
        // Same as the unknown-knight case but for the scenario id, which resolves via a different
        // path (Scenario.fromId's entries.first {}, throwing NoSuchElementException not
        // IllegalArgumentException) - so this guards that the codec catches that variant too.
        val badScenario = """{"formatVersion":1,"exportedAtEpochMillis":0,"records":[""" +
            """{"scenario":"not_a_scenario","knight":"NOROWAS","playerName":null,""" +
            """"input":{"type":"for_the_council","questPoints":1,"reputationTrackSpaceName":"NEGATIVE_X"},""" +
            """"score":0,"outcome":"LOST","playedAtEpochMillis":0}]}"""

        assertIs<BackupDecodeResult.Malformed>(BackupCodec.decode(badScenario))
    }

    @Test
    fun `decode returns Malformed when a record's input is an unknown scoring-input type`() {
        // Issue #392: a same-version file whose record uses a scoring-input subtype this build
        // doesn't have (e.g. a scenario a newer build added) is refused as a whole - never a crash,
        // and never a partial restore that would drop that game while wiping local history.
        val badInput = """{"formatVersion":1,"exportedAtEpochMillis":0,"records":[""" +
            """{"scenario":"for_the_council","knight":"NOROWAS","playerName":null,""" +
            """"input":{"type":"input_from_a_newer_build","questPoints":1},""" +
            """"score":0,"outcome":"LOST","playedAtEpochMillis":0}]}"""

        assertIs<BackupDecodeResult.Malformed>(BackupCodec.decode(badInput))
    }

    // --- Favorites in the backup (issue #236, format version 2) ---

    @Test
    fun `encode writes favoriteSiteIds after records in the documented wire format`() {
        val exportedAt = Instant.parse("2026-08-01T00:00:00Z")

        val json = BackupCodec.encode(
            listOf(forTheCouncilSession),
            favoriteSiteIds = listOf("keep", "village"),
            exportedAt,
        )

        // Independently hand-derived: same envelope as the version-2 test above, with favoriteSiteIds
        // appended as the last top-level field (its declaration order in BackupDocument), preserving
        // the given id order. Pins the format so the round-trip below isn't self-referential.
        val expected = """{"formatVersion":5,"exportedAtEpochMillis":${exportedAt.toEpochMilli()},""" +
            """"records":[{"scenario":"for_the_council","knight":"NOROWAS","playerName":null,""" +
            """"input":{"type":"for_the_council","questPoints":12,""" +
            """"reputationTrackSpaceName":"NEGATIVE_X"},"score":2,"outcome":"LOST",""" +
            """"playedAtEpochMillis":${forTheCouncilSession.playedAt.toEpochMilli()}}],""" +
            """"favoriteSiteIds":["keep","village"]}"""
        assertEquals(expected, json)
    }

    @Test
    fun `encode then decode round-trips favorites alongside sessions`() {
        val sessions = listOf(soloConquestSession, forTheCouncilSession)
        val favorites = listOf("village", "keep")

        val decoded = BackupCodec.decode(
            BackupCodec.encode(sessions, favoriteSiteIds = favorites, Instant.parse("2026-08-01T00:00:00Z")),
        )

        assertIs<BackupDecodeResult.Success>(decoded)
        assertEquals(sessions, decoded.sessions)
        // Independently expected: exactly the ids passed in, in the same order.
        assertEquals(favorites, decoded.favoriteSiteIds)
    }

    @Test
    fun `decode of a version-1 file with no favoriteSiteIds yields empty favorites`() {
        // A pre-#236 backup: format version 1, no favoriteSiteIds key at all. Version 1 <= this build's
        // 2, so it strict-parses, and the missing field falls back to its empty default - a clean
        // upgrade read, not a Malformed rejection.
        val v1File = """{"formatVersion":1,"exportedAtEpochMillis":0,"records":[""" +
            """{"scenario":"for_the_council","knight":"NOROWAS","playerName":null,""" +
            """"input":{"type":"for_the_council","questPoints":1,"reputationTrackSpaceName":"NEGATIVE_X"},""" +
            """"score":0,"outcome":"LOST","playedAtEpochMillis":0}]}"""

        val result = BackupCodec.decode(v1File)

        assertIs<BackupDecodeResult.Success>(result)
        assertEquals(1, result.sessions.size)
        assertEquals(emptyList(), result.favoriteSiteIds)
    }

    @Test
    fun `decode of a version-2 file whose inputs have no unusedFactionTokens key loads them as 0`() {
        // A pre-#377 backup: format version 2, Solo Conquest input without the unusedFactionTokens
        // key. 2 <= this build's version, so it strict-parses and the field falls back to 0.
        val v2File = """{"formatVersion":2,"exportedAtEpochMillis":0,"records":[""" +
            """{"scenario":"solo_conquest","knight":"ARYTHEA","playerName":"Guy",""" +
            """"input":{"type":"solo_conquest","fame":72,"standardAchievements":{""" +
            """"spellsInDeck":3,"advancedActionsInDeck":2,"units":[""" +
            """{"level":1,"healthyCount":1,"woundedCount":2},""" +
            """{"level":4,"healthyCount":2,"woundedCount":2}],""" +
            """"shieldsOnAdventureSites":5,"artifacts":4,"crystalsInInventory":7,""" +
            """"shieldsOnConquerSites":6,"woundsInDeck":3},"citiesConquered":2,""" +
            """"roundsFinishedEarly":1,"cardsRemainingInDummyDeck":8,"endOfRoundAnnounced":false,""" +
            """"questPoints":9},"score":216,"outcome":"WON","playedAtEpochMillis":${soloConquestSession.playedAt.toEpochMilli()}}]}"""

        val result = BackupCodec.decode(v2File)

        assertIs<BackupDecodeResult.Success>(result)
        // soloConquestSession was built without naming unusedFactionTokens, i.e. with 0.
        assertEquals(listOf(soloConquestSession), result.sessions)
        assertEquals(0, assertIs<SoloConquestScoringInput>(result.sessions.single().input).unusedFactionTokens)
    }

    @Test
    fun `decode of a version-3 file written before Solo Blitz existed still loads`() {
        // A pre-#382 backup: format version 3 (faction tokens, no Solo Blitz). 3 <= this build's
        // version, so it strict-parses unchanged.
        val v3File = """{"formatVersion":3,"exportedAtEpochMillis":0,"records":[""" +
            """{"scenario":"for_the_council","knight":"NOROWAS","playerName":null,""" +
            """"input":{"type":"for_the_council","questPoints":1,"reputationTrackSpaceName":"NEGATIVE_X"},""" +
            """"score":0,"outcome":"LOST","playedAtEpochMillis":0}]}"""

        val result = BackupCodec.decode(v3File)

        assertIs<BackupDecodeResult.Success>(result)
        assertEquals(1, result.sessions.size)
    }

    @Test
    fun `encode writes a non-zero unusedFactionTokens count into the input object`() {
        val withTokens = forTheCouncilSession.copy(
            scenario = Scenario.SoloConquest,
            input = (soloConquestSession.input as SoloConquestScoringInput).copy(unusedFactionTokens = 4),
        )

        val json = BackupCodec.encode(listOf(withTokens), favoriteSiteIds = emptyList(), Instant.parse("2026-08-01T00:00:00Z"))

        // Hand-derived: the new key is declared last in the DTO, so it follows questPoints.
        assertTrue(json.contains(""""questPoints":9,"unusedFactionTokens":4}"""), json)
        val decoded = BackupCodec.decode(json)
        assertIs<BackupDecodeResult.Success>(decoded)
        assertEquals(listOf(withTokens), decoded.sessions)
    }

    @Test
    fun `decode of a version-4 file whose Hidden Valley input has no questPoints key loads it as 0`() {
        // A pre-#420 backup: format version 4, Hidden Valley input written before that scenario had
        // a questPoints field. 4 <= this build's version, so it strict-parses and the field is 0.
        val v4File = """{"formatVersion":4,"exportedAtEpochMillis":0,"records":[""" +
            """{"scenario":"hidden_valley","knight":"GOLDYX","playerName":null,""" +
            """"input":{"type":"hidden_valley","fame":20,"standardAchievements":{""" +
            """"spellsInDeck":0,"advancedActionsInDeck":0,"units":[],""" +
            """"shieldsOnAdventureSites":0,"artifacts":0,"crystalsInInventory":0,""" +
            """"shieldsOnConquerSites":0,"woundsInDeck":0},"highPriestessDefeated":false,""" +
            """"roundsFinishedEarly":0,"cardsRemainingInDummyDeck":0,"endOfRoundAnnounced":true},""" +
            """"score":20,"outcome":"LOST","playedAtEpochMillis":0}]}"""

        val result = BackupCodec.decode(v4File)

        assertIs<BackupDecodeResult.Success>(result)
        val input = assertIs<HiddenValleyScoringInput>(result.sessions.single().input)
        assertEquals(0, input.questPoints)
        assertEquals(0, input.breakdown().single { it.label == "Greatest Quester" }.value)
        // Hand-derived: 20 Fame, nothing else scores, so the stored total still matches.
        assertEquals(20, input.score())
    }

    @Test
    fun `encode writes a non-zero questPoints count for a scenario that gained it`() {
        val session = ScoringSession.create(
            scenario = Scenario.HiddenValley,
            knight = Knight.GOLDYX,
            playerName = null,
            input = HiddenValleyScoringInput(
                fame = 20,
                standardAchievements = StandardAchievements(
                    spellsInDeck = 0,
                    advancedActionsInDeck = 0,
                    units = emptyList(),
                    shieldsOnAdventureSites = 0,
                    artifacts = 0,
                    crystalsInInventory = 0,
                    shieldsOnConquerSites = 0,
                    woundsInDeck = 0,
                ),
                highPriestessDefeated = false,
                roundsFinishedEarly = 0,
                cardsRemainingInDummyDeck = 0,
                endOfRoundAnnounced = true,
                questPoints = 7,
            ),
            playedAt = Instant.parse("2026-12-19T00:00:00Z"),
        )
        // Hand-derived: 20 Fame + 7 quest points; End of Round was announced, so no +5 = 27.
        assertEquals(27, session.score)

        val json = BackupCodec.encode(listOf(session), favoriteSiteIds = emptyList(), Instant.parse("2026-12-19T00:00:00Z"))

        // Declared last in the DTO (after unusedFactionTokens, omitted at 0), so it is the final key.
        assertTrue(json.contains(""""endOfRoundAnnounced":true,"questPoints":7}"""), json)
        val decoded = BackupCodec.decode(json)
        assertIs<BackupDecodeResult.Success>(decoded)
        assertEquals(listOf(session), decoded.sessions)
    }
}
