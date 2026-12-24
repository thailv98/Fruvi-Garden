package com.fruvi.garden.data.repository

import androidx.room.withTransaction
import com.fruvi.garden.core.common.TimeProvider
import com.fruvi.garden.core.database.AchievementEntity
import com.fruvi.garden.core.database.DecorationEntity
import com.fruvi.garden.core.database.FruviDatabase
import com.fruvi.garden.core.database.GardenPlotEntity
import com.fruvi.garden.core.database.LearningProgressEntity
import com.fruvi.garden.core.database.MissionEntity
import com.fruvi.garden.core.database.RecipeEntity
import com.fruvi.garden.core.gameengine.RewardRules
import com.fruvi.garden.domain.catalog.AchievementCatalog
import com.fruvi.garden.domain.catalog.DecorationCatalog
import com.fruvi.garden.domain.catalog.FruitCatalog
import com.fruvi.garden.domain.catalog.MissionCatalog
import com.fruvi.garden.domain.catalog.RecipeCatalog
import com.fruvi.garden.domain.model.AchievementCondition
import com.fruvi.garden.domain.model.AchievementDef
import com.fruvi.garden.domain.model.DailyMission
import com.fruvi.garden.domain.model.GardenPlot
import com.fruvi.garden.domain.model.GardenRules
import com.fruvi.garden.domain.model.PlantStage
import com.fruvi.garden.domain.model.RecipeDef
import com.fruvi.garden.domain.model.Reward
import com.fruvi.garden.domain.model.Stat
import com.fruvi.garden.domain.repository.ProgressRepository
import com.fruvi.garden.domain.repository.PurchaseResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

// region Smoothies
enum class BlendError { TOO_FEW, TOO_MANY, DUPLICATE, LOCKED_FRUIT, UNKNOWN_FRUIT }

sealed interface BlendOutcome {
    data class Success(
        val recipe: RecipeDef?,
        val firstDiscovery: Boolean,
        val reward: Reward,
        val newlyGranted: Boolean,
    ) : BlendOutcome
    data class Invalid(val error: BlendError) : BlendOutcome
}

object SmoothieRules {
    const val MIN_INGREDIENTS = 2
    const val MAX_INGREDIENTS = 5

    fun validate(ingredients: List<String>, unlocked: Set<String>): BlendError? = when {
        ingredients.size < MIN_INGREDIENTS -> BlendError.TOO_FEW
        ingredients.size > MAX_INGREDIENTS -> BlendError.TOO_MANY
        ingredients.toSet().size != ingredients.size -> BlendError.DUPLICATE
        ingredients.any { FruitCatalog.byId(it) == null } -> BlendError.UNKNOWN_FRUIT
        ingredients.any { it !in unlocked } -> BlendError.LOCKED_FRUIT
        else -> null
    }
}

class SmoothieRepository(
    private val db: FruviDatabase,
    private val progress: ProgressRepository,
    private val time: TimeProvider,
) {
    private val dao = db.worldDao()

    /** recipeId -> times made */
    val discovered: Flow<Map<String, Int>> =
        dao.observeRecipes().map { list -> list.associate { it.recipeId to it.timesMade } }.distinctUntilChanged()

    suspend fun discoveredCount(): Int = dao.recipeCount()

    /** Blends once per [sessionId]; repeated calls (e.g. after process death) never re-grant rewards. */
    suspend fun blend(sessionId: String, ingredients: List<String>): BlendOutcome {
        val error = SmoothieRules.validate(ingredients, progress.currentUnlocked())
        if (error != null) return BlendOutcome.Invalid(error)
        val recipe = RecipeCatalog.match(ingredients)
        val key = "smoothie:$sessionId"
        if (progress.isGranted(key)) {
            return BlendOutcome.Success(recipe, false, Reward(0, 0), newlyGranted = false)
        }
        var first = false
        var granted = false
        var reward = Reward(0, 0)
        db.withTransaction {
            if (recipe != null) {
                first = dao.insertRecipe(RecipeEntity(recipe.id, time.nowMillis(), 0)) != -1L
                dao.incrementRecipe(recipe.id)
            }
            reward = RewardRules.smoothie(ingredients.size, recipe != null, first)
            granted = progress.grantOnce(key, reward)
        }
        return BlendOutcome.Success(recipe, first, reward, granted)
    }
}
// endregion

