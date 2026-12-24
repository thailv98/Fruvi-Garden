package com.fruvi.garden.domain.usecase

import com.fruvi.garden.core.gameengine.GameResult
import com.fruvi.garden.core.gameengine.RewardRules
import com.fruvi.garden.data.repository.AchievementRepository
import com.fruvi.garden.data.repository.BlendOutcome
import com.fruvi.garden.data.repository.GardenActionResult
import com.fruvi.garden.data.repository.GardenRepository
import com.fruvi.garden.data.repository.LearningRepository
import com.fruvi.garden.data.repository.MissionRepository
import com.fruvi.garden.data.repository.SmoothieRepository
import com.fruvi.garden.domain.model.AchievementDef
import com.fruvi.garden.domain.model.GameMode
import com.fruvi.garden.domain.model.Reward
import com.fruvi.garden.domain.model.Stat
import com.fruvi.garden.domain.repository.GameRecordOutcome
import com.fruvi.garden.domain.repository.ProgressRepository
import com.fruvi.garden.domain.repository.PurchaseResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

data class LearningOutcome(val reward: Reward, val newlyGranted: Boolean, val stars: Int, val newBest: Boolean)

/**
 * Single entry point for every progress-changing event. It records the event, then updates
 * dependent systems (daily missions, achievements, level unlocks) so rewards stay consistent.
 */
class ProgressCoordinator(
    private val progress: ProgressRepository,
    private val smoothies: SmoothieRepository,
    private val garden: GardenRepository,
    private val missions: MissionRepository,
    private val achievements: AchievementRepository,
    private val learning: LearningRepository,
) {
    private val _unlockedAchievements = MutableSharedFlow<AchievementDef>(extraBufferCapacity = 16)
    /** Emits each achievement as it unlocks so the UI can celebrate it. */
    val unlockedAchievements: SharedFlow<AchievementDef> = _unlockedAchievements.asSharedFlow()

    suspend fun recordGame(sessionId: String, result: GameResult): GameRecordOutcome {
        val outcome = progress.recordGame(sessionId, result)
        if (outcome.newlyGranted) {
            missions.onStat(Stat.FRUITS_SLICED, result.fruitsSliced.toLong())
            missions.onStat(Stat.PERFECT_SLICES, result.perfectSlices.toLong())
            if (result.mode != GameMode.TWO_PLAYER) missions.onStat(Stat.GAMES_PLAYED, 1)
            if (result.mode == GameMode.TAP) missions.onStat(Stat.TAP_POPS, result.fruitsSliced.toLong())
        }
        afterChange()
        return outcome
    }

    suspend fun blend(sessionId: String, ingredients: List<String>): BlendOutcome {
        val outcome = smoothies.blend(sessionId, ingredients)
        if (outcome is BlendOutcome.Success && outcome.newlyGranted) {
            progress.incrementStat(Stat.SMOOTHIES_MADE, 1)
            missions.onStat(Stat.SMOOTHIES_MADE, 1)
            afterChange()
        }
        return outcome
    }

    suspend fun plant(index: Int, fruitId: String): GardenActionResult = garden.plant(index, fruitId).also { afterChange() }

    suspend fun water(index: Int): GardenActionResult = garden.water(index).also {
        if (it == GardenActionResult.Success) missions.onStat(Stat.WATERINGS, 1)
        afterChange()
    }

    suspend fun harvest(index: Int): GardenActionResult = garden.harvest(index).also {
        if (it is GardenActionResult.Harvested) missions.onStat(Stat.HARVESTS, 1)
        afterChange()
    }

    suspend fun buyPlot() = garden.buyPlot().also { afterChange() }
    suspend fun upgradePlot(index: Int) = garden.upgradePlot(index).also { afterChange() }
    suspend fun buyDecoration(id: String): PurchaseResult = garden.buyDecoration(id).also { afterChange() }
    suspend fun unlockFruit(id: String): PurchaseResult = progress.unlockFruit(id).also { afterChange() }

    suspend fun claimMission(id: String): Boolean = missions.claim(id).also { if (it) afterChange() }

    suspend fun recordLearning(sessionId: String, gameId: String, difficulty: String, correct: Int, total: Int): LearningOutcome {
        val reward = RewardRules.learning(correct, total)
        val granted = progress.grantOnce("learn:$sessionId", reward)
        var newBest = false
        if (granted) {
            newBest = learning.record(gameId, difficulty, correct, total)
            progress.incrementStat(Stat.QUIZ_CORRECT, correct.toLong())
            progress.incrementStat(Stat.LEARNING_SESSIONS, 1)
            if (progress.grantOnce("learn_tried:$gameId", Reward(0, 0))) progress.incrementStat(Stat.LEARNING_GAMES_TRIED, 1)
            missions.onStat(Stat.QUIZ_CORRECT, correct.toLong())
            missions.onStat(Stat.LEARNING_SESSIONS, 1)
            afterChange()
        }
        return LearningOutcome(reward, granted, RewardRules.starsFor(correct, total), newBest)
    }

    /** Records a one-off milestone such as viewing an encyclopedia page. */
    suspend fun recordUnique(key: String, stat: Stat) {
        if (progress.grantOnce(key, Reward(0, 0))) {
            progress.incrementStat(stat, 1)
            afterChange()
        }
    }

    suspend fun addStat(stat: Stat, delta: Long = 1) {
        progress.incrementStat(stat, delta)
        missions.onStat(stat, delta)
        afterChange()
    }

    suspend fun maxStat(stat: Stat, value: Long) {
        progress.maxStat(stat, value)
        afterChange()
    }

    /** Re-checks level unlocks and achievements; achievements can grant XP, so loop until stable. */
    suspend fun afterChange() {
        repeat(3) {
            progress.syncLevelUnlocks()
            val newly = achievements.evaluate()
            newly.forEach { _unlockedAchievements.tryEmit(it) }
            if (newly.isEmpty()) return
        }
    }
}
