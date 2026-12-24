package com.fruvi.garden.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface WorldDao {
    // Recipes
    @Query("SELECT * FROM recipes") fun observeRecipes(): Flow<List<RecipeEntity>>
    @Query("SELECT * FROM recipes WHERE recipeId = :id") suspend fun recipe(id: String): RecipeEntity?
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertRecipe(e: RecipeEntity): Long
    @Query("UPDATE recipes SET timesMade = timesMade + 1 WHERE recipeId = :id") suspend fun incrementRecipe(id: String)
    @Query("SELECT COUNT(*) FROM recipes") suspend fun recipeCount(): Int

    // Missions
    @Query("SELECT * FROM missions WHERE dateKey = :date") fun observeMissions(date: String): Flow<List<MissionEntity>>
    @Query("SELECT * FROM missions WHERE dateKey = :date") suspend fun missions(date: String): List<MissionEntity>
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertMissions(list: List<MissionEntity>)
    @Query("UPDATE missions SET progress = MIN(:target, progress + :delta) WHERE dateKey = :date AND missionId = :id")
    suspend fun addMissionProgress(date: String, id: String, delta: Int, target: Int)
    @Query("UPDATE missions SET claimed = 1 WHERE dateKey = :date AND missionId = :id AND claimed = 0")
    suspend fun markClaimed(date: String, id: String): Int
    @Query("DELETE FROM missions WHERE dateKey < :beforeDate") suspend fun pruneMissions(beforeDate: String)

    // Achievements
    @Query("SELECT * FROM achievements") fun observeAchievements(): Flow<List<AchievementEntity>>
    @Query("SELECT id FROM achievements") suspend fun achievementIds(): List<String>
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertAchievement(e: AchievementEntity): Long

    // Garden
    @Query("SELECT * FROM garden_plots ORDER BY plotIndex") fun observePlots(): Flow<List<GardenPlotEntity>>
    @Query("SELECT * FROM garden_plots ORDER BY plotIndex") suspend fun plots(): List<GardenPlotEntity>
    @Query("SELECT * FROM garden_plots WHERE plotIndex = :index") suspend fun plot(index: Int): GardenPlotEntity?
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertPlots(list: List<GardenPlotEntity>)
    @Upsert suspend fun upsertPlot(e: GardenPlotEntity)

    // Decorations
    @Query("SELECT * FROM decorations") fun observeDecorations(): Flow<List<DecorationEntity>>
    @Query("SELECT COUNT(*) FROM decorations") suspend fun decorationCount(): Int
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertDecoration(e: DecorationEntity): Long
    @Query("UPDATE decorations SET placed = :placed WHERE id = :id") suspend fun setPlaced(id: String, placed: Boolean)

    // Learning
    @Query("SELECT * FROM learning_progress") fun observeLearning(): Flow<List<LearningProgressEntity>>
    @Query("SELECT * FROM learning_progress WHERE gameId = :game AND difficulty = :difficulty")
    suspend fun learning(game: String, difficulty: String): LearningProgressEntity?
    @Upsert suspend fun upsertLearning(e: LearningProgressEntity)

    @Query("DELETE FROM recipes") suspend fun clearRecipes()
    @Query("DELETE FROM missions") suspend fun clearMissions()
    @Query("DELETE FROM achievements") suspend fun clearAchievements()
    @Query("DELETE FROM garden_plots") suspend fun clearPlots()
    @Query("DELETE FROM decorations") suspend fun clearDecorations()
    @Query("DELETE FROM learning_progress") suspend fun clearLearning()
}
