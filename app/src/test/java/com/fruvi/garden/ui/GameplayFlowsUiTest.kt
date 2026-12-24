package com.fruvi.garden.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.fruvi.garden.core.common.FakeTimeProvider
import com.fruvi.garden.core.di.AppContainer
import com.fruvi.garden.core.navigation.FruviNavHost
import com.fruvi.garden.core.navigation.Routes
import com.fruvi.garden.domain.model.GameMode
import com.fruvi.garden.domain.model.Stat
import com.fruvi.garden.feature.parent.ParentZoneScreen
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Game modes, results, settings, back navigation and state restoration through the real graph. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class GameplayFlowsUiTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
    private lateinit var c: AppContainer

    @Before fun setUp() {
        c = TestApp.container(rule.activity, FakeTimeProvider(1_773_136_800_000L))
        runBlocking { c.initialize() }
    }

    /**
     * The gameplay loop asks for a frame every vsync, so Compose never goes idle on an
     * auto-advancing clock. These tests drive the clock by hand instead.
     */
    private fun start(route: String) {
        rule.mainClock.autoAdvance = false
        rule.setContent { TestHost(c) { FruviNavHost(startDestination = route) } }
    }
    private fun tick() { rule.mainClock.advanceTimeBy(64); Thread.sleep(5) }
    private fun waitUntil(timeout: Long = 15_000, condition: () -> Boolean) = rule.waitUntil(timeout) { tick(); condition() }
    private fun waitFor(tag: String, timeout: Long = 15_000) = waitUntil(timeout) { exists(tag) }
    private fun exists(tag: String) = rule.onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()
    private fun pressBack() = rule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }

    /** Taps a mode card, repeating the tap if it landed while the previous screen was still fading out. */
    private fun openMode(mode: GameMode, opens: String) {
        waitUntil {
            if (!exists(opens) && exists("play_menu")) runCatching {
                rule.onNodeWithTag("play_menu").performScrollToNode(hasTestTag("mode_${mode.name}"))
                rule.onNodeWithTag("mode_${mode.name}").performClick()
            }
            repeat(10) { tick() }
            exists(opens)
        }
    }

    /**
     * Pauses a running round (if it has not already ended) and quits. Taps made while the screen is
     * still animating in are ignored by design (see popIfResumed), so this keeps tapping until it leaves.
     */
    private fun quitRound() {
        waitUntil {
            when {
                exists("results_headline") || exists("play_menu") -> true
                exists("quit_button") -> { runCatching { rule.onNodeWithTag("quit_button").performClick() }; false }
                exists("pause_button") -> { runCatching { rule.onNodeWithTag("pause_button").performClick() }; false }
                else -> false
            }
        }
    }

    @Test fun everySingleDeviceModeStartsFromThePlayMenu() {
        start(Routes.HOME)
        waitFor("tab_${Routes.PLAY}")
        rule.onNodeWithTag("tab_${Routes.PLAY}").performClick()
        for (mode in listOf(GameMode.CLASSIC, GameMode.TIME_ATTACK, GameMode.RELAX, GameMode.TAP)) {
            waitFor("play_menu")
            openMode(mode, "game_screen")
            quitRound()
            waitUntil(10_000) { exists("play_menu") || exists("results_headline") }
            if (exists("results_headline")) { rule.onNodeWithTag("results_home_button").performClick(); waitFor("tab_${Routes.PLAY}"); rule.onNodeWithTag("tab_${Routes.PLAY}").performClick() }
        }
        waitFor("play_menu")
        openMode(GameMode.CHALLENGE, "challenge_list")
        rule.onNodeWithTag("challenge_1").performClick()
        waitFor("game_screen")
    }

    @Test fun endingARoundShowsResultsAndSavesTheGame() {
        start(Routes.game(GameMode.TIME_ATTACK))
        waitFor("game_screen")
        waitUntil(15_000) {
            if (exists("end_round_button")) runCatching { rule.onNodeWithTag("end_round_button").performClick() }
            else if (exists("pause_button")) runCatching { rule.onNodeWithTag("pause_button").performClick() }
            exists("results_headline")
        }
        waitFor("play_again_button")
        waitUntil(8000) { (runBlocking { c.progress.currentStats()[Stat.GAMES_PLAYED] } ?: 0L) == 1L }
        rule.onNodeWithTag("results_home_button").performClick()
        waitFor("home_screen")
    }

    @Test fun systemBackPausesGameplayInsteadOfLeaving() {
        start(Routes.PLAY)
        waitFor("play_menu")
        openMode(GameMode.RELAX, "pause_button")
        repeat(20) { tick() } // let the enter transition finish
        // A retried menu tap may have landed on the new screen's pause button: start from a running round.
        if (exists("resume_button")) rule.onNodeWithTag("resume_button").performClick()
        waitUntil { !exists("resume_button") }
        pressBack()
        waitFor("resume_button")
        repeat(10) { tick() }
        pressBack() // back again resumes
        var ticks = 0
        while (exists("resume_button") && ticks++ < 300) tick() // pause overlay fades out
        assertFalse(exists("resume_button"))
        assertTrue(exists("game_screen"))
    }

    @Test fun backNavigationReturnsThroughNestedScreens() {
        start(Routes.SMOOTHIE)
        waitFor("smoothie_make")
        rule.onNodeWithTag("smoothie_make").performClick()
        waitFor("blend_button")
        pressBack()
        waitFor("smoothie_make")
        rule.onNodeWithTag("tab_${Routes.GARDEN}").performClick()
        waitFor("garden_screen")
        rule.onNodeWithTag("tab_${Routes.HOME}").performClick()
        waitFor("home_screen")
    }

    @Test fun settingsChangesPersistToDataStore() {
        start(Routes.SETTINGS)
        waitFor("settings_screen")
        rule.onNodeWithTag("mute_switch").performClick()
        waitUntil(5000) { runBlocking { c.settingsStore.current().muted } }
        rule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("reduced_motion_switch"))
        rule.onNodeWithTag("reduced_motion_switch").performClick()
        waitUntil(5000) { runBlocking { c.settingsStore.current().reducedMotion } }
        rule.onNodeWithTag("mute_switch").performClick()
        waitUntil(5000) { !runBlocking { c.settingsStore.current().muted } }
    }

    @Test fun parentZoneUnlockSurvivesActivityRecreation() {
        rule.mainClock.autoAdvance = false
        val restore = StateRestorationTester(rule)
        restore.setContent { TestHost(c) { ParentZoneScreen(onBack = {}, onNavigate = {}) } }
        waitFor("parent_gate")
        val q = rule.onNodeWithTag("gate_question").fetchSemanticsNode()
            .config[androidx.compose.ui.semantics.SemanticsProperties.Text].first().text
        val (a, b) = Regex("(\\d+)\\D+(\\d+)").find(q)!!.destructured
        (a.toInt() * b.toInt()).toString().forEach { rule.onNodeWithTag("key_$it").performClick() }
        rule.onNodeWithTag("key_OK").performClick()
        waitFor("parent_content")
        restore.emulateSavedInstanceStateRestore()
        waitFor("parent_content")
        assertEquals(false, exists("parent_gate"))
    }
}
