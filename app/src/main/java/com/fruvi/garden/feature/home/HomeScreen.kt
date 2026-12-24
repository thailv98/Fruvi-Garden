package com.fruvi.garden.feature.home

import androidx.annotation.StringRes
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fruvi.garden.R
import com.fruvi.garden.core.designsystem.CoinChip
import com.fruvi.garden.core.designsystem.Fruvi
import com.fruvi.garden.core.designsystem.FruitImage
import com.fruvi.garden.core.designsystem.FruviColors
import com.fruvi.garden.core.designsystem.FruviLogo
import com.fruvi.garden.core.designsystem.FruviProgressBar
import com.fruvi.garden.core.designsystem.GameButton
import com.fruvi.garden.core.designsystem.GameCard
import com.fruvi.garden.core.designsystem.GameIcon
import com.fruvi.garden.core.designsystem.GameIconView
import com.fruvi.garden.core.designsystem.GardenBackground
import com.fruvi.garden.core.designsystem.SectionTitle
import com.fruvi.garden.core.di.LocalAppContainer
import com.fruvi.garden.core.navigation.Routes
import com.fruvi.garden.domain.catalog.FruitCatalog
import com.fruvi.garden.domain.model.DailyMission
import com.fruvi.garden.domain.model.LevelCurve
import com.fruvi.garden.domain.model.PlayerProfile

data class QuickAccess(val route: String, @StringRes val label: Int, val icon: GameIcon, val accent: Color)

val HOME_QUICK_ACCESS = listOf(
    QuickAccess(Routes.PLAY, R.string.tab_play, GameIcon.PLAY, FruviColors.Strawberry),
    QuickAccess(Routes.SMOOTHIE, R.string.tab_smoothie, GameIcon.SMOOTHIE, FruviColors.Strawberry),
    QuickAccess(Routes.GARDEN, R.string.tab_garden, GameIcon.GARDEN, FruviColors.Leaf),
    QuickAccess(Routes.COLLECTION, R.string.tab_collection, GameIcon.COLLECTION, FruviColors.Lemon),
    QuickAccess(Routes.MISSIONS, R.string.quick_missions, GameIcon.MISSION, FruviColors.Orange),
    QuickAccess(Routes.ACHIEVEMENTS, R.string.quick_trophies, GameIcon.TROPHY, FruviColors.Coin),
    QuickAccess(Routes.LEARNING, R.string.quick_learn, GameIcon.BOOK, FruviColors.Sky),
    QuickAccess(Routes.ENCYCLOPEDIA, R.string.quick_fruit_book, GameIcon.INFO, FruviColors.Orange),
    QuickAccess(Routes.MUSIC, R.string.quick_music, GameIcon.MUSIC, FruviColors.Grape),
)

@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit,
    onPlayNow: () -> Unit,
    missions: List<DailyMission> = emptyList(),
    quickAccess: List<QuickAccess> = HOME_QUICK_ACCESS,
) {
    val container = LocalAppContainer.current
    val player by container.progress.player.collectAsStateWithLifecycle(initialValue = PlayerProfile("", "apple", 0, 0))
    val unlocked by container.progress.unlockedFruits.collectAsStateWithLifecycle(initialValue = emptySet())

    GardenBackground {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).testTag("home_screen"),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                GameCard(Modifier.weight(1f), onClick = { onNavigate(Routes.PROFILE) }, contentPadding = 10.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FruitImage(FruitCatalog.require(player.avatarFruit).visual, null, Modifier.size(44.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                stringResource(R.string.home_greeting, player.name), style = MaterialTheme.typography.titleSmall,
                                color = Fruvi.palette.text, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            )
                            Text(stringResource(R.string.home_level, player.level), style = MaterialTheme.typography.labelLarge, color = FruviColors.LeafDark)
                            FruviProgressBar(LevelCurve.progressInLevel(player.xp), Modifier.fillMaxWidth())
                            val toNext = LevelCurve.xpToNextLevel(player.xp)
                            Text(
                                if (toNext > 0) stringResource(R.string.home_xp, toNext.toInt()) else stringResource(R.string.home_max_level),
                                style = MaterialTheme.typography.labelSmall, color = Fruvi.palette.textMuted,
                            )
                        }
                    }
                }
                Spacer(Modifier.width(10.dp))
                CoinChip(player.coins, Modifier.testTag("home_coins"))
            }
            Spacer(Modifier.height(18.dp))
            BouncingLogo()
            Text(stringResource(R.string.tagline), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            GameButton(
                stringResource(R.string.home_play_now), onPlayNow,
                Modifier.fillMaxWidth(0.8f).testTag("play_now"), height = 68.dp,
                textStyle = MaterialTheme.typography.headlineSmall,
            )
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                GameCard(Modifier.weight(1f), onClick = { onNavigate(Routes.COLLECTION) }) {
                    Text(stringResource(R.string.home_fruits_unlocked), style = MaterialTheme.typography.labelLarge, color = Fruvi.palette.textMuted)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FruitImage(FruitCatalog.require("grapes").visual, null, Modifier.size(36.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            stringResource(R.string.home_fruit_count, unlocked.size, FruitCatalog.all.size),
                            style = MaterialTheme.typography.titleLarge, color = Fruvi.palette.text,
                            modifier = Modifier.testTag("home_fruit_count"),
                        )
                    }
                }
                if (missions.isNotEmpty()) {
                    GameCard(Modifier.weight(1f), onClick = { onNavigate(Routes.MISSIONS) }) {
                        Text(stringResource(R.string.home_daily_missions), style = MaterialTheme.typography.labelLarge, color = Fruvi.palette.textMuted)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            GameIconView(GameIcon.MISSION, Modifier.size(32.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                stringResource(R.string.home_missions_progress, missions.count { it.completed }, missions.size),
                                style = MaterialTheme.typography.titleSmall, color = Fruvi.palette.text,
                            )
                        }
                        FruviProgressBar(missions.map { it.fraction }.average().toFloat(), Modifier.fillMaxWidth(), color = FruviColors.Orange)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            SectionTitle(stringResource(R.string.home_quick_access), Modifier.align(Alignment.Start))
            quickAccess.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                    row.forEach { item ->
                        GameCard(Modifier.weight(1f).testTag("quick_${item.route}"), onClick = { onNavigate(item.route) }, contentPadding = 10.dp) {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                GameIconView(item.icon, Modifier.size(40.dp), accent = item.accent)
                            }
                            Text(
                                stringResource(item.label), style = MaterialTheme.typography.labelLarge, color = Fruvi.palette.text,
                                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(), maxLines = 2,
                            )
                        }
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            Spacer(Modifier.height(90.dp))
        }
    }
}

@Composable
private fun BouncingLogo() {
    val reduced = Fruvi.reducedMotion
    val t = rememberInfiniteTransition(label = "logo")
    val s by t.animateFloat(1f, if (reduced) 1f else 1.04f, infiniteRepeatable(tween(1200), RepeatMode.Reverse), label = "s")
    FruviLogo(Modifier.scale(s))
}
