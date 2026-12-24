package com.fruvi.garden.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.fruvi.garden.core.common.FakeTimeProvider
import com.fruvi.garden.core.di.AppContainer
import com.fruvi.garden.core.navigation.FruviNavHost
import com.fruvi.garden.core.navigation.Routes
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

/** Phase 3 flows through the real navigation graph. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class EducationFlowsUiTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
    private lateinit var c: AppContainer
    private val time = FakeTimeProvider(1_773_136_800_000L)

    @Before fun setUp() {
        c = TestApp.container(rule.activity, time)
        runBlocking { c.initialize() }
    }

    private fun start(route: String) = rule.setContent { TestHost(c) { FruviNavHost(startDestination = route) } }
    private fun waitFor(tag: String, timeout: Long = 8000) = rule.waitUntilAtLeastOneExists(hasTestTag(tag), timeout)
    private fun exists(tag: String) = rule.onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()

    @Test fun learningRoundCompletesAndSavesResult() {
        start(Routes.LEARNING)
        waitFor("learning_menu")
        rule.onNodeWithTag("learn_RECOGNITION").performClick()
        waitFor("quiz_screen")
        // Answer every question (first option each time) until the result screen appears.
        rule.waitUntil(30_000) {
            if (exists("learning_result")) true else {
                if (exists("option_0") && !exists("feedback")) runCatching { rule.onNodeWithTag("option_0").performClick() }
                rule.mainClock.advanceTimeBy(300)
                false
            }
        }
        waitFor("result_stars")
        assertEquals(1L, runBlocking { c.progress.currentStats()[Stat.LEARNING_SESSIONS] })
        assertTrue(runBlocking { c.learning.stars.first() }.containsKey("RECOGNITION|EASY"))
    }

    @Test fun memoryBoardFlipsCards() {
        start(Routes.learningGame("MEMORY", "EASY"))
        waitFor("memory_screen")
        rule.onNodeWithTag("card_0").performClick()
        rule.mainClock.advanceTimeBy(400)
        val desc = rule.onNodeWithTag("card_0").fetchSemanticsNode().config[SemanticsProperties.ContentDescription].first()
        assertTrue(desc != "Hidden card")
    }

    @Test fun encyclopediaShowsBothLanguagesAndCountsView() {
        start(Routes.ENCYCLOPEDIA)
        waitFor("encyclopedia_list")
        rule.onNodeWithTag("fruit_apple").performClick()
        waitFor("fruit_detail")
        rule.onNodeWithTag("other_language_name").assertExistsWithText("Táo")
        rule.onNodeWithTag("pronunciation").assertExistsWithText("AP-uhl")
        rule.onNodeWithTag("next_fruit").performScrollTo().performClick()
        waitFor("fruit_detail")
        rule.waitUntil(5000) { runCatching { rule.onNodeWithTag("pronunciation").assertExistsWithText("AP-uhl", negate = true) }.isSuccess }
    }

    @Test fun parentGateRequiresCorrectAnswer() {
        start(Routes.PARENT)
        waitFor("parent_gate")
        val q = rule.onNodeWithTag("gate_question").fetchSemanticsNode().config[SemanticsProperties.Text].first().text
        val (a, b) = Regex("(\\d+)\\D+(\\d+)").find(q)!!.destructured
        // A wrong answer keeps the gate closed.
        rule.onNodeWithTag("key_1").performClick(); rule.onNodeWithTag("key_OK").performClick()
        assertTrue(exists("parent_gate"))
        val q2 = rule.onNodeWithTag("gate_question").fetchSemanticsNode().config[SemanticsProperties.Text].first().text
        val (a2, b2) = Regex("(\\d+)\\D+(\\d+)").find(q2)!!.destructured
        (a2.toInt() * b2.toInt()).toString().forEach { rule.onNodeWithTag("key_$it").performClick() }
        rule.onNodeWithTag("key_OK").performClick()
        waitFor("parent_content")
        assertTrue(a.isNotEmpty() && b.isNotEmpty())
    }

    @Test fun resetNeedsTwoConfirmations() {
        runBlocking { c.progress.grantOnce("coins", Reward(500, 0)) }
        start(Routes.PARENT)
        waitFor("parent_gate")
        val q = rule.onNodeWithTag("gate_question").fetchSemanticsNode().config[SemanticsProperties.Text].first().text
        val (a, b) = Regex("(\\d+)\\D+(\\d+)").find(q)!!.destructured
        (a.toInt() * b.toInt()).toString().forEach { rule.onNodeWithTag("key_$it").performClick() }
        rule.onNodeWithTag("key_OK").performClick()
        waitFor("parent_content")
        rule.onNodeWithTag("reset_button").performScrollTo().performClick()
        waitFor("reset_dialog")
        rule.onNodeWithTag("reset_confirm").performClick() // step 1 → final check
        assertEquals(500L, runBlocking { c.progress.currentPlayer().coins })
        rule.onNodeWithTag("reset_confirm").performClick()
        rule.waitUntil(8000) { !exists("reset_dialog") }
        Thread.sleep(500)
        rule.waitUntil(8000) { runBlocking { c.progress.currentPlayer().coins } == 0L }
    }

    @Test fun twoPlayerMatchAlternatesTurnsAndShowsWinner() {
        start(Routes.TWO_PLAYER)
        waitFor("two_player_start")
        rule.onNodeWithTag("two_player_start").performClick()
        waitFor("ready_button")
        rule.onNodeWithTag("ready_button").performClick()
        endRound()
        waitFor("match_HANDOFF")
        rule.onNodeWithTag("ready_button").assertExists()
        rule.onNodeWithTag("ready_button").performClick()
        endRound()
        waitFor("match_winner")
        assertEquals(2L, runBlocking { c.progress.currentStats()[Stat.TWO_PLAYER_GAMES] })
    }

    /** Ends the current round: via pause → end round, or by letting the auto-advancing test clock run it out. */
    private fun endRound() {
        rule.waitUntil(40_000) {
            if (exists("end_round_button")) runCatching { rule.onNodeWithTag("end_round_button").performClick() }
            else if (exists("pause_button")) runCatching { rule.onNodeWithTag("pause_button").performClick() }
            exists("match_HANDOFF") || exists("match_winner")
        }
    }

    @Test fun twoPlayerRespectsParentSetting() {
        runBlocking { c.settingsStore.setTwoPlayer(false) }
        start(Routes.TWO_PLAYER)
        rule.waitUntil(5000) { !exists("two_player_menu") && !exists("two_player_start") }
    }

    @Test fun musicPadsRecordNotes() {
        start(Routes.MUSIC)
        waitFor("music_screen")
        repeat(10) { rule.onNodeWithTag("pad_${it % 8}").performClick() }
        rule.waitUntil(5000) { runCatching { runBlocking { c.progress.currentStats()[Stat.MUSIC_NOTES] } == 10L }.getOrDefault(false) }
    }

    @Test fun settingsLinksReachPrivacyAndAbout() {
        start(Routes.SETTINGS)
        waitFor("settings_screen")
        rule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("link_${Routes.PRIVACY}"))
        rule.onNodeWithTag("link_${Routes.PRIVACY}").performClick()
        waitFor("privacy_screen")
        rule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        waitFor("settings_screen")
        rule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("link_${Routes.ABOUT}"))
        rule.onNodeWithTag("link_${Routes.ABOUT}").performClick()
        waitFor("about_version")
    }
}

private fun androidx.compose.ui.test.SemanticsNodeInteraction.assertExistsWithText(text: String, negate: Boolean = false) {
    val all = fetchSemanticsNode().config.getOrElse(SemanticsProperties.Text) { emptyList() }.joinToString { it.text }
    val has = all.contains(text)
    if (has == negate) throw AssertionError("text '$text' ${if (negate) "present" else "missing"} in '$all'")
}
