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

    private fun screen(route: String, name: String, dark: Boolean = false, advanceMs: Long = 1500) {
        val container = TestApp.container(rule.activity)
        rule.mainClock.autoAdvance = false
        rule.setContent { TestHost(container, dark) { FruviNavHost(startDestination = route) } }
        rule.mainClock.advanceTimeBy(advanceMs)
        save(name)
    }

    @Test fun home() { enabled(); screen(Routes.HOME, "home") }
    @Test fun homeDark() { enabled(); screen(Routes.HOME, "home_dark", dark = true) }
    @Test fun play() { enabled(); screen(Routes.PLAY, "play") }
    @Test fun challenges() { enabled(); screen(Routes.CHALLENGES, "challenges") }
    @Test fun splash() { enabled(); screen(Routes.SPLASH, "splash", advanceMs = 400) }
    @Test fun settings() { enabled(); screen(Routes.SETTINGS, "settings") }
    @Test fun gameplay() { enabled(); screen(Routes.game(com.fruvi.garden.domain.model.GameMode.CLASSIC), "game_classic", advanceMs = 3500) }
}
