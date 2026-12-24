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
        RecipeEntity::class,
        MissionEntity::class,
        AchievementEntity::class,
        GardenPlotEntity::class,
        DecorationEntity::class,
        LearningProgressEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class FruviDatabase : RoomDatabase() {
    abstract fun progressDao(): ProgressDao
    abstract fun worldDao(): WorldDao

    companion object {
        const val NAME = "fruvi_garden.db"

        fun build(context: Context): FruviDatabase =
            Room.databaseBuilder(context.applicationContext, FruviDatabase::class.java, NAME)
                .addMigrations(*Migrations.ALL)
                .build()
    }
}
