package com.fruvi.garden.data.repository

import androidx.room.withTransaction
import com.fruvi.garden.core.common.TimeProvider
import com.fruvi.garden.core.database.ChallengeProgressEntity
import com.fruvi.garden.core.database.FruviDatabase
import com.fruvi.garden.core.database.PlayerEntity
import com.fruvi.garden.core.database.UnlockedFruitEntity
import com.fruvi.garden.core.gameengine.GameResult
import com.fruvi.garden.domain.catalog.FruitCatalog
import com.fruvi.garden.domain.model.GameMode
import com.fruvi.garden.domain.model.PlayerProfile
import com.fruvi.garden.domain.model.Reward
import com.fruvi.garden.domain.model.Stat
import com.fruvi.garden.domain.repository.GameRecordOutcome
import com.fruvi.garden.domain.repository.ProgressRepository
import com.fruvi.garden.domain.repository.PurchaseResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ProgressRepositoryImpl(
    private val db: FruviDatabase,
    private val time: TimeProvider,
) : ProgressRepository {

    private val dao = db.progressDao()
    private val initMutex = Mutex()
    @Volatile private var initialized = false

    override val player: Flow<PlayerProfile> = dao.observePlayer().map { it?.toModel() ?: DEFAULT_PROFILE }.distinctUntilChanged()

    override val stats: Flow<Map<Stat, Long>> = dao.observeStats().map { list -> list.toStatMap() }.distinctUntilChanged()

    override val unlockedFruits: Flow<Set<String>> =
        dao.observeUnlockedFruits().map { list -> list.map { it.fruitId }.filter { FruitCatalog.byId(it) != null }.toSet() }
            .distinctUntilChanged()

    override val challengeProgress: Flow<Map<Int, Int>> =
        dao.observeChallengeProgress().map { list -> list.associate { it.level to it.bestScore } }.distinctUntilChanged()

    override suspend fun ensureInitialized() {
        if (initialized) return
        initMutex.withLock {
            if (initialized) return
            db.withTransaction {
                val now = time.nowMillis()
                dao.insertPlayer(PlayerEntity(1, DEFAULT_NAME, "apple", 0, 0, now))
                dao.insertUnlockedFruits(FruitCatalog.starterIds.map { UnlockedFruitEntity(it, now) })
            }
            initialized = true
        }
    }

    override suspend fun currentPlayer(): PlayerProfile {
        ensureInitialized()
        return dao.player()?.toModel() ?: DEFAULT_PROFILE
    }

    override suspend fun currentStats(): Map<Stat, Long> = dao.stats().toStatMap()

    override suspend fun currentUnlocked(): Set<String> {
        ensureInitialized()
        return dao.unlockedFruitIds().toSet()
    }

    override suspend fun recordGame(sessionId: String, result: GameResult): GameRecordOutcome {
        ensureInitialized()
        val reward = result.reward
        val levelBefore = currentPlayer().level
        var newBest = false
        val granted = db.withTransaction {
            val fresh = dao.grantOnce("game:$sessionId", reward.coins, reward.xp, time.nowMillis())
            if (fresh) {
                dao.incrementStat(Stat.FRUITS_SLICED.name, result.fruitsSliced.toLong())
                dao.incrementStat(Stat.PERFECT_SLICES.name, result.perfectSlices.toLong())
                dao.maxStat(Stat.BEST_COMBO.name, result.maxCombo.toLong())
                if (result.mode != GameMode.TWO_PLAYER) dao.incrementStat(Stat.GAMES_PLAYED.name, 1)
                val bestStat = when (result.mode) {
                    GameMode.CLASSIC -> Stat.BEST_CLASSIC
                    GameMode.TIME_ATTACK -> Stat.BEST_TIME_ATTACK
                    GameMode.RELAX -> Stat.BEST_RELAX
                    GameMode.TAP -> Stat.BEST_TAP
                    else -> null
                }
                if (bestStat != null) {
                    val previous = dao.stat(bestStat.name) ?: 0L
                    newBest = result.score > previous && result.score > 0
                    dao.maxStat(bestStat.name, result.score.toLong())
                }
                when (result.mode) {
                    GameMode.TAP -> dao.incrementStat(Stat.TAP_POPS.name, result.fruitsSliced.toLong())
                    GameMode.RELAX -> dao.incrementStat(Stat.RELAX_SESSIONS.name, 1)
                    GameMode.TWO_PLAYER -> dao.incrementStat(Stat.TWO_PLAYER_GAMES.name, 1)
                    else -> Unit
                }
                val level = result.challengeLevel
                if (result.mode == GameMode.CHALLENGE && result.challengeWon && level != null) {
                    val existing = dao.challenge(level)
                    if (existing == null) {
                        dao.incrementStat(Stat.CHALLENGE_CLEARED.name, 1)
                        newBest = true
                    } else if (result.score > existing.bestScore) {
                        newBest = true
                    }
                    dao.upsertChallenge(
                        ChallengeProgressEntity(level, maxOf(existing?.bestScore ?: 0, result.score), time.nowMillis()),
                    )
                }
            }
            fresh
        }
        val unlocked = syncLevelUnlocks()
        val levelAfter = currentPlayer().level
        return GameRecordOutcome(granted, reward, newBest, levelBefore, levelAfter, unlocked)
    }

    override suspend fun grantOnce(key: String, reward: Reward): Boolean {
        ensureInitialized()
        return dao.grantOnce(key, reward.coins, reward.xp, time.nowMillis())
    }

    override suspend fun isGranted(key: String): Boolean = dao.ledgerCount(key) > 0

    override suspend fun spend(cost: Int): Boolean {
        ensureInitialized()
        return dao.spend(cost)
    }

    override suspend fun spendOnce(key: String, cost: Int): Boolean {
        ensureInitialized()
        return dao.spendOnce(key, cost, time.nowMillis())
    }

    override suspend fun incrementStat(stat: Stat, delta: Long) = dao.incrementStat(stat.name, delta)

    override suspend fun maxStat(stat: Stat, candidate: Long) = dao.maxStat(stat.name, candidate)

    override suspend fun unlockFruit(fruitId: String): PurchaseResult {
        ensureInitialized()
        val def = FruitCatalog.byId(fruitId) ?: return PurchaseResult.NOT_AVAILABLE
        if (dao.unlockedFruitIds().contains(fruitId)) return PurchaseResult.ALREADY_OWNED
        val price = def.rarity.unlockPrice
        val player = dao.player() ?: return PurchaseResult.NOT_AVAILABLE
        if (player.coins < price) return PurchaseResult.INSUFFICIENT_COINS
        return if (dao.unlockFruitWithCoins(fruitId, price, time.nowMillis())) PurchaseResult.SUCCESS
        else PurchaseResult.INSUFFICIENT_COINS
    }

    override suspend fun syncLevelUnlocks(): List<String> {
        val level = currentPlayer().level
        val owned = dao.unlockedFruitIds().toSet()
        val eligible = FruitCatalog.all.filter { it.unlockLevel <= level && it.id !in owned }
        if (eligible.isEmpty()) return emptyList()
        val now = time.nowMillis()
        val results = dao.insertUnlockedFruits(eligible.map { UnlockedFruitEntity(it.id, now) })
        return eligible.filterIndexed { i, _ -> results.getOrNull(i) != -1L }.map { it.id }
    }

    override suspend fun updateProfile(name: String, avatarFruit: String) {
        ensureInitialized()
        val clean = name.trim().take(MAX_NAME).ifBlank { DEFAULT_NAME }
        val avatar = if (FruitCatalog.byId(avatarFruit) != null) avatarFruit else "apple"
        dao.updateProfile(clean, avatar)
    }

    override fun observeGrantedKeys(prefix: String): Flow<Set<String>> =
        dao.observeLedgerKeys(prefix).map { it.toSet() }.distinctUntilChanged()

    override suspend fun resetAll() {
        db.withTransaction {
            dao.clearPlayer(); dao.clearStats(); dao.clearUnlocked(); dao.clearLedger(); dao.clearChallenge()
            val world = db.worldDao()
            world.clearRecipes(); world.clearMissions(); world.clearAchievements()
            world.clearPlots(); world.clearDecorations(); world.clearLearning()
        }
        initialized = false
        ensureInitialized()
    }

    companion object {
        const val DEFAULT_NAME = "Fruvi"
        const val MAX_NAME = 16
        val DEFAULT_PROFILE = PlayerProfile(DEFAULT_NAME, "apple", 0, 0)

        fun List<com.fruvi.garden.core.database.StatEntity>.toStatMap(): Map<Stat, Long> =
            mapNotNull { e -> runCatching { Stat.valueOf(e.key) }.getOrNull()?.let { it to e.value } }.toMap()

        private fun PlayerEntity.toModel() = PlayerProfile(name, avatarFruit, coins.coerceAtLeast(0), xp.coerceAtLeast(0))
    }
}

