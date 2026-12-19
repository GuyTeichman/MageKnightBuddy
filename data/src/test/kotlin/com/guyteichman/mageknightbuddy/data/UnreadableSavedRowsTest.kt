package com.guyteichman.mageknightbuddy.data

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.guyteichman.mageknightbuddy.domain.EnemyAttack
import com.guyteichman.mageknightbuddy.domain.EnemyPickerSession
import com.guyteichman.mageknightbuddy.domain.EnemyToken
import com.guyteichman.mageknightbuddy.domain.Expansion
import com.guyteichman.mageknightbuddy.domain.DummyPlayerSession
import com.guyteichman.mageknightbuddy.domain.Knight
import com.guyteichman.mageknightbuddy.domain.ProxyPlayerSession
import com.guyteichman.mageknightbuddy.domain.RaceLevel
import com.guyteichman.mageknightbuddy.domain.Scenario
import com.guyteichman.mageknightbuddy.domain.ScoringSession
import com.guyteichman.mageknightbuddy.domain.SoloConquestScoringInput
import com.guyteichman.mageknightbuddy.domain.StandardAchievements
import com.guyteichman.mageknightbuddy.domain.TokenPileId
import com.guyteichman.mageknightbuddy.domain.UnitTally
import com.guyteichman.mageknightbuddy.domain.VolkareSession
import java.io.File
import java.time.Instant
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

/**
 * Issue #392: a row saved by a newer build (an unknown scenario id, an unknown sealed subtype, an
 * extra JSON key) or a corrupt row must never crash a loader. Each test writes a hand-edited row
 * straight through the DAO - the way a newer build's save would look to this build - then loads it
 * through the repository the app uses.
 */
class UnreadableSavedRowsTest {
    private lateinit var database: MageKnightBuddyDatabase
    private lateinit var dbFile: File

    @BeforeTest
    fun setUp() {
        dbFile = File.createTempFile("test-unreadable-rows", ".db")
        database = Room.databaseBuilder<MageKnightBuddyDatabase>(name = dbFile.absolutePath)
            .setDriver(BundledSQLiteDriver())
            .build()
    }

    @AfterTest
    fun tearDown() {
        database.close()
        dbFile.delete()
    }

    /**
     * Adds a key no build has ever written as the first key of the first JSON object in this string
     * (handling an empty `{}` too). Putting it *before* a sealed type's `"type"` discriminator also
     * checks that the discriminator doesn't have to come first.
     */
    private fun String.withUnknownKey(): String {
        val open = indexOf('{')
        if (open < 0) return this
        val key = "\"keyFromANewerBuild\":true"
        val separator = if (getOrNull(open + 1) == '}') "" else ","
        return substring(0, open + 1) + key + separator + substring(open + 1)
    }

    private fun soloConquestGame(fame: Int, playedAt: String) = ScoringSession.create(
        scenario = Scenario.SoloConquest,
        knight = Knight.GOLDYX,
        playerName = "Guy",
        input = SoloConquestScoringInput(
            fame = fame,
            standardAchievements = StandardAchievements(
                spellsInDeck = 0,
                advancedActionsInDeck = 0,
                units = (1..4).map { level -> UnitTally(level = level, healthyCount = 0, woundedCount = 0) },
                shieldsOnAdventureSites = 0,
                artifacts = 0,
                crystalsInInventory = 0,
                shieldsOnConquerSites = 0,
                woundsInDeck = 0,
            ),
            citiesConquered = 1,
            roundsFinishedEarly = 0,
            cardsRemainingInDummyDeck = 0,
            endOfRoundAnnounced = true,
            questPoints = 0,
        ),
        playedAt = Instant.parse(playedAt),
    )

    // --- Scoreboard (multi-row) ---

