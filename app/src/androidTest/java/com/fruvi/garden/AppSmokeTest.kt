package com.fruvi.garden

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented smoke test for a real device or emulator: launches the production activity with
 * its real database, settings and audio, leaves the splash screen and visits every bottom tab.
 * Run with `./gradlew connectedDebugAndroidTest`.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class AppSmokeTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun waitFor(tag: String) = rule.waitUntilAtLeastOneExists(hasTestTag(tag), 15_000)

    /** The splash screen moves on by itself; tap it if it is still showing. */
    private fun openHome() {
        rule.waitUntil(15_000) {
            if (rule.onAllNodes(hasTestTag("splash")).fetchSemanticsNodes().isNotEmpty()) {
                runCatching { rule.onNodeWithTag("splash").performClick() }
            }
            rule.onAllNodes(hasTestTag("home_screen")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test fun launchesAndVisitsEveryTab() {
        openHome()
        listOf("play" to "play_menu", "smoothie" to "smoothie_lab", "garden" to "garden_screen",
            "collection" to "collection_screen", "settings" to "settings_screen", "home" to "home_screen").forEach { (route, tag) ->
            rule.onNodeWithTag("tab_$route").performClick()
            waitFor(tag)
        }
    }

    @Test fun parentZoneStaysLockedWithoutTheAnswer() {
        openHome()
        rule.onNodeWithTag("tab_settings").performClick()
        waitFor("settings_screen")
        rule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("link_parent"))
        rule.onNodeWithTag("link_parent").performClick()
        waitFor("parent_gate")
        rule.onNodeWithTag("key_OK").performClick()
        waitFor("parent_gate")
    }
}
