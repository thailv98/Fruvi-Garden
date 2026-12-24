package com.fruvi.garden.domain

import com.fruvi.garden.domain.model.GardenPlot
import com.fruvi.garden.domain.model.GardenRules
import com.fruvi.garden.domain.model.PlantStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GardenRulesTest {
    private val apple = "apple" // common: 5 minutes
    private fun plot(plantedAt: Long = 0, boost: Long = 0, watered: Int = -1, level: Int = 1) =
        GardenPlot(0, level, apple, plantedAt, boost, watered)

    @Test fun `empty plot reports empty stage`() {
        val s = GardenRules.status(GardenPlot(0, 1, null, 0, 0, -1), 10_000)
        assertEquals(PlantStage.EMPTY, s.stage)
        assertFalse(s.canWater)
    }

    @Test fun `plant moves through all five stages over time`() {
        val total = GardenRules.growthMs(apple, 1)
        assertEquals(5 * 60_000L, total)
        val stages = listOf(0.0, 0.2, 0.5, 0.8, 1.0).map { GardenRules.status(plot(), (total * it).toLong()).stage }
        assertEquals(listOf(PlantStage.SEED, PlantStage.SPROUT, PlantStage.GROWING, PlantStage.MATURE, PlantStage.HARVEST), stages)
    }

    @Test fun `offline time counts and progress is capped`() {
        val s = GardenRules.status(plot(), 10L * 24 * 60 * 60_000)
        assertEquals(PlantStage.HARVEST, s.stage)
        assertEquals(1f, s.progress)
        assertEquals(0L, s.remainingMs)
    }

    @Test fun `clock moved backwards never yields negative progress`() {
        val s = GardenRules.status(plot(plantedAt = 1_000_000), 0)
        assertEquals(PlantStage.SEED, s.stage)
        assertEquals(0f, s.progress)
    }

    @Test fun `watering allowed once per stage and never at harvest`() {
        assertTrue(GardenRules.status(plot(), 0).canWater)
        assertFalse(GardenRules.status(plot(watered = PlantStage.SEED.ordinal), 0).canWater)
        val total = GardenRules.growthMs(apple, 1)
        assertTrue(GardenRules.status(plot(watered = PlantStage.SEED.ordinal), (total * 0.2).toLong()).canWater)
        assertFalse(GardenRules.status(plot(), total).canWater)
    }

    @Test fun `water boost shortens remaining time`() {
        val boost = GardenRules.waterBoost(apple, 1)
        val normal = GardenRules.status(plot(), 0).remainingMs
        val boosted = GardenRules.status(plot(boost = boost), 0).remainingMs
        assertEquals(normal - boost, boosted)
    }

    @Test fun `upgrades speed up growth and increase harvest`() {
        assertTrue(GardenRules.growthMs(apple, 5) < GardenRules.growthMs(apple, 1))
        assertTrue(GardenRules.harvestReward(apple, 5).coins > GardenRules.harvestReward(apple, 1).coins)
        // Levels outside the range are clamped.
        assertEquals(GardenRules.growthMs(apple, 5), GardenRules.growthMs(apple, 99))
    }

    @Test fun `plot prices grow and starting plots are free`() {
        assertEquals(0, GardenRules.plotPrice(0))
        assertEquals(150, GardenRules.plotPrice(3))
        assertTrue(GardenRules.plotPrice(8) > GardenRules.plotPrice(4))
        assertEquals(100, GardenRules.upgradePrice(1))
    }
}
