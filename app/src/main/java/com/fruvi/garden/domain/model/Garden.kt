package com.fruvi.garden.domain.model

import com.fruvi.garden.domain.catalog.FruitCatalog

enum class PlantStage { EMPTY, SEED, SPROUT, GROWING, MATURE, HARVEST }

data class GardenPlot(
    val index: Int,
    val level: Int,
    val fruitId: String?,
    val plantedAt: Long,
    val boostMs: Long,
    val wateredStage: Int,
) {
    val isEmpty: Boolean get() = fruitId == null
}

data class PlotStatus(
    val plot: GardenPlot,
    val stage: PlantStage,
    val progress: Float,
    val remainingMs: Long,
    val canWater: Boolean,
)

/**
 * Fair, predictable garden rules. Growth is based on wall-clock time so plants keep growing
 * while the app is closed (offline progression). Plants never wither or get lost.
 */
object GardenRules {
    const val STARTING_PLOTS = 3
    const val MAX_PLOTS = 9
    const val MAX_PLOT_LEVEL = 5
    /** Each watering skips this fraction of the total growth time (once per stage). */
    const val WATER_BOOST_FRACTION = 0.2f

    fun plotPrice(index: Int): Int = when {
        index < STARTING_PLOTS -> 0
        else -> 150 + (index - STARTING_PLOTS) * 120
    }

    fun upgradePrice(currentLevel: Int): Int = 100 * currentLevel

    fun growthMs(fruitId: String, plotLevel: Int): Long {
        val minutes = FruitCatalog.require(fruitId).rarity.growMinutes
        val speed = 1f - 0.1f * (plotLevel.coerceIn(1, MAX_PLOT_LEVEL) - 1)
        return (minutes * 60_000L * speed).toLong()
    }

    fun seedPrice(fruitId: String): Int = FruitCatalog.require(fruitId).rarity.seedPrice

    fun harvestReward(fruitId: String, plotLevel: Int): Reward {
        val rarity = FruitCatalog.require(fruitId).rarity
        val bonus = 1f + 0.25f * (plotLevel.coerceIn(1, MAX_PLOT_LEVEL) - 1)
        return Reward(coins = (rarity.harvestCoins * bonus).toInt(), xp = (rarity.harvestCoins * 0.6f * bonus).toInt())
    }

    fun status(plot: GardenPlot, now: Long): PlotStatus {
        val fruit = plot.fruitId ?: return PlotStatus(plot, PlantStage.EMPTY, 0f, 0, false)
        val total = growthMs(fruit, plot.level).coerceAtLeast(1)
        // A clock moved backwards must never punish the player: treat negative time as zero.
        val elapsed = ((now - plot.plantedAt).coerceAtLeast(0) + plot.boostMs).coerceAtLeast(0)
        val progress = (elapsed.toFloat() / total).coerceIn(0f, 1f)
        val stage = stageFor(progress)
        val canWater = stage != PlantStage.HARVEST && stage.ordinal > plot.wateredStage
        return PlotStatus(plot, stage, progress, (total - elapsed).coerceAtLeast(0), canWater)
    }

    fun stageFor(progress: Float): PlantStage = when {
        progress >= 1f -> PlantStage.HARVEST
        progress >= 0.75f -> PlantStage.MATURE
        progress >= 0.4f -> PlantStage.GROWING
        progress >= 0.15f -> PlantStage.SPROUT
        else -> PlantStage.SEED
    }

    fun waterBoost(fruitId: String, plotLevel: Int): Long = (growthMs(fruitId, plotLevel) * WATER_BOOST_FRACTION).toLong()
}
