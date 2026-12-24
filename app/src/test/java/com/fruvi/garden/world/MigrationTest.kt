package com.fruvi.garden.world

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.fruvi.garden.core.database.FruviDatabase
import com.fruvi.garden.core.database.Migrations
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class MigrationTest {
    private val dbName = "migration-test"

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), FruviDatabase::class.java)

    @Test fun `version 1 data survives migration to version 2`() = runTest {
        helper.createDatabase(dbName, 1).use { db ->
            db.execSQL("INSERT INTO player (id, name, avatarFruit, coins, xp, createdAt) VALUES (1, 'Kid', 'apple', 123, 456, 0)")
        }
        helper.runMigrationsAndValidate(dbName, 2, true, *Migrations.ALL).close()

        val room = Room.databaseBuilder(ApplicationProvider.getApplicationContext(), FruviDatabase::class.java, dbName)
            .addMigrations(*Migrations.ALL).allowMainThreadQueries().build()
        val player = room.progressDao().player()!!
        assertEquals(123L, player.coins)
        assertEquals(456L, player.xp)
        assertEquals(0, room.worldDao().recipeCount())
        room.close()
    }
}
