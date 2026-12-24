package com.fruvi.garden.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class ProgressDao {

    // region player
    @Query("SELECT * FROM player WHERE id = 1")
    abstract fun observePlayer(): Flow<PlayerEntity?>

    @Query("SELECT * FROM player WHERE id = 1")
    abstract suspend fun player(): PlayerEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertPlayer(player: PlayerEntity): Long

    @Query("UPDATE player SET name = :name, avatarFruit = :avatar WHERE id = 1")
    abstract suspend fun updateProfile(name: String, avatar: String)

    @Query("UPDATE player SET coins = coins + :coins, xp = xp + :xp WHERE id = 1")
    protected abstract suspend fun addCoinsAndXp(coins: Long, xp: Long)

    /** Atomically deducts [cost] only when the balance covers it. Returns rows updated (0 or 1). */
    @Query("UPDATE player SET coins = coins - :cost WHERE id = 1 AND coins >= :cost")
    protected abstract suspend fun deductIfAffordable(cost: Long): Int
    // endregion

    // region stats
    @Query("SELECT * FROM stats")
    abstract fun observeStats(): Flow<List<StatEntity>>

    @Query("SELECT * FROM stats")
    abstract suspend fun stats(): List<StatEntity>

    @Query("SELECT value FROM stats WHERE `key` = :key")
    abstract suspend fun stat(key: String): Long?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    protected abstract suspend fun insertStatIfAbsent(stat: StatEntity): Long

    @Query("UPDATE stats SET value = value + :delta WHERE `key` = :key")
    protected abstract suspend fun incrementStatRow(key: String, delta: Long)

    @Query("UPDATE stats SET value = MAX(value, :candidate) WHERE `key` = :key")
    protected abstract suspend fun maxStatRow(key: String, candidate: Long)

    @Transaction
    open suspend fun incrementStat(key: String, delta: Long) {
        if (delta == 0L) return
        insertStatIfAbsent(StatEntity(key, 0))
        incrementStatRow(key, delta)
    }

    @Transaction
    open suspend fun maxStat(key: String, candidate: Long) {
        insertStatIfAbsent(StatEntity(key, 0))
        maxStatRow(key, candidate)
    }
    // endregion

    // region fruits
    @Query("SELECT * FROM unlocked_fruits")
    abstract fun observeUnlockedFruits(): Flow<List<UnlockedFruitEntity>>

    @Query("SELECT fruitId FROM unlocked_fruits")
    abstract suspend fun unlockedFruitIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertUnlockedFruits(fruits: List<UnlockedFruitEntity>): List<Long>
    // endregion

    // region rewards
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    protected abstract suspend fun insertLedger(entry: RewardLedgerEntity): Long

    @Query("SELECT COUNT(*) FROM reward_ledger WHERE `key` = :key")
    abstract suspend fun ledgerCount(key: String): Int

    @Query("SELECT `key` FROM reward_ledger WHERE `key` LIKE :prefix || '%'")
    abstract fun observeLedgerKeys(prefix: String): Flow<List<String>>

    /**
     * Grants coins/XP exactly once for [key]. The ledger insert and balance update happen in one
     * transaction, so an interrupted write never leaves a half-applied reward.
     * @return true when the reward was newly granted.
     */
    @Transaction
    open suspend fun grantOnce(key: String, coins: Int, xp: Int, now: Long): Boolean {
        val inserted = insertLedger(RewardLedgerEntity(key, coins, xp, now))
        if (inserted == -1L) return false
        if (coins != 0 || xp != 0) addCoinsAndXp(coins.toLong(), xp.toLong())
        if (coins > 0) incrementStat(STAT_COINS_EARNED, coins.toLong())
        return true
    }

    /** Spends coins and records the purchase under [key] atomically. False if unaffordable or duplicate. */
    @Transaction
    open suspend fun spendOnce(key: String, cost: Int, now: Long): Boolean {
        if (ledgerCount(key) > 0) return false
        if (deductIfAffordable(cost.toLong()) == 0) return false
        insertLedger(RewardLedgerEntity(key, -cost, 0, now))
        return true
    }

    /** Spends coins for a repeatable purchase (e.g. seeds). False when the balance is too low. */
    @Transaction
    open suspend fun spend(cost: Int): Boolean {
        if (cost <= 0) return true
        return deductIfAffordable(cost.toLong()) == 1
    }

    @Transaction
    open suspend fun unlockFruitWithCoins(fruitId: String, cost: Int, now: Long): Boolean {
        if (unlockedFruitIds().contains(fruitId)) return false
        if (!spendOnce("unlock:$fruitId", cost, now)) return false
        insertUnlockedFruits(listOf(UnlockedFruitEntity(fruitId, now)))
        return true
    }
    // endregion

    // region challenge
    @Query("SELECT * FROM challenge_progress")
    abstract fun observeChallengeProgress(): Flow<List<ChallengeProgressEntity>>

    @Query("SELECT * FROM challenge_progress WHERE level = :level")
    abstract suspend fun challenge(level: Int): ChallengeProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsertChallenge(entity: ChallengeProgressEntity)
    // endregion

    @Query("DELETE FROM player")
    abstract suspend fun clearPlayer()

    @Query("DELETE FROM stats")
    abstract suspend fun clearStats()

    @Query("DELETE FROM unlocked_fruits")
    abstract suspend fun clearUnlocked()

    @Query("DELETE FROM reward_ledger")
    abstract suspend fun clearLedger()

    @Query("DELETE FROM challenge_progress")
    abstract suspend fun clearChallenge()

    companion object {
        const val STAT_COINS_EARNED = "COINS_EARNED"
    }
}
