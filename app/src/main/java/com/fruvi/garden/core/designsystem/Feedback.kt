package com.fruvi.garden.core.designsystem

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fruvi.garden.domain.catalog.FruitCatalog
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ToastKind { INFO, SUCCESS, COINS, TROPHY, ERROR }

data class ToastMessage(val id: Long, val text: String, val kind: ToastKind, val fruitId: String? = null)

/** App-wide transient message queue (purchase results, achievement unlocks, errors). */
class Toaster {
    private val _current = MutableStateFlow<ToastMessage?>(null)
    val current: StateFlow<ToastMessage?> = _current.asStateFlow()
    private var nextId = 0L

    fun show(text: String, kind: ToastKind = ToastKind.INFO, fruitId: String? = null) {
        _current.value = ToastMessage(++nextId, text, kind, fruitId)
    }

    fun dismiss(id: Long) = _current.update { if (it?.id == id) null else it }
}

val LocalToaster = staticCompositionLocalOf { Toaster() }

@Composable
fun ToastHost(toaster: Toaster, modifier: Modifier = Modifier) {
    val message by toaster.current.collectAsStateWithLifecycle()
    val last = remember { arrayOfNulls<ToastMessage>(1) }
    message?.let { last[0] = it }
    LaunchedEffect(message?.id) {
        val m = message ?: return@LaunchedEffect
        delay(2800)
        toaster.dismiss(m.id)
    }
    AnimatedVisibility(
        visible = message != null,
        modifier = modifier,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
    ) {
        val m = last[0] ?: return@AnimatedVisibility
        val shape = RoundedCornerShape(22.dp)
        val accent = when (m.kind) {
            ToastKind.ERROR -> FruviColors.Strawberry
            ToastKind.TROPHY -> FruviColors.Coin
            ToastKind.COINS -> FruviColors.CoinDark
            ToastKind.SUCCESS -> FruviColors.Leaf
            ToastKind.INFO -> FruviColors.Sky
        }
        Row(
            Modifier
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxWidth()
                .shadow(8.dp, shape)
                .clip(shape)
                .background(Fruvi.palette.card)
                .border(3.dp, accent, shape)
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .semantics { liveRegion = LiveRegionMode.Polite }
                .testTag("toast"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when {
                m.fruitId != null && FruitCatalog.byId(m.fruitId) != null ->
                    FruitImage(FruitCatalog.require(m.fruitId).visual, null, Modifier.size(32.dp))
                m.kind == ToastKind.TROPHY -> GameIconView(GameIcon.TROPHY, Modifier.size(32.dp))
                m.kind == ToastKind.COINS -> CoinIcon(Modifier.size(28.dp))
                m.kind == ToastKind.ERROR -> GameIconView(GameIcon.INFO, Modifier.size(28.dp), accent = FruviColors.Strawberry)
                else -> GameIconView(GameIcon.INFO, Modifier.size(28.dp), accent = accent)
            }
            Spacer(Modifier.width(10.dp))
            Text(m.text, style = MaterialTheme.typography.titleSmall, color = Fruvi.palette.text)
        }
    }
}
