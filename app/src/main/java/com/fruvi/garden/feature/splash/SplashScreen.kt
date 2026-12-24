package com.fruvi.garden.feature.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fruvi.garden.R
import com.fruvi.garden.core.designsystem.Fruvi
import com.fruvi.garden.core.designsystem.FruitImage
import com.fruvi.garden.core.designsystem.FruviLogo
import com.fruvi.garden.core.designsystem.GardenBackground
import com.fruvi.garden.core.di.LocalAppContainer
import com.fruvi.garden.domain.catalog.FruitCatalog
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Animated in-app intro shown after the system splash. Tap anywhere to skip. */
@Composable
fun SplashScreen(onDone: () -> Unit) {
    val container = LocalAppContainer.current
    val scale = remember { Animatable(0.3f) }
    val fade = remember { Animatable(0f) }
    val drop = remember { Animatable(-300f) }
    val reduced = Fruvi.reducedMotion
    LaunchedEffect(Unit) {
        launch { container.initialize() }
        if (reduced) {
            scale.snapTo(1f); fade.snapTo(1f); drop.snapTo(0f)
            delay(600)
        } else {
            launch { scale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow)) }
            launch { fade.animateTo(1f, tween(500)) }
            drop.animateTo(0f, tween(700, easing = FastOutSlowInEasing))
            delay(700)
        }
        onDone()
    }
    GardenBackground(Modifier.clickable(onClick = onDone).testTag("splash")) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center) {
            Row(Modifier.offset { androidx.compose.ui.unit.IntOffset(0, drop.value.dp.roundToPx()) }) {
                listOf("apple", "banana", "watermelon", "grapes").forEachIndexed { i, id ->
                    FruitImage(FruitCatalog.require(id).visual, null, Modifier.size(56.dp), rotation = (i - 1.5f) * 12f)
                }
            }
            Spacer(Modifier.height(16.dp))
            Box(Modifier.scale(scale.value)) { FruviLogo() }
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.tagline), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text, modifier = Modifier.alpha(fade.value))
        }
    }
}
