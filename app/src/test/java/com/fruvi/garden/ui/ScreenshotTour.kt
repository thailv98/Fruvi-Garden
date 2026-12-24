package com.fruvi.garden.ui

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.fruvi.garden.core.designsystem.FruitImage
import com.fruvi.garden.core.navigation.FruviNavHost
import com.fruvi.garden.core.navigation.Routes
import com.fruvi.garden.domain.catalog.FruitCatalog
import org.junit.Assume
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Renders key screens to PNG files for visual review (build/screenshots). Runs only when
 * -Dfruvi.screenshots=true is passed so normal test runs stay fast.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class ScreenshotTour {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private fun save(name: String) {
        rule.mainClock.advanceTimeByFrame()
        val view = rule.activity.window.decorView.rootView
        val bmp: Bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(android.graphics.Canvas(bmp))
        val dir = File(System.getProperty("fruvi.screenshotDir") ?: "build/screenshots").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun enabled() = Assume.assumeTrue(System.getProperty("fruvi.screenshots") == "true")

    @OptIn(ExperimentalLayoutApi::class)
    @Test fun fruitGallery() {
        enabled()
        rule.setContent {
            FlowRow(Modifier.fillMaxSize().background(Color(0xFFFFF8E7)), horizontalArrangement = Arrangement.Center) {
                FruitCatalog.all.forEach { f ->
                    Column { FruitImage(f.visual, f.id, Modifier.size(80.dp)); Text(f.id) }
                }
            }
        }
        save("fruit_gallery")
    }

    private fun screen(
        route: String, name: String, dark: Boolean = false, advanceMs: Long = 1500,
        seed: suspend (com.fruvi.garden.core.di.AppContainer) -> Unit = {},
    ) {
        val container = TestApp.container(rule.activity)
        kotlinx.coroutines.runBlocking { container.initialize(); seed(container) }
        rule.mainClock.autoAdvance = false
        rule.setContent { TestHost(container, dark) { FruviNavHost(startDestination = route) } }
        // Let real database threads finish while stepping the paused frame clock.
        var left = advanceMs
        while (left > 0) {
            Thread.sleep(40)
            val step = minOf(100L, left)
            rule.mainClock.advanceTimeBy(step)
            left -= step
        }
        save(name)
    }

    @Test fun home() { enabled(); screen(Routes.HOME, "home") }
    @Test fun homeDark() { enabled(); screen(Routes.HOME, "home_dark", dark = true) }
    @Test fun play() { enabled(); screen(Routes.PLAY, "play") }
    @Test fun challenges() { enabled(); screen(Routes.CHALLENGES, "challenges") }
    @Test fun splash() { enabled(); screen(Routes.SPLASH, "splash", advanceMs = 400) }
    @Test fun settings() { enabled(); screen(Routes.SETTINGS, "settings") }
    @Test fun gameplay() { enabled(); screen(Routes.game(com.fruvi.garden.domain.model.GameMode.CLASSIC), "game_classic", advanceMs = 3500) }

    private val richGarden: suspend (com.fruvi.garden.core.di.AppContainer) -> Unit = { c ->
        c.progress.grantOnce("seed", com.fruvi.garden.domain.model.Reward(3000, 900))
        c.coordinator.afterChange()
        c.coordinator.buyPlot(); c.coordinator.buyPlot()
        listOf("apple", "banana", "orange", "strawberry").forEachIndexed { i, f -> c.coordinator.plant(i, f) }
        c.coordinator.buyDecoration("fence"); c.coordinator.buyDecoration("windmill"); c.coordinator.buyDecoration("pond")
        com.fruvi.garden.domain.catalog.RecipeCatalog.all.filter { r -> r.ingredients.all { it in c.progress.currentUnlocked() } }
            .take(4).forEachIndexed { i, r -> c.coordinator.blend("shot$i", r.ingredients.toList()) }
    }

    @Test fun smoothieLab() { enabled(); screen(Routes.SMOOTHIE, "smoothie_lab", seed = richGarden) }
    @Test fun ingredients() { enabled(); screen(Routes.SMOOTHIE_SELECT, "smoothie_select", seed = richGarden) }
    @Test fun blender() { enabled(); screen(Routes.smoothieBlend(listOf("strawberry", "banana", "orange")), "smoothie_blender", advanceMs = 2000) }
    @Test fun smoothieResult() { enabled(); screen(Routes.smoothieResult(listOf("strawberry", "banana"), "abc"), "smoothie_result", advanceMs = 5000) }
    @Test fun recipeBook() { enabled(); screen(Routes.RECIPE_BOOK, "recipe_book", seed = richGarden) }
    @Test fun garden() { enabled(); screen(Routes.GARDEN, "garden", seed = richGarden) }
    @Test fun gardenDark() { enabled(); screen(Routes.GARDEN, "garden_dark", dark = true, seed = richGarden) }
    @Test fun plantDetails() { enabled(); screen(Routes.plantDetails(1), "plant_details", seed = richGarden) }
    @Test fun seedPicker() { enabled(); screen(Routes.plantDetails(4), "seed_picker", advanceMs = 5000, seed = richGarden) }
    @Test fun gardenShop() { enabled(); screen(Routes.GARDEN_SHOP, "garden_shop", seed = richGarden) }
    @Test fun collection() { enabled(); screen(Routes.COLLECTION, "collection", seed = richGarden) }
    @Test fun profile() { enabled(); screen(Routes.PROFILE, "profile", seed = richGarden) }
    @Test fun achievements() { enabled(); screen(Routes.ACHIEVEMENTS, "achievements", seed = richGarden) }
    @Test fun missions() { enabled(); screen(Routes.MISSIONS, "missions", seed = richGarden) }
    @Test fun learningMenu() { enabled(); screen(Routes.LEARNING, "learning_menu") }
    @Test fun learningQuiz() { enabled(); screen(Routes.learningGame("COUNTING", "MEDIUM"), "learning_counting") }
    @Test fun learningShadow() { enabled(); screen(Routes.learningGame("SHADOWS", "HARD"), "learning_shadows") }
    @Test fun learningMemory() { enabled(); screen(Routes.learningGame("MEMORY", "MEDIUM"), "learning_memory") }
    @Test fun learningResult() { enabled(); screen(Routes.learningResult("QUIZ", "EASY", 5, 6, "shot"), "learning_result") }
    @Test fun encyclopedia() { enabled(); screen(Routes.ENCYCLOPEDIA, "encyclopedia") }
    @Test fun fruitDetail() { enabled(); screen(Routes.fruitDetail("dragonfruit"), "fruit_detail") }
    @Config(qualifiers = "+vi") @Test fun fruitDetailVi() { enabled(); screen(Routes.fruitDetail("mango"), "fruit_detail_vi") }
    @Config(qualifiers = "+vi") @Test fun learningMenuVi() { enabled(); screen(Routes.LEARNING, "learning_menu_vi") }
    @Test fun twoPlayer() { enabled(); screen(Routes.TWO_PLAYER, "two_player") }
    @Test fun twoPlayerMatch() { enabled(); screen(Routes.TWO_PLAYER_GAME, "two_player_ready") }
    @Test fun music() { enabled(); screen(Routes.MUSIC, "music") }
    @Test fun parentGate() { enabled(); screen(Routes.PARENT, "parent_gate") }
    @Test fun privacy() { enabled(); screen(Routes.PRIVACY, "privacy") }
    @Test fun about() { enabled(); screen(Routes.ABOUT, "about") }
    @Test fun homeRich() { enabled(); screen(Routes.HOME, "home_rich", seed = richGarden) }
}
