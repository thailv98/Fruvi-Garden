package com.fruvi.garden.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Added in schema v2. */
@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey val recipeId: String,
    val discoveredAt: Long,
    val timesMade: Int,
)

@Entity(tableName = "missions", primaryKeys = ["dateKey", "missionId"])
data class MissionEntity(
    val dateKey: String,
    val missionId: String,
    val progress: Int,
    val claimed: Boolean,
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val unlockedAt: Long,
)

@Entity(tableName = "garden_plots")
data class GardenPlotEntity(
    @PrimaryKey val plotIndex: Int,
    val level: Int,
    val fruitId: String?,
    val plantedAt: Long,
    val boostMs: Long,
    /** Highest growth stage ordinal that has already been watered (-1 = none). */
    val wateredStage: Int,
)

@Entity(tableName = "decorations")
data class DecorationEntity(
    @PrimaryKey val id: String,
    val placed: Boolean,
)

@Entity(tableName = "learning_progress", primaryKeys = ["gameId", "difficulty"])
data class LearningProgressEntity(
    val gameId: String,
    val difficulty: String,
    val bestCorrect: Int,
    val bestTotal: Int,
    val stars: Int,
    val timesPlayed: Int,
)