    @Test
    fun `getAll skips a game with an unknown scenario id but still loads the valid games next to it`() = runTest {
        val dao = database.scoringSessionDao()
        val repository = ScoringSessionRepository(dao)
        val before = soloConquestGame(fame = 10, playedAt = "2026-07-18T10:00:00Z")
        val after = soloConquestGame(fame = 20, playedAt = "2026-07-20T10:00:00Z")
        repository.save(before)
        dao.insert(soloConquestGame(fame = 15, playedAt = "2026-07-19T10:00:00Z").toEntity().copy(scenario = "scenario-from-a-newer-build"))
        repository.save(after)

        val loaded = repository.getAll().first().map { it.session }

        // The two readable games, newest first (the DAO's ORDER BY), and nothing for the bad one.
        assertEquals(listOf(after, before), loaded)
        assertEquals(listOf(after, before), repository.exportAll().sortedByDescending { it.playedAt })
        // The unreadable row is kept, so a later build that knows the scenario can show it again.
        assertEquals(3, dao.getAllOnce().size)
    }

    @Test
    fun `getAll skips a game whose input is an unknown scoring-input subtype`() = runTest {
        val dao = database.scoringSessionDao()
        val repository = ScoringSessionRepository(dao)
        val good = soloConquestGame(fame = 10, playedAt = "2026-07-18T10:00:00Z")
        repository.save(good)
        dao.insert(
            good.toEntity().copy(inputJson = """{"type":"scoring_input_from_a_newer_build","fame":3}"""),
        )

        assertEquals(listOf(good), repository.getAll().first().map { it.session })
        assertEquals(2, dao.getAllOnce().size)
    }

    @Test
    fun `getAll skips a game with an unknown knight, unknown outcome, or a malformed payload`() = runTest {
        val dao = database.scoringSessionDao()
        val repository = ScoringSessionRepository(dao)
        val good = soloConquestGame(fame = 10, playedAt = "2026-07-18T10:00:00Z")
        repository.save(good)
        dao.insert(good.toEntity().copy(knight = "KNIGHT_FROM_A_NEWER_BUILD"))
        dao.insert(good.toEntity().copy(outcome = "OUTCOME_FROM_A_NEWER_BUILD"))
        dao.insert(good.toEntity().copy(inputJson = "not json at all"))

        assertEquals(listOf(good), repository.getAll().first().map { it.session })
        assertEquals(listOf(good), repository.exportAll())
    }

    @Test
    fun `getAll ignores an unknown key inside a game's saved input`() = runTest {
        val dao = database.scoringSessionDao()
        val repository = ScoringSessionRepository(dao)
        val game = soloConquestGame(fame = 42, playedAt = "2026-07-18T10:00:00Z")
        val entity = game.toEntity()
        val withExtraKey = entity.inputJson.withUnknownKey()
        assertNotEquals(entity.inputJson, withExtraKey) // precondition: the key really went in
        dao.insert(entity.copy(inputJson = withExtraKey))

        val loaded = repository.getAll().first().single().session

        assertEquals(game, loaded)
        // Hand-checked against the fixture rather than read back off the code: 42 Fame survived the decode.
        assertEquals(42, (loaded.input as SoloConquestScoringInput).fame)
    }

    // --- Backup export (issue #422) ---

    @Test
    fun `exportForBackup counts the games it had to leave out`() = runTest {
        val dao = database.scoringSessionDao()
        val repository = ScoringSessionRepository(dao)
        val older = soloConquestGame(fame = 10, playedAt = "2026-07-18T10:00:00Z")
        val newer = soloConquestGame(fame = 20, playedAt = "2026-07-20T10:00:00Z")
        repository.save(older)
        repository.save(newer)
        // Three rows this build can't read, each broken a different way.
        dao.insert(older.toEntity().copy(scenario = "scenario-from-a-newer-build"))
        dao.insert(older.toEntity().copy(knight = "KNIGHT_FROM_A_NEWER_BUILD"))
        dao.insert(older.toEntity().copy(inputJson = "not json at all"))

        val export = repository.exportForBackup()

        // Counted by hand from the five inserts above: 2 readable, 3 not.
        assertEquals(listOf(newer, older), export.sessions)
        assertEquals(3, export.unreadableCount)
        // Exporting only reads: all five rows are still in the table.
        assertEquals(5, dao.getAllOnce().size)
    }

