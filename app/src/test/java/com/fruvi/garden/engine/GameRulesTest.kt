package com.fruvi.garden.engine

import com.fruvi.garden.core.gameengine.Difficulty
import com.fruvi.garden.core.gameengine.GameResult
import com.fruvi.garden.core.gameengine.Geometry
import com.fruvi.garden.core.gameengine.RewardRules
import com.fruvi.garden.core.gameengine.ScoreRules
import com.fruvi.garden.domain.model.GameMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameRulesTest {

    @Test fun `segment distance handles interior, endpoints and degenerate segments`() {
        assertEquals(5f, Geometry.distancePointToSegment(5f, 5f, 0f, 0f, 10f, 0f), 1e-4f)
        assertEquals(5f, Geometry.distancePointToSegment(-3f, 4f, 0f, 0f, 10f, 0f), 1e-4f)
        assertEquals(5f, Geometry.distancePointToSegment(3f, 4f, 0f, 0f, 0f, 0f), 1e-4f)
        assertEquals(0f, Geometry.distancePointToSegment(4f, 0f, 0f, 0f, 10f, 0f), 1e-4f)
    }

    @Test fun `point in circle`() {
        assertTrue(Geometry.pointInCircle(1f, 1f, 0f, 0f, 2f))
        assertFalse(Geometry.pointInCircle(3f, 0f, 0f, 0f, 2f))
    }

    @Test fun `combo multiplier grows and is capped`() {
        assertEquals(1f, ScoreRules.multiplier(0), 0f)
        assertEquals(1f, ScoreRules.multiplier(1), 0f)
        assertEquals(1.5f, ScoreRules.multiplier(3), 1e-4f)
        assertEquals(ScoreRules.MAX_MULTIPLIER, ScoreRules.multiplier(100), 0f)
    }

    @Test fun `points include perfect bonus`() {
        assertEquals(10, ScoreRules.pointsForSlice(10, 1, false))
        assertEquals(15, ScoreRules.pointsForSlice(10, 1, true))
        assertEquals(15 + 5, ScoreRules.pointsForSlice(10, 3, true))
    }

    @Test fun `combo end bonus only from three`() {
        assertEquals(0, ScoreRules.comboEndBonus(2))
        assertEquals(30, ScoreRules.comboEndBonus(3))
    }

    @Test fun `streak bonus every ten`() {
        assertEquals(0, ScoreRules.streakBonus(9))
        assertEquals(30, ScoreRules.streakBonus(10))
        assertEquals(60, ScoreRules.streakBonus(20))
    }

    @Test fun `difficulty progresses monotonically and stays bounded`() {
        assertEquals(0, Difficulty.level(0f))
        assertEquals(1, Difficulty.level(15f))
        assertEquals(10, Difficulty.level(10_000f))
        var prev = Float.MAX_VALUE
        for (l in 0..10) {
            val i = Difficulty.spawnInterval(l, 1.2f)
            assertTrue(i <= prev)
            assertTrue(i >= 1.2f * 0.42f - 1e-4f)
            prev = i
        }
        assertTrue(Difficulty.maxBurst(10) <= 4)
        assertTrue(Difficulty.hazardChance(10) <= 0.2f)
    }

    private fun result(mode: GameMode, score: Int, perfect: Int = 0, sliced: Int = 0, won: Boolean = false, level: Int? = null) =
        GameResult(mode, score, sliced, perfect, 1, 0, 30, emptyMap(), level, won)

    @Test fun `coin and xp rewards are deterministic and mode weighted`() {
        val classic = RewardRules.forGame(result(GameMode.CLASSIC, 500, perfect = 4, sliced = 40))
        assertEquals(500 / 25 + 4, classic.coins)
        assertEquals(500 / 12 + 20, classic.xp)
        val relax = RewardRules.forGame(result(GameMode.RELAX, 500, perfect = 4, sliced = 40))
        assertTrue(relax.coins < classic.coins)
        assertEquals(classic, RewardRules.forGame(result(GameMode.CLASSIC, 500, perfect = 4, sliced = 40)))
    }

    @Test fun `challenge win adds level bonus`() {
        val lost = RewardRules.forGame(result(GameMode.CHALLENGE, 200, level = 5, won = false))
        val won = RewardRules.forGame(result(GameMode.CHALLENGE, 200, level = 5, won = true))
        assertEquals(lost.coins + 80, won.coins)
    }

    @Test fun `zero score gives zero reward`() {
        val r = RewardRules.forGame(result(GameMode.CLASSIC, 0))
        assertEquals(0, r.coins)
        assertEquals(0, r.xp)
    }

    @Test fun `learning stars`() {
        assertEquals(3, RewardRules.starsFor(10, 10))
        assertEquals(2, RewardRules.starsFor(7, 10))
        assertEquals(1, RewardRules.starsFor(1, 10))
        assertEquals(0, RewardRules.starsFor(0, 10))
        assertEquals(0, RewardRules.starsFor(0, 0))
    }

    @Test fun `smoothie reward prefers first discovery`() {
        val first = RewardRules.smoothie(3, recipeFound = true, firstDiscovery = true)
        val repeat = RewardRules.smoothie(3, recipeFound = true, firstDiscovery = false)
        val mystery = RewardRules.smoothie(3, recipeFound = false, firstDiscovery = false)
        assertTrue(first.coins > repeat.coins)
        assertTrue(repeat.coins > mystery.coins)
    }
}
