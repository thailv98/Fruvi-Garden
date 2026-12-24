package com.fruvi.garden.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.fruvi.garden.core.common.FakeTimeProvider
import com.fruvi.garden.core.database.FruviDatabase
import com.fruvi.garden.core.gameengine.GameResult
import com.fruvi.garden.data.repository.ProgressRepositoryImpl
import com.fruvi.garden.domain.catalog.FruitCatalog
import com.fruvi.garden.domain.model.GameMode
import com.fruvi.garden.domain.model.Reward
import com.fruvi.garden.domain.model.Stat
import com.fruvi.garden.domain.repository.PurchaseResult
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class ProgressRepositoryTest {
    private lateinit var db: FruviDatabase
    private lateinit var repo: ProgressRepositoryImpl

    @Before fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), FruviDatabase::class.java)
            .allowMainThreadQueries().build()
        repo = ProgressRepositoryImpl(db, FakeTimeProvider())
    }

    @After fun tearDown() = db.close()

    private fun result(mode: GameMode = GameMode.CLASSIC, score: Int = 500, sliced: Int = 40) =
        GameResult(mode, score, sliced, 3, 4, 2, 60, mapOf("apple" to sliced), null, false)

    @Test fun `empty database initialises with safe defaults`() = runTest {
        repo.ensureInitialized()
        val p = repo.player.first()
        assertEquals(0, p.coins)
        assertEquals(1, p.level)
        assertEquals(FruitCatalog.starterIds, repo.unlockedFruits.first())
        repo.ensureInitialized() // idempotent
        assertEquals(FruitCatalog.starterIds, repo.currentUnlocked())
    }

    @Test fun `recording a game grants rewards and stats exactly once`() = runTest {
        val r = result()
        val first = repo.recordGame("s1", r)
        val second = repo.recordGame("s1", r)
        assertTrue(first.newlyGranted)
        assertFalse(second.newlyGranted)
        val p = repo.currentPlayer()
        assertEquals(r.reward.coins.toLong(), p.coins)
        assertEquals(r.reward.xp.toLong(), p.xp)
        val stats = repo.currentStats()
        assertEquals(40L, stats[Stat.FRUITS_SLICED])
        assertEquals(1L, stats[Stat.GAMES_PLAYED])
        assertEquals(500L, stats[Stat.BEST_CLASSIC])
        assertEquals(r.reward.coins.toLong(), stats[Stat.COINS_EARNED])
    }

    @Test fun `concurrent duplicate claims cannot double reward`() = runTest {
        val r = result()
        val outcomes = (1..10).map { async { repo.recordGame("dup", r) } }.awaitAll()
        assertEquals(1, outcomes.count { it.newlyGranted })
        assertEquals(r.reward.coins.toLong(), repo.currentPlayer().coins)
    }

    @Test fun `best score only increases`() = runTest {
        assertTrue(repo.recordGame("a", result(score = 800)).newBest)
        assertFalse(repo.recordGame("b", result(score = 300)).newBest)
        assertEquals(800L, repo.currentStats()[Stat.BEST_CLASSIC])
    }

    @Test fun `buying a fruit requires enough coins and is not repeatable`() = runTest {
        repo.ensureInitialized()
        val kiwi = FruitCatalog.require("kiwi")
        assertEquals(PurchaseResult.INSUFFICIENT_COINS, repo.unlockFruit("kiwi"))
        repo.grantOnce("test:coins", Reward(kiwi.rarity.unlockPrice + 5, 0))
        assertEquals(PurchaseResult.SUCCESS, repo.unlockFruit("kiwi"))
        assertEquals(5L, repo.currentPlayer().coins)
        assertEquals(PurchaseResult.ALREADY_OWNED, repo.unlockFruit("kiwi"))
        assertEquals(PurchaseResult.NOT_AVAILABLE, repo.unlockFruit("not_a_fruit"))
        assertEquals(5L, repo.currentPlayer().coins)
    }

    @Test fun `spend never makes balance negative`() = runTest {
        repo.grantOnce("seed", Reward(30, 0))
        assertTrue(repo.spend(20))
        assertFalse(repo.spend(20))
        assertEquals(10L, repo.currentPlayer().coins)
        assertTrue(repo.spendOnce("decor:x", 10))
        assertFalse(repo.spendOnce("decor:x", 0))
        assertEquals(0L, repo.currentPlayer().coins)
    }

    @Test fun `levelling up unlocks fruits automatically`() = runTest {
        repo.ensureInitialized()
        repo.grantOnce("xp", Reward(0, 300)) // level 3
        val unlocked = repo.syncLevelUnlocks()
        assertTrue(unlocked.containsAll(listOf("grapes", "peach", "pear", "cherry")))
        assertTrue(repo.syncLevelUnlocks().isEmpty())
    }

    @Test fun `challenge clear is recorded once and best kept`() = runTest {
        val win = GameResult(GameMode.CHALLENGE, 300, 15, 0, 2, 0, 20, emptyMap(), 1, true)
        repo.recordGame("c1", win)
        repo.recordGame("c2", win.copy(score = 200))
        assertEquals(mapOf(1 to 300), repo.challengeProgress.first())
        assertEquals(1L, repo.currentStats()[Stat.CHALLENGE_CLEARED])
    }

    @Test fun `profile names are sanitised`() = runTest {
        repo.updateProfile("   ", "nope")
        assertEquals(ProgressRepositoryImpl.DEFAULT_NAME, repo.currentPlayer().name)
        assertEquals("apple", repo.currentPlayer().avatarFruit)
        repo.updateProfile("A very long player name indeed", "kiwi")
        assertEquals(ProgressRepositoryImpl.MAX_NAME, repo.currentPlayer().name.length)
    }

    @Test fun `reset clears all progress`() = runTest {
        repo.recordGame("x", result())
        repo.resetAll()
        assertEquals(0L, repo.currentPlayer().coins)
        assertTrue(repo.currentStats().isEmpty())
        assertEquals(FruitCatalog.starterIds, repo.currentUnlocked())
    }
}
