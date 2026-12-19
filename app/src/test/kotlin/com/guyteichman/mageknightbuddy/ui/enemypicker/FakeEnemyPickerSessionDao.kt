package com.guyteichman.mageknightbuddy.ui.enemypicker

import com.guyteichman.mageknightbuddy.data.EnemyPickerSessionDao
import com.guyteichman.mageknightbuddy.data.EnemyPickerSessionEntity

/**
 * An in-memory [EnemyPickerSessionDao] for ViewModel tests - the Enemy Picker counterpart to
 * `FakeVolkareSessionDao`. [row] is the single saved row: a test may pass a starting row (e.g. an
 * unreadable one) and read it back afterwards to see what the ViewModel saved.
 */
class FakeEnemyPickerSessionDao(var row: EnemyPickerSessionEntity? = null) : EnemyPickerSessionDao {
    override suspend fun upsert(entity: EnemyPickerSessionEntity) {
        row = entity
    }

    override suspend fun get(): EnemyPickerSessionEntity? = row

    override suspend fun getUpdatedAt(): Long? = row?.updatedAt
}