    @Test
    fun `exportForBackup reports nothing left out when every game is readable`() = runTest {
        val repository = ScoringSessionRepository(database.scoringSessionDao())
        val game = soloConquestGame(fame = 10, playedAt = "2026-07-18T10:00:00Z")
        repository.save(game)

        val export = repository.exportForBackup()

        assertEquals(listOf(game), export.sessions)
        assertEquals(0, export.unreadableCount)
    }

    @Test
    fun `exportForBackup on an empty history is empty with nothing left out`() = runTest {
        val export = ScoringSessionRepository(database.scoringSessionDao()).exportForBackup()

        assertEquals(emptyList(), export.sessions)
        assertEquals(0, export.unreadableCount)
    }

    // --- Volkare (single slot) ---

    @Test
    fun `Volkare restore ignores an unknown key on a saved log event`() = runTest {
        // The case that crashed an older build in the wild: a Frenzy event carrying a key
        // (cityRevealed) that build didn't have. Any event works the same way, so use the first one.
        val dao = database.volkareSessionDao()
        val repository = VolkareSessionRepository(dao)
        val session = VolkareSession.start(Scenario.VolkaresReturn, RaceLevel.FAIR)
        val entity = session.toEntity(updatedAt = 1_000L)
        val withExtraKey = entity.logJson.withUnknownKey()
        assertNotEquals(entity.logJson, withExtraKey)
        dao.upsert(entity.copy(logJson = withExtraKey))

        assertEquals(session, repository.restore())
        assertEquals(1_000L, repository.updatedAt())
        assertFalse(repository.hasUnreadableSave())
    }

    @Test
    fun `Volkare restore returns null for an unknown scenario id, keeps the row, and reports it unreadable`() = runTest {
        val dao = database.volkareSessionDao()
        val repository = VolkareSessionRepository(dao)
        val entity = VolkareSession.start(Scenario.VolkaresReturn, RaceLevel.FAIR).toEntity(updatedAt = 1_000L)
        dao.upsert(entity.copy(scenario = "scenario-from-a-newer-build"))

        assertNull(repository.restore())
        // An unreadable save must not look like a resumable one (Restore Game compares updatedAt()).
        assertNull(repository.updatedAt())
        assertTrue(repository.hasUnreadableSave())
        assertNotNull(dao.get())
    }

    @Test
    fun `Volkare restore returns null for an unknown log event subtype`() = runTest {
        val dao = database.volkareSessionDao()
        val repository = VolkareSessionRepository(dao)
        val entity = VolkareSession.start(Scenario.VolkaresReturn, RaceLevel.FAIR).toEntity(updatedAt = 1_000L)
        dao.upsert(entity.copy(logJson = """[{"type":"event_from_a_newer_build","round":1}]"""))

        assertNull(repository.restore())
        assertTrue(repository.hasUnreadableSave())
    }

    // --- Dummy Player (single slot) ---

    @Test
    fun `Dummy Player restore ignores an unknown key and rejects an unknown scenario id`() = runTest {
        val dao = database.dummyPlayerSessionDao()
        val repository = DummyPlayerSessionRepository(dao)
        val session = DummyPlayerSession.start(Knight.GOLDYX)
        val entity = session.toEntity(updatedAt = 1_000L)
        val withExtraKey = entity.tacticStateJson.withUnknownKey()
        assertNotEquals(entity.tacticStateJson, withExtraKey)

        dao.upsert(entity.copy(tacticStateJson = withExtraKey))
        assertEquals(session, repository.restore())

        dao.upsert(entity.copy(scenario = "scenario-from-a-newer-build"))
        assertNull(repository.restore())
        assertNull(repository.updatedAt())
        assertNotNull(dao.get())
    }

