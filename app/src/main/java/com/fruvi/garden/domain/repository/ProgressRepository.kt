package com.fruvi.garden.domain.repository

import com.fruvi.garden.core.gameengine.GameResult
import com.fruvi.garden.domain.model.PlayerProfile
import com.fruvi.garden.domain.model.Reward
import com.fruvi.garden.domain.model.Stat
import kotlinx.coroutines.flow.Flow

enum class PurchaseResult { SUCCESS, INSUFFICIENT_COINS, ALREADY_OWNED, NOT_AVAILABLE }

data class GameRecordOutcome(
    val newlyGranted: Boolean,
    val reward: Reward,
    val newBest: Boolean,
    val levelBefore: Int,
    val levelAfter: Int,
    val newlyUnlockedFruits: List<String>,
)

interface ProgressRepository {
    val player: Flow<PlayerProfile>
    val stats: Flow<Map<Stat, Long>>
    val unlockedFruits: Flow<Set<String>>
    /** Challenge levels cleared mapped to best score. */
    val challengeProgress: Flow<Map<Int, Int>>

    suspend fun ensureInitialized()
    suspend fun currentPlayer(): PlayerProfile
    suspend fun currentStats(): Map<Stat, Long>
    suspend fun currentUnlocked(): Set<String>

    /** Records a finished round exactly once per [sessionId]. */
    suspend fun recordGame(sessionId: String, result: GameResult): GameRecordOutcome

    /** Grants a reward only the first time [key] is seen. */
    suspend fun grantOnce(key: String, reward: Reward): Boolean
    suspend fun isGranted(key: String): Boolean
    suspend fun spend(cost: Int): Boolean
    suspend fun spendOnce(key: String, cost: Int): Boolean

    suspend fun incrementStat(stat: Stat, delta: Long = 1)
    suspend fun maxStat(stat: Stat, candidate: Long)

    suspend fun unlockFruit(fruitId: String): PurchaseResult
    /** Unlocks every fruit whose level requirement is met. Returns the new fruit ids. */
    suspend fun syncLevelUnlocks(): List<String>

    suspend fun updateProfile(name: String, avatarFruit: String)
    fun observeGrantedKeys(prefix: String): Flow<Set<String>>

    suspend fun resetAll()
}
