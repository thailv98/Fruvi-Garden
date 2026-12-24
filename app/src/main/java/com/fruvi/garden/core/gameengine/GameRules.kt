package com.fruvi.garden.core.gameengine

import com.fruvi.garden.domain.catalog.ChallengeLevel
import com.fruvi.garden.domain.model.GameMode
import com.fruvi.garden.domain.model.Reward
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/** Geometry helpers used for collision detection. */
object Geometry {
    /** Shortest distance from point (px,py) to the segment (ax,ay)-(bx,by). */
    fun distancePointToSegment(px: Float, py: Float, ax: Float, ay: Float, bx: Float, by: Float): Float {
        val dx = bx - ax
        val dy = by - ay
        val lenSq = dx * dx + dy * dy
        if (lenSq <= 1e-6f) {
            val ex = px - ax
            val ey = py - ay
            return sqrt(ex * ex + ey * ey)
        }
        val t = (((px - ax) * dx + (py - ay) * dy) / lenSq).coerceIn(0f, 1f)
        val cx = ax + t * dx - px
        val cy = ay + t * dy - py
        return sqrt(cx * cx + cy * cy)
    }

    fun pointInCircle(px: Float, py: Float, cx: Float, cy: Float, r: Float): Boolean {
        val dx = px - cx
        val dy = py - cy
        return dx * dx + dy * dy <= r * r
    }
}

/** Scoring rules shared by every mode. */
object ScoreRules {
    /** Combo window: slices this close together (seconds) in one swipe extend the combo. */
    const val COMBO_WINDOW_SEC = 0.45f
    /** A slice through the inner part of a fruit counts as a Perfect Slice. */
    const val PERFECT_RADIUS_FRACTION = 0.33f
    const val PERFECT_BONUS = 5
    const val MAX_MULTIPLIER = 3f

    fun multiplier(combo: Int): Float = min(MAX_MULTIPLIER, 1f + 0.25f * (max(combo, 1) - 1))

    fun pointsForSlice(baseScore: Int, combo: Int, perfect: Boolean): Int =
        (baseScore * multiplier(combo)).toInt() + if (perfect) PERFECT_BONUS else 0

    /** Bonus awarded when a swipe ends with a combo of at least 3. */
    fun comboEndBonus(combo: Int): Int = if (combo >= 3) combo * 10 else 0

    /** Time Attack streak bonus every 10 consecutive slices without a miss. */
    fun streakBonus(streak: Int): Int = if (streak > 0 && streak % 10 == 0) streak * 3 else 0
}

/** Difficulty progression: pure functions of elapsed play time. */
object Difficulty {
    fun level(elapsedSec: Float): Int = (elapsedSec / 15f).toInt().coerceIn(0, 10)

    fun spawnInterval(level: Int, base: Float): Float = max(base * 0.42f, base / (1f + 0.12f * level))

    fun maxBurst(level: Int): Int = (1 + level / 2).coerceIn(1, 4)

    fun hazardChance(level: Int): Float = min(0.2f, 0.07f + 0.012f * level)

    /** Launch speed factor: later levels throw fruit slightly faster. */
    fun speedFactor(level: Int): Float = 1f + 0.03f * level
}

/** Per-mode configuration of the engine. */
data class ModeConfig(
    val mode: GameMode,
    val durationSec: Float?,
    val lives: Int?,
    val hazards: Boolean,
    val tapMode: Boolean,
    val baseSpawnInterval: Float,
    val gravityScale: Float,
    val progressive: Boolean,
    val challenge: ChallengeLevel? = null,
) {
    companion object {
        fun forMode(mode: GameMode, hazardsAllowed: Boolean, challenge: ChallengeLevel? = null): ModeConfig = when (mode) {
            GameMode.CLASSIC -> ModeConfig(mode, null, 3, hazardsAllowed, false, 1.25f, 1f, true)
            GameMode.TIME_ATTACK -> ModeConfig(mode, 60f, null, false, false, 0.95f, 1f, true)
            GameMode.RELAX -> ModeConfig(mode, null, null, false, false, 1.5f, 0.8f, false)
            GameMode.TAP -> ModeConfig(mode, 60f, null, false, true, 1.2f, 0.62f, false)
            GameMode.TWO_PLAYER -> ModeConfig(mode, 30f, null, false, false, 0.95f, 1f, true)
            GameMode.CHALLENGE -> {
                val level = requireNotNull(challenge) { "Challenge mode needs a level" }
                ModeConfig(mode, level.timeLimitSec.toFloat(), null, level.hazards && hazardsAllowed, false, 1.1f, 1f, true, level)
            }
        }
    }
}

/** Final outcome of one round. */
data class GameResult(
    val mode: GameMode,
    val score: Int,
    val fruitsSliced: Int,
    val perfectSlices: Int,
    val maxCombo: Int,
    val missed: Int,
    val durationSec: Int,
    val slicedByFruit: Map<String, Int>,
    val challengeLevel: Int? = null,
    val challengeWon: Boolean = false,
) {
    val reward: Reward get() = RewardRules.forGame(this)
}

object RewardRules {
    /** Coins and XP for a finished round. Deterministic so results can be re-displayed safely. */
    fun forGame(result: GameResult): Reward {
        val baseCoins = result.score / 25 + result.perfectSlices
        val baseXp = result.score / 12 + result.fruitsSliced / 2
        val modeFactor = when (result.mode) {
            GameMode.RELAX -> 0.6f
            GameMode.TAP -> 0.9f
            GameMode.TWO_PLAYER -> 0.5f
            else -> 1f
        }
        var coins = (baseCoins * modeFactor).toInt()
        var xp = (baseXp * modeFactor).toInt()
        if (result.mode == GameMode.CHALLENGE && result.challengeWon && result.challengeLevel != null) {
            coins += 30 + result.challengeLevel * 10
            xp += 20 + result.challengeLevel * 8
        }
        return Reward(coins = coins.coerceIn(0, 2000), xp = xp.coerceIn(0, 3000))
    }

    fun smoothie(ingredientCount: Int, recipeFound: Boolean, firstDiscovery: Boolean): Reward = when {
        recipeFound && firstDiscovery -> Reward(coins = 30 + ingredientCount * 15, xp = 20 + ingredientCount * 10)
        recipeFound -> Reward(coins = 5 + ingredientCount * 3, xp = 5 + ingredientCount * 2)
        else -> Reward(coins = 3, xp = 4)
    }

    fun learning(correct: Int, total: Int): Reward {
        val safeTotal = max(total, 1)
        val stars = starsFor(correct, safeTotal)
        return Reward(coins = correct * 2 + stars * 5, xp = correct * 3 + stars * 4)
    }

    fun starsFor(correct: Int, total: Int): Int {
        if (total <= 0) return 0
        val ratio = correct.toFloat() / total
        return when {
            ratio >= 0.9f -> 3
            ratio >= 0.6f -> 2
            ratio > 0f -> 1
            else -> 0
        }
    }
}
