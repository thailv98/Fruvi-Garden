package com.fruvi.garden.world

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.fruvi.garden.core.common.FakeTimeProvider
import com.fruvi.garden.core.di.AppContainer
import com.fruvi.garden.core.gameengine.GameResult
import com.fruvi.garden.data.repository.BlendError
import com.fruvi.garden.data.repository.BlendOutcome
import com.fruvi.garden.data.repository.GardenActionResult
import com.fruvi.garden.domain.catalog.AchievementCatalog
import com.fruvi.garden.domain.catalog.MissionCatalog
import com.fruvi.garden.domain.catalog.RecipeCatalog
import com.fruvi.garden.domain.model.GameMode
import com.fruvi.garden.domain.model.GardenRules
import com.fruvi.garden.domain.model.MissionType
import com.fruvi.garden.domain.model.PlantStage
import com.fruvi.garden.domain.model.Reward
import com.fruvi.garden.domain.model.Stat
import com.fruvi.garden.domain.repository.PurchaseResult
import com.fruvi.garden.ui.TestApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.ZoneId

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class WorldProgressTest {
    private lateinit var time: FakeTimeProvider
    private lateinit var c: AppContainer

    @Before fun setUp() = runTest {
        // 2026-03-10 10:00 UTC
        time = FakeTimeProvider(1_773_136_800_000L)
        c = TestApp.container(ApplicationProvider.getApplicationContext(), time)
        c.initialize()
    }

    @After fun tearDown() = c.database.close()

    private suspend fun giveCoins(n: Int) = c.progress.grantOnce("test:${System.nanoTime()}", Reward(n, 0))
    private suspend fun coins() = c.progress.currentPlayer().coins

    // region smoothies
    @Test fun `recipe blend rewards once per session and records discovery`() = runTest {
        val recipe = RecipeCatalog.all.first { r -> r.ingredients.all { it in c.progress.currentUnlocked() } }
        val first = c.coordinator.blend("s1", recipe.ingredients.toList()) as BlendOutcome.Success
        assertEquals(recipe, first.recipe)
        assertTrue(first.firstDiscovery)
        assertTrue(first.newlyGranted)
        val coinsAfter = coins()
        val again = c.coordinator.blend("s1", recipe.ingredients.toList()) as BlendOutcome.Success
        assertFalse(again.newlyGranted)
        assertEquals(coinsAfter, coins())
        val second = c.coordinator.blend("s2", recipe.ingredients.toList()) as BlendOutcome.Success
        assertFalse(second.firstDiscovery)
        assertEquals(2, c.smoothies.discovered.first()[recipe.id])
        assertEquals(2L, c.progress.currentStats()[Stat.SMOOTHIES_MADE])
    }

    @Test fun `invalid blends give nothing`() = runTest {
        assertEquals(BlendOutcome.Invalid(BlendError.LOCKED_FRUIT), c.coordinator.blend("x", listOf("apple", "dragonfruit")))
        assertEquals(BlendOutcome.Invalid(BlendError.TOO_FEW), c.coordinator.blend("y", listOf("apple")))
        assertEquals(0L, coins())
    }

    @Test fun `unknown combination is a mystery mix with a small reward`() = runTest {
        val unlocked = c.progress.currentUnlocked().toList()
        val combo = (2..5).flatMap { n -> listOf(unlocked.take(n), unlocked.takeLast(n)) }.first { RecipeCatalog.match(it) == null }
        val r = c.coordinator.blend("m", combo) as BlendOutcome.Success
        assertEquals(null, r.recipe)
        assertTrue(r.reward.coins > 0)
    }
    // endregion

    // region garden
    @Test fun `garden starts with three free plots`() = runTest {
        assertEquals(GardenRules.STARTING_PLOTS, c.garden.plots.first().size)
    }

    @Test fun `plant water and harvest full cycle pays exactly once`() = runTest {
        giveCoins(100)
        assertEquals(GardenActionResult.Success, c.coordinator.plant(0, "apple"))
        assertEquals(90L, coins())
        assertEquals(GardenActionResult.NotAllowed, c.coordinator.plant(0, "banana")) // occupied
        assertEquals(GardenActionResult.NotAllowed, c.coordinator.harvest(0)) // not ready
        assertEquals(GardenActionResult.Success, c.coordinator.water(0))
        assertEquals(GardenActionResult.NotAllowed, c.coordinator.water(0)) // can't chain waterings
        time.advanceMinutes(10) // offline growth
        val plot = c.garden.plots.first().first { it.index == 0 }
        assertEquals(PlantStage.HARVEST, GardenRules.status(plot, time.nowMillis()).stage)
        val h = c.coordinator.harvest(0) as GardenActionResult.Harvested
        assertEquals(GardenRules.harvestReward("apple", 1), h.reward)
        // Harvest reward plus the one-time "first harvest" achievement bonus.
        val achievement = com.fruvi.garden.domain.catalog.AchievementCatalog.byId("first_harvest")!!
        assertEquals(90L + h.reward.coins + achievement.coins, coins())
        assertEquals(GardenActionResult.NotAllowed, c.coordinator.harvest(0))
        assertEquals(1L, c.progress.currentStats()[Stat.HARVESTS])
        assertEquals(1L, c.progress.currentStats()[Stat.WATERINGS])
    }

    @Test fun `repeated watering never reaches harvest without real growth`() = runTest {
        giveCoins(100)
        c.coordinator.plant(0, "apple")
        repeat(10) { c.coordinator.water(0) }
        val plot = c.garden.plots.first().first { it.index == 0 }
        assertTrue(GardenRules.status(plot, time.nowMillis()).stage < PlantStage.HARVEST)
        assertEquals(1L, c.progress.currentStats()[Stat.WATERINGS])
    }

    @Test fun `planting needs coins and an unlocked fruit`() = runTest {
        assertEquals(GardenActionResult.InsufficientCoins, c.coordinator.plant(0, "apple"))
        giveCoins(500)
        assertEquals(GardenActionResult.NotAllowed, c.coordinator.plant(0, "dragonfruit"))
        assertEquals(GardenActionResult.NotAllowed, c.coordinator.plant(42, "apple"))
    }

    @Test fun `buying plots and upgrades charges correctly and caps`() = runTest {
        assertEquals(GardenActionResult.InsufficientCoins, c.coordinator.buyPlot())
        giveCoins(100_000)
        repeat(GardenRules.MAX_PLOTS - GardenRules.STARTING_PLOTS) { assertEquals(GardenActionResult.Success, c.coordinator.buyPlot()) }
        assertEquals(GardenActionResult.NotAllowed, c.coordinator.buyPlot())
        assertEquals(GardenRules.MAX_PLOTS, c.garden.plots.first().size)
        repeat(GardenRules.MAX_PLOT_LEVEL - 1) { assertEquals(GardenActionResult.Success, c.coordinator.upgradePlot(0)) }
        assertEquals(GardenActionResult.NotAllowed, c.coordinator.upgradePlot(0))
        assertEquals(GardenRules.MAX_PLOT_LEVEL, c.garden.plots.first().first { it.index == 0 }.level)
    }

    @Test fun `upgrading a growing plot keeps its progress`() = runTest {
        giveCoins(1000)
        c.coordinator.plant(0, "apple")
        time.advanceMinutes(2)
        val before = GardenRules.status(c.garden.plots.first().first { it.index == 0 }, time.nowMillis()).progress
        c.coordinator.upgradePlot(0)
        val after = GardenRules.status(c.garden.plots.first().first { it.index == 0 }, time.nowMillis()).progress
        assertEquals(before, after, 0.01f)
    }

    @Test fun `decorations are bought once and can be placed`() = runTest {
        assertEquals(PurchaseResult.INSUFFICIENT_COINS, c.coordinator.buyDecoration("fence"))
        giveCoins(500)
        assertEquals(PurchaseResult.SUCCESS, c.coordinator.buyDecoration("fence"))
        assertEquals(PurchaseResult.ALREADY_OWNED, c.coordinator.buyDecoration("fence"))
        assertEquals(PurchaseResult.NOT_AVAILABLE, c.coordinator.buyDecoration("castle"))
        assertEquals(380L, coins())
        c.garden.setDecorationPlaced("fence", false)
        assertEquals(false, c.garden.decorations.first()["fence"])
    }
    // endregion

    // region missions
    @Test fun `missions are three distinct types and stable for the day`() = runTest {
        val today = c.missions.observeToday(time.todayKey()).first()
        assertEquals(MissionCatalog.MISSIONS_PER_DAY, today.size)
        assertEquals(today.size, today.map { it.def.type }.toSet().size)
        assertEquals(today.map { it.def.id }, MissionCatalog.missionsFor(time.todayKey()).map { it.id })
    }

    @Test fun `mission progress caps at target and claims once`() = runTest {
        val key = time.todayKey()
        val m = c.missions.observeToday(key).first().first()
        val stat = m.def.type.stat!!
        assertFalse(c.coordinator.claimMission(m.def.id)) // not completed
        c.missions.onStat(stat, m.def.target * 10L)
        val updated = c.missions.observeToday(key).first().first { it.def.id == m.def.id }
        assertEquals(m.def.target, updated.progress)
        val before = coins()
        assertTrue(c.coordinator.claimMission(m.def.id))
        assertFalse(c.coordinator.claimMission(m.def.id))
        assertTrue(coins() >= before + m.def.coins)
    }

    @Test fun `a new local day brings fresh missions and old ones cannot be claimed`() = runTest {
        val day1 = time.todayKey()
        val m1 = c.missions.observeToday(day1).first().first()
        time.advanceMinutes(24 * 60)
        val day2 = c.missions.ensureToday()
        assertNotEquals(day1, day2)
        assertTrue(c.missions.observeToday(day2).first().all { it.progress == 0 && !it.claimed })
        c.missions.onStat(m1.def.type.stat!!, 10_000) // counts for today only
        if (MissionCatalog.missionsFor(day2).none { it.id == m1.def.id }) assertFalse(c.coordinator.claimMission(m1.def.id))
    }

    @Test fun `time zone change uses the new local date safely`() = runTest {
        time.now = 1_773_183_600_000L // 2026-03-10 23:00 UTC
        val utc = time.todayKey()
        time.zoneId = ZoneId.of("Asia/Ho_Chi_Minh") // already 2026-03-11 there
        val local = c.missions.ensureToday()
        assertEquals("2026-03-10", utc)
        assertEquals("2026-03-11", local)
        assertEquals(3, c.missions.observeToday(local).first().size)
    }

    @Test fun `game results advance matching missions`() = runTest {
        c.coordinator.recordGame("g1", GameResult(GameMode.CLASSIC, 300, 50, 5, 6, 0, 60, mapOf("apple" to 50), null, false))
        val today = c.missions.observeToday(time.todayKey()).first()
        today.filter { it.def.type == MissionType.SLICE_FRUITS }.forEach { assertTrue(it.progress > 0) }
        today.filter { it.def.type == MissionType.PLAY_GAMES }.forEach { assertEquals(1, it.progress) }
    }
    // endregion

    // region achievements
    @Test fun `achievements unlock once with their reward`() = runTest {
        val first = AchievementCatalog.byId("first_slice")!!
        c.coordinator.recordGame("g1", GameResult(GameMode.CLASSIC, 100, 5, 1, 1, 0, 30, mapOf("apple" to 5), null, false))
        val unlocked = c.achievements.unlocked.first()
        assertTrue(first.id in unlocked)
        assertTrue(c.progress.isGranted("ach:${first.id}"))
        assertTrue(c.achievements.evaluate().isEmpty()) // nothing re-unlocks
    }

    @Test fun `reset clears world progress and re-initialises`() = runTest {
        giveCoins(1000)
        c.coordinator.plant(0, "apple")
        c.coordinator.buyDecoration("fence")
        c.progress.resetAll()
        c.initialize()
        assertEquals(0L, coins())
        assertTrue(c.garden.plots.first().all { it.fruitId == null })
        assertTrue(c.garden.decorations.first().isEmpty())
        assertTrue(c.achievements.unlocked.first().isEmpty())
    }
    // endregion

    // region learning
    @Test fun `learning results reward once and keep the best stars`() = runTest {
        val first = c.coordinator.recordLearning("l1", "QUIZ", "EASY", 5, 6)
        assertTrue(first.newlyGranted)
        assertEquals(2, first.stars)
        assertFalse(c.coordinator.recordLearning("l1", "QUIZ", "EASY", 5, 6).newlyGranted)
        c.coordinator.recordLearning("l2", "QUIZ", "EASY", 1, 6)
        assertEquals(2, c.learning.stars.first()["QUIZ|EASY"])
        c.coordinator.recordLearning("l3", "QUIZ", "EASY", 6, 6)
        assertEquals(3, c.learning.stars.first()["QUIZ|EASY"])
        assertEquals(1L, c.progress.currentStats()[Stat.LEARNING_GAMES_TRIED])
        assertEquals(3L, c.progress.currentStats()[Stat.LEARNING_SESSIONS])
    }

    @Test fun `encyclopedia views count each fruit once`() = runTest {
        c.coordinator.recordUnique("encyclopedia:apple", Stat.ENCYCLOPEDIA_VIEWED)
        c.coordinator.recordUnique("encyclopedia:apple", Stat.ENCYCLOPEDIA_VIEWED)
        c.coordinator.recordUnique("encyclopedia:kiwi", Stat.ENCYCLOPEDIA_VIEWED)
        assertEquals(2L, c.progress.currentStats()[Stat.ENCYCLOPEDIA_VIEWED])
    }
    // endregion
}
