package com.guyteichman.mageknightbuddy.ui.enemypicker

import com.guyteichman.mageknightbuddy.data.EnemyPickerSessionDao
import com.guyteichman.mageknightbuddy.data.EnemyPickerSessionEntity

/** An in-memory [EnemyPickerSessionDao] for ViewModel tests - the Enemy Picker counterpart to `FakeVolkareSessionDao`. */
class FakeEnemyPickerSessionDao : EnemyPickerSessionDao {
    private var stored: EnemyPickerSessionEntity? = null

    override suspend fun upsert(entity: EnemyPickerSessionEntity) {
        stored = entity
    }

    override suspend fun get(): EnemyPickerSessionEntity? = stored

    override suspend fun getUpdatedAt(): Long? = stored?.updatedAt
}
