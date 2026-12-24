package com.fruvi.garden.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.fruvi.garden.core.common.FakeTimeProvider
import com.fruvi.garden.core.di.AppContainer
import com.fruvi.garden.core.navigation.FruviNavHost
import com.fruvi.garden.core.navigation.Routes
import com.fruvi.garden.domain.catalog.RecipeCatalog
import com.fruvi.garden.domain.model.GardenRules
import com.fruvi.garden.domain.model.Reward
import com.fruvi.garden.domain.model.Stat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** End-to-end Phase 2 flows driven through the real navigation graph. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class WorldFlowsUiTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
    private lateinit var c: AppContainer
    private val time = FakeTimeProvider(1_773_136_800_000L)

    @Before fun setUp() {
        c = TestApp.container(rule.activity, time)
        runBlocking { c.initialize() }
    }

    private fun start(route: String = Routes.HOME) {
        rule.setContent { TestHost(c) { FruviNavHost(startDestination = route) } }
    }

    private fun waitFor(tag: String, timeout: Long = 8000) = rule.waitUntilAtLeastOneExists(hasTestTag(tag), timeout)

    @Test fun bottomBarReachesEveryTab() {
        start()
        listOf(Routes.PLAY to "play_menu", Routes.SMOOTHIE to "smoothie_lab", Routes.GARDEN to "garden_screen",
            Routes.COLLECTION to "collection_screen", Routes.SETTINGS to "settings_screen", Routes.HOME to "home_screen").forEach { (route, tag) ->
            rule.onNodeWithTag("tab_$route").performClick()
            waitFor(tag)
        }
    }

    @Test fun smoothieFlowDiscoversRecipeAndRewardsOnce() {
        val recipe = RecipeCatalog.all.first { r -> r.ingredients.all { it in runBlocking { c.progress.currentUnlocked() } } }
        start(Routes.SMOOTHIE)
        waitFor("smoothie_make")
        rule.onNodeWithTag("smoothie_make").performClick()
        waitFor("blend_button")
        rule.onNodeWithTag("blend_button").assertIsNotEnabled()
        recipe.ingredients.forEach { id ->
            rule.onNodeWithTag("ingredient_${id}").performClick()
        }
        rule.onNodeWithTag("blend_button").assertIsEnabled().performClick()
        waitFor("smoothie_result", 15_000)
        waitFor("new_discovery")
        val discovered = runBlocking { c.smoothies.discovered.first() }
        assertEquals(1, discovered[recipe.id])
        assertEquals(1L, runBlocking { c.progress.currentStats()[Stat.SMOOTHIES_MADE] })
        assertTrue(runBlocking { c.progress.currentPlayer().coins } > 0)
        rule.onNodeWithTag("smoothie_again").performClick()
        waitFor("blend_button")
    }

    @Test fun gardenPlantWaterAndHarvest() {
        runBlocking { c.progress.grantOnce("coins", Reward(200, 0)) }
        start(Routes.GARDEN)
        waitFor("plot_0")
        rule.onNodeWithTag("plot_0").performClick()
        waitFor("seed_list")
        rule.onNodeWithTag("plant_apple").performClick()
        waitFor("plant_details")
        rule.onNodeWithTag("water_button").performClick()
        rule.waitUntil(5000) { runCatching { rule.onNodeWithTag("water_button").assertIsNotEnabled() }.isSuccess }
        assertEquals(1L, runBlocking { c.progress.currentStats()[Stat.WATERINGS] })
        rule.onNodeWithTag("harvest_button").assertIsNotEnabled()
        time.advanceMinutes(30) // offline growth
        rule.waitUntil(5000) {
            runCatching { rule.onNodeWithTag("harvest_button").assertIsEnabled() }.isSuccess
        }
        rule.onNodeWithTag("harvest_button").performClick()
        waitFor("seed_list") // plot is empty again
        assertEquals(1L, runBlocking { c.progress.currentStats()[Stat.HARVESTS] })
    }

    @Test fun gardenShopBuysPlotAndDecoration() {
        runBlocking { c.progress.grantOnce("coins", Reward(1000, 0)) }
        start(Routes.GARDEN_SHOP)
        waitFor("buy_plot_button")
        rule.onNodeWithTag("buy_plot_button").performClick()
        waitFor("plots_owned_${GardenRules.STARTING_PLOTS + 1}")
        rule.onNodeWithTag("garden_shop").performScrollToNode(hasTestTag("buy_decor_fence"))
        rule.onNodeWithTag("buy_decor_fence").performClick()
        waitFor("place_decor_fence")
        assertTrue(runBlocking { c.garden.decorations.first() }.containsKey("fence"))
    }

    @Test fun collectionUnlocksFruitWithCoins() {
        runBlocking { c.progress.grantOnce("coins", Reward(1000, 0)) }
        start(Routes.COLLECTION)
        waitFor("collection_screen")
        rule.onNodeWithTag("collection_screen").performScrollToNode(hasTestTag("collection_kiwi"))
        rule.onNodeWithTag("collection_kiwi").performClick()
        waitFor("unlock_button")
        rule.onNodeWithTag("unlock_button").performClick()
        waitFor("learn_more_button")
        assertTrue("kiwi" in runBlocking { c.progress.currentUnlocked() })
    }

    @Test fun missionCanBeClaimedOnceWhenComplete() {
        val mission = runBlocking { c.missions.observeToday(time.todayKey()).first().first() }
        runBlocking { c.missions.onStat(mission.def.type.stat!!, mission.def.target.toLong()) }
        start(Routes.MISSIONS)
        waitFor("claim_${mission.def.id}")
        rule.onNodeWithTag("claim_${mission.def.id}").assertIsEnabled().performClick()
        waitFor("claimed_${mission.def.id}")
        assertEquals(1L, runBlocking { c.progress.currentStats()[Stat.MISSIONS_CLAIMED] })
        assertTrue(runBlocking { c.progress.currentPlayer().coins } >= mission.def.coins)
    }

    @Test fun profileNameIsSaved() {
        start(Routes.PROFILE)
        waitFor("profile_name_field")
        rule.onNodeWithTag("profile_name_field").performTextReplacement("Mango Kid")
        rule.onNodeWithTag("profile_save").performClick()
        rule.waitUntil(5000) { runCatching { rule.onNodeWithTag("profile_save").assertIsNotEnabled() }.isSuccess }
        assertEquals("Mango Kid", runBlocking { c.progress.currentPlayer().name })
    }
}

