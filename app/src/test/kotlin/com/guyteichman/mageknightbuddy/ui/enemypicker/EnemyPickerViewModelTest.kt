package com.guyteichman.mageknightbuddy.ui.enemypicker

import com.guyteichman.mageknightbuddy.data.EnemyPickerSessionDao
import com.guyteichman.mageknightbuddy.data.EnemyPickerSessionEntity
import com.guyteichman.mageknightbuddy.data.EnemyPickerSessionRepository
import com.guyteichman.mageknightbuddy.domain.EnemyAttack
import com.guyteichman.mageknightbuddy.domain.EnemyToken
import com.guyteichman.mageknightbuddy.domain.Expansion
import com.guyteichman.mageknightbuddy.domain.TokenPileId
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

/** In-memory single-row stand-in for the Room DAO, so the ViewModel can be tested on the plain JVM. */
private class FakeEnemyPickerSessionDao(var row: EnemyPickerSessionEntity? = null) : EnemyPickerSessionDao {
    override suspend fun upsert(entity: EnemyPickerSessionEntity) {
        row = entity
    }

    override suspend fun get(): EnemyPickerSessionEntity? = row

    override suspend fun getUpdatedAt(): Long? = row?.updatedAt
}

@OptIn(ExperimentalCoroutinesApi::class)
class EnemyPickerViewModelTest {

    private val orc = EnemyToken(id = "orc_a", name = "Orc A", pile = TokenPileId.GREEN, expansion = Expansion.BASE, copies = 2, armor = 3, fame = 2, attacks = listOf(EnemyAttack(4)))

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(dao: FakeEnemyPickerSessionDao) = EnemyPickerViewModel(
        EnemyPickerSessionRepository(dao),
        catalogue = listOf(orc),
        ruinCatalogue = emptyList(),
        possessedCatalogue = emptyList(),
        factionRewardCatalogue = emptyList(),
    )

    @Test
    fun `opening the tab with no save creates and persists a fresh session`() = runTest {
        val dao = FakeEnemyPickerSessionDao()

        val viewModel = viewModel(dao)
        advanceUntilIdle()

        assertNotNull(viewModel.session)
        assertNotNull(dao.row)
    }

    @Test
    fun `opening the tab over a save this build can't read shows a fresh session without overwriting the save`() = runTest {
        // A row a newer build might write: a Draw Log entry naming a pile this build doesn't have.
        val unreadable = EnemyPickerSessionEntity(
            drawWithReplacement = false,
            tokenSetJson = """["BASE"]""",
            pilesJson = "{}",
            drawLogJson = """[{"tokenId":"x","pile":"PILE_FROM_A_NEWER_BUILD","batchId":1}]""",
            updatedAt = 1_000L,
        )
        val dao = FakeEnemyPickerSessionDao(unreadable)

        val viewModel = viewModel(dao)
        advanceUntilIdle()

        assertNotNull(viewModel.session)
        assertEquals(unreadable, dao.row)
    }
}