// region Missions
class MissionRepository(
    private val db: FruviDatabase,
    private val progress: ProgressRepository,
    private val time: TimeProvider,
) {
    private val dao = db.worldDao()

    fun observeToday(dateKey: String): Flow<List<DailyMission>> = dao.observeMissions(dateKey).map { rows ->
        rows.mapNotNull { r -> MissionCatalog.byId(r.missionId)?.let { DailyMission(it, r.dateKey, r.progress, r.claimed) } }
            .sortedBy { m -> MissionCatalog.missionsFor(dateKey).indexOfFirst { it.id == m.def.id } }
    }.distinctUntilChanged()

    /** Creates today's missions if needed. Uses the current local date, so a time-zone change simply maps to that day. */
    suspend fun ensureToday(): String {
        val today = time.todayKey()
        dao.insertMissions(MissionCatalog.missionsFor(today).map { MissionEntity(today, it.id, 0, false) })
        return today
    }

    suspend fun onStat(stat: Stat, delta: Long) {
        if (delta <= 0) return
        val today = ensureToday()
        MissionCatalog.missionsFor(today).filter { it.type.stat == stat }.forEach {
            dao.addMissionProgress(today, it.id, delta.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(), it.target)
        }
    }

    /** Claims a completed mission of the current day exactly once. */
    suspend fun claim(missionId: String): Boolean {
        val today = ensureToday()
        val def = MissionCatalog.byId(missionId) ?: return false
        return db.withTransaction {
            val row = dao.missions(today).firstOrNull { it.missionId == missionId } ?: return@withTransaction false
            if (row.claimed || row.progress < def.target) return@withTransaction false
            if (dao.markClaimed(today, missionId) == 0) return@withTransaction false
            val granted = progress.grantOnce("mission:$today:$missionId", Reward(def.coins, def.xp))
            if (granted) progress.incrementStat(Stat.MISSIONS_CLAIMED, 1)
            granted
        }
    }
}
// endregion

// region Achievements
data class AchievementSnapshot(
    val stats: Map<Stat, Long>,
    val level: Int,
    val fruitsUnlocked: Int,
    val recipes: Int,
    val plots: Int,
    val decorations: Int,
)

object AchievementRules {
    fun progress(def: AchievementDef, s: AchievementSnapshot): Long = when (def.condition) {
        AchievementCondition.STAT_AT_LEAST -> s.stats[def.stat] ?: 0L
        AchievementCondition.LEVEL_AT_LEAST -> s.level.toLong()
        AchievementCondition.FRUITS_UNLOCKED -> s.fruitsUnlocked.toLong()
        AchievementCondition.RECIPES_DISCOVERED -> s.recipes.toLong()
        AchievementCondition.PLOTS_OWNED -> s.plots.toLong()
        AchievementCondition.DECORATIONS_OWNED -> s.decorations.toLong()
    }

    fun isMet(def: AchievementDef, s: AchievementSnapshot) = progress(def, s) >= def.target
}

class AchievementRepository(
    private val db: FruviDatabase,
    private val progress: ProgressRepository,
    private val time: TimeProvider,
) {
    private val dao = db.worldDao()

    val unlocked: Flow<Map<String, Long>> =
        dao.observeAchievements().map { list -> list.associate { it.id to it.unlockedAt } }.distinctUntilChanged()

    suspend fun snapshot(): AchievementSnapshot = AchievementSnapshot(
        stats = progress.currentStats(),
        level = progress.currentPlayer().level,
        fruitsUnlocked = progress.currentUnlocked().size,
        recipes = dao.recipeCount(),
        plots = dao.plots().size,
        decorations = dao.decorationCount(),
    )

    /** Unlocks every achievement whose condition is met and grants its reward once. */
    suspend fun evaluate(): List<AchievementDef> {
        val snap = snapshot()
        val owned = dao.achievementIds().toSet()
        val newly = mutableListOf<AchievementDef>()
        AchievementCatalog.all.filter { it.id !in owned && AchievementRules.isMet(it, snap) }.forEach { def ->
            val inserted = db.withTransaction {
                val fresh = dao.insertAchievement(AchievementEntity(def.id, time.nowMillis())) != -1L
                if (fresh) progress.grantOnce("ach:${def.id}", Reward(def.coins, def.xp))
                fresh
            }
            if (inserted) newly += def
        }
        return newly
    }
}
// endregion