    @Test
    fun `Dummy Player restore returns null for an unknown knight`() = runTest {
        val dao = database.dummyPlayerSessionDao()
        val repository = DummyPlayerSessionRepository(dao)
        val entity = DummyPlayerSession.start(Knight.GOLDYX).toEntity(updatedAt = 1_000L)
        dao.upsert(entity.copy(knight = "KNIGHT_FROM_A_NEWER_BUILD"))

        assertNull(repository.restore())
        assertTrue(repository.hasUnreadableSave())
    }

    // --- Proxy Player (single slot) ---

    @Test
    fun `Proxy Player restore ignores an unknown key and rejects an unknown knight`() = runTest {
        val dao = database.proxyPlayerSessionDao()
        val repository = ProxyPlayerSessionRepository(dao)
        val session = ProxyPlayerSession.start(Knight.CORAL)
        val entity = session.toEntity(updatedAt = 1_000L)
        val withExtraKey = entity.tacticStateJson.withUnknownKey()
        assertNotEquals(entity.tacticStateJson, withExtraKey)

        dao.upsert(entity.copy(tacticStateJson = withExtraKey))
        assertEquals(session, repository.restore())

        dao.upsert(entity.copy(knight = "KNIGHT_FROM_A_NEWER_BUILD"))
        assertNull(repository.restore())
        assertTrue(repository.hasUnreadableSave())
        assertNotNull(dao.get())
    }

    // --- Enemy Picker (single slot) ---

    private val orc = EnemyToken(id = "orc_a", name = "Orc A", pile = TokenPileId.GREEN, expansion = Expansion.BASE, copies = 2, armor = 3, fame = 2, attacks = listOf(EnemyAttack(4)))
    private val noShuffle: (List<String>) -> List<String> = { it }

    @Test
    fun `Enemy Picker restore ignores an unknown key on a Draw Log entry`() = runTest {
        val dao = database.enemyPickerSessionDao()
        val repository = EnemyPickerSessionRepository(dao)
        val session = EnemyPickerSession.start(listOf(orc), shuffle = noShuffle)
            .draw(mapOf(TokenPileId.GREEN to 1), batchId = 7L, shuffle = noShuffle)
        val entity = session.toEntity(updatedAt = 1_000L)
        val withExtraKey = entity.drawLogJson.withUnknownKey()
        assertNotEquals(entity.drawLogJson, withExtraKey)
        dao.upsert(entity.copy(drawLogJson = withExtraKey))

        val restored = repository.restore()

        assertEquals(session, restored)
        assertEquals("orc_a", restored?.drawLog?.single()?.tokenId)
    }

    @Test
    fun `Enemy Picker restore returns null for a malformed Draw Log, keeping the row`() = runTest {
        val dao = database.enemyPickerSessionDao()
        val repository = EnemyPickerSessionRepository(dao)
        val entity = EnemyPickerSession.start(listOf(orc), shuffle = noShuffle).toEntity(updatedAt = 1_000L)
        dao.upsert(entity.copy(drawLogJson = """[{"tokenId":"orc_a","pile":"PILE_FROM_A_NEWER_BUILD","batchId":1}]"""))

        assertNull(repository.restore())
        assertTrue(repository.hasUnreadableSave())
        assertNotNull(dao.get())
    }

    // --- Score Calculator draft (single slot) ---

    @Test
    fun `Score Calculator draft restore returns null for a malformed payload`() = runTest {
        val dao = database.scoreCalculatorDraftDao()
        val repository = ScoreCalculatorDraftRepository(dao)
        dao.upsert(ScoreCalculatorDraftEntity(fieldsJson = "[not a map", updatedAt = 1_000L))

        assertNull(repository.restore())
        assertTrue(repository.hasUnreadableSave())
    }

    @Test
    fun `hasUnreadableSave is false when nothing has been saved`() = runTest {
        assertFalse(VolkareSessionRepository(database.volkareSessionDao()).hasUnreadableSave())
    }
}
