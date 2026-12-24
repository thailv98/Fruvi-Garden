package com.fruvi.garden.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PlayerEntity::class,
        StatEntity::class,
        UnlockedFruitEntity::class,
        RewardLedgerEntity::class,
        ChallengeProgressEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class FruviDatabase : RoomDatabase() {
    abstract fun progressDao(): ProgressDao

    companion object {
        const val NAME = "fruvi_garden.db"

        fun build(context: Context): FruviDatabase =
            Room.databaseBuilder(context.applicationContext, FruviDatabase::class.java, NAME)
                .addMigrations(*Migrations.ALL)
                .build()
    }
}
