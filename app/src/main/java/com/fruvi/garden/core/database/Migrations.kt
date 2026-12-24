package com.fruvi.garden.core.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Explicit migrations. Never use destructive fallback: player progress must survive updates.
 * v1 (Phase 1): player, stats, unlocked_fruits, reward_ledger, challenge_progress.
 * v2 (Phase 2/3): recipes, missions, achievements, garden_plots, decorations, learning_progress.
 */
object Migrations {
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `recipes` (`recipeId` TEXT NOT NULL, `discoveredAt` INTEGER NOT NULL, `timesMade` INTEGER NOT NULL, PRIMARY KEY(`recipeId`))")
            db.execSQL("CREATE TABLE IF NOT EXISTS `missions` (`dateKey` TEXT NOT NULL, `missionId` TEXT NOT NULL, `progress` INTEGER NOT NULL, `claimed` INTEGER NOT NULL, PRIMARY KEY(`dateKey`, `missionId`))")
            db.execSQL("CREATE TABLE IF NOT EXISTS `achievements` (`id` TEXT NOT NULL, `unlockedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
            db.execSQL("CREATE TABLE IF NOT EXISTS `garden_plots` (`plotIndex` INTEGER NOT NULL, `level` INTEGER NOT NULL, `fruitId` TEXT, `plantedAt` INTEGER NOT NULL, `boostMs` INTEGER NOT NULL, `wateredStage` INTEGER NOT NULL, PRIMARY KEY(`plotIndex`))")
            db.execSQL("CREATE TABLE IF NOT EXISTS `decorations` (`id` TEXT NOT NULL, `placed` INTEGER NOT NULL, PRIMARY KEY(`id`))")
            db.execSQL("CREATE TABLE IF NOT EXISTS `learning_progress` (`gameId` TEXT NOT NULL, `difficulty` TEXT NOT NULL, `bestCorrect` INTEGER NOT NULL, `bestTotal` INTEGER NOT NULL, `stars` INTEGER NOT NULL, `timesPlayed` INTEGER NOT NULL, PRIMARY KEY(`gameId`, `difficulty`))")
        }
    }

    val ALL: Array<Migration> = arrayOf(MIGRATION_1_2)
}