// region Garden
sealed interface GardenActionResult {
    data object Success : GardenActionResult
    data class Harvested(val fruitId: String, val reward: Reward) : GardenActionResult
    data object InsufficientCoins : GardenActionResult
    data object NotAllowed : GardenActionResult
}

class GardenRepository(
    private val db: FruviDatabase,
    private val progress: ProgressRepository,
    private val time: TimeProvider,
) {
    private val dao = db.worldDao()

    val plots: Flow<List<GardenPlot>> = dao.observePlots().map { list -> list.map { it.toModel() } }.distinctUntilChanged()

    /** decorationId -> placed */
    val decorations: Flow<Map<String, Boolean>> =
        dao.observeDecorations().map { list -> list.filter { DecorationCatalog.byId(it.id) != null }.associate { it.id to it.placed } }
            .distinctUntilChanged()

    suspend fun ensureInitialized() {
        dao.insertPlots((0 until GardenRules.STARTING_PLOTS).map { GardenPlotEntity(it, 1, null, 0, 0, -1) })
    }

    suspend fun plant(index: Int, fruitId: String): GardenActionResult {
        ensureInitialized()
        if (fruitId !in progress.currentUnlocked()) return GardenActionResult.NotAllowed
        return db.withTransaction {
            val plot = dao.plot(index) ?: return@withTransaction GardenActionResult.NotAllowed
            if (plot.fruitId != null) return@withTransaction GardenActionResult.NotAllowed
            if (!progress.spend(GardenRules.seedPrice(fruitId))) return@withTransaction GardenActionResult.InsufficientCoins
            dao.upsertPlot(plot.copy(fruitId = fruitId, plantedAt = time.nowMillis(), boostMs = 0, wateredStage = -1))
            progress.incrementStat(Stat.PLANTS_PLANTED, 1)
            GardenActionResult.Success
        }
    }

    suspend fun water(index: Int): GardenActionResult = db.withTransaction {
        val plot = dao.plot(index) ?: return@withTransaction GardenActionResult.NotAllowed
        val fruit = plot.fruitId ?: return@withTransaction GardenActionResult.NotAllowed
        val status = GardenRules.status(plot.toModel(), time.nowMillis())
        if (!status.canWater) return@withTransaction GardenActionResult.NotAllowed
        val watered = plot.copy(boostMs = plot.boostMs + GardenRules.waterBoost(fruit, plot.level))
        // Mark the stage the plant reaches after the boost, so watering can't be chained to skip stages.
        val reached = GardenRules.status(watered.toModel(), time.nowMillis()).stage
        dao.upsertPlot(watered.copy(wateredStage = maxOf(status.stage.ordinal, reached.ordinal)))
        progress.incrementStat(Stat.WATERINGS, 1)
        GardenActionResult.Success
    }

    suspend fun harvest(index: Int): GardenActionResult = db.withTransaction {
        val plot = dao.plot(index) ?: return@withTransaction GardenActionResult.NotAllowed
        val fruit = plot.fruitId ?: return@withTransaction GardenActionResult.NotAllowed
        if (GardenRules.status(plot.toModel(), time.nowMillis()).stage != PlantStage.HARVEST) return@withTransaction GardenActionResult.NotAllowed
        val reward = GardenRules.harvestReward(fruit, plot.level)
        // Ledger key includes the planting time so each crop pays out exactly once.
        progress.grantOnce("harvest:$index:${plot.plantedAt}", reward)
        dao.upsertPlot(plot.copy(fruitId = null, plantedAt = 0, boostMs = 0, wateredStage = -1))
        progress.incrementStat(Stat.HARVESTS, 1)
        GardenActionResult.Harvested(fruit, reward)
    }

    suspend fun buyPlot(): GardenActionResult = db.withTransaction {
        val count = dao.plots().size
        if (count >= GardenRules.MAX_PLOTS) return@withTransaction GardenActionResult.NotAllowed
        if (!progress.spendOnce("plot:$count", GardenRules.plotPrice(count))) return@withTransaction GardenActionResult.InsufficientCoins
        dao.insertPlots(listOf(GardenPlotEntity(count, 1, null, 0, 0, -1)))
        GardenActionResult.Success
    }

    suspend fun upgradePlot(index: Int): GardenActionResult = db.withTransaction {
        val plot = dao.plot(index) ?: return@withTransaction GardenActionResult.NotAllowed
        if (plot.level >= GardenRules.MAX_PLOT_LEVEL) return@withTransaction GardenActionResult.NotAllowed
        if (!progress.spendOnce("upgrade:$index:${plot.level + 1}", GardenRules.upgradePrice(plot.level))) {
            return@withTransaction GardenActionResult.InsufficientCoins
        }
        // Keep growth progress fair: re-base so the current progress fraction is preserved at the faster speed.
        val newPlot = if (plot.fruitId != null) {
            val now = time.nowMillis()
            val oldTotal = GardenRules.growthMs(plot.fruitId, plot.level)
            val newTotal = GardenRules.growthMs(plot.fruitId, plot.level + 1)
            val elapsed = (now - plot.plantedAt).coerceAtLeast(0) + plot.boostMs
            val frac = (elapsed.toDouble() / oldTotal).coerceIn(0.0, 1.0)
            plot.copy(level = plot.level + 1, plantedAt = now, boostMs = (frac * newTotal).toLong())
        } else plot.copy(level = plot.level + 1)
        dao.upsertPlot(newPlot)
        GardenActionResult.Success
    }

    suspend fun buyDecoration(id: String): PurchaseResult {
        val def = DecorationCatalog.byId(id) ?: return PurchaseResult.NOT_AVAILABLE
        return db.withTransaction {
            if (progress.isGranted("decor:$id")) return@withTransaction PurchaseResult.ALREADY_OWNED
            if (!progress.spendOnce("decor:$id", def.price)) return@withTransaction PurchaseResult.INSUFFICIENT_COINS
            dao.insertDecoration(DecorationEntity(id, true))
            PurchaseResult.SUCCESS
        }
    }

    suspend fun setDecorationPlaced(id: String, placed: Boolean) = dao.setPlaced(id, placed)

    private fun GardenPlotEntity.toModel() = GardenPlot(plotIndex, level, fruitId?.takeIf { FruitCatalog.byId(it) != null }, plantedAt, boostMs, wateredStage)
}
// endregion

// region Learning
class LearningRepository(private val db: FruviDatabase) {
    private val dao = db.worldDao()

    /** "game|difficulty" -> stars */
    val stars: Flow<Map<String, Int>> = dao.observeLearning().map { list -> list.associate { "${it.gameId}|${it.difficulty}" to it.stars } }
        .distinctUntilChanged()

    suspend fun record(gameId: String, difficulty: String, correct: Int, total: Int): Boolean {
        val stars = RewardRules.starsFor(correct, total)
        return db.withTransaction {
            val existing = dao.learning(gameId, difficulty)
            val better = existing == null || stars > existing.stars ||
                (stars == existing.stars && correct > existing.bestCorrect)
            dao.upsertLearning(
                LearningProgressEntity(
                    gameId, difficulty,
                    bestCorrect = if (better) correct else existing!!.bestCorrect,
                    bestTotal = if (better) total else existing!!.bestTotal,
                    stars = maxOf(stars, existing?.stars ?: 0),
                    timesPlayed = (existing?.timesPlayed ?: 0) + 1,
                ),
            )
            better
        }
    }
}
// endregion
