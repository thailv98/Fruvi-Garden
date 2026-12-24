package com.fruvi.garden.feature.gameplay

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fruvi.garden.R
import com.fruvi.garden.core.datastore.AppSettings
import com.fruvi.garden.core.designsystem.Fruvi
import com.fruvi.garden.core.designsystem.FruitImage
import com.fruvi.garden.core.designsystem.FruviColors
import com.fruvi.garden.core.designsystem.FruviScaffold
import com.fruvi.garden.core.designsystem.GameCard
import com.fruvi.garden.core.designsystem.GameIcon
import com.fruvi.garden.core.designsystem.GameIconView
import com.fruvi.garden.core.designsystem.Pill
import com.fruvi.garden.core.designsystem.StarIcon
import com.fruvi.garden.core.di.LocalAppContainer
import com.fruvi.garden.domain.catalog.ChallengeCatalog
import com.fruvi.garden.domain.catalog.ChallengeLevel
import com.fruvi.garden.domain.catalog.ChallengeObjective
import com.fruvi.garden.domain.catalog.FruitCatalog
import com.fruvi.garden.domain.model.GameMode
import com.fruvi.garden.domain.model.Stat

private data class ModeItem(val mode: GameMode, @StringRes val title: Int, @StringRes val desc: Int, val fruit: String, val color: Color, val best: Stat?)

private val MODES = listOf(
    ModeItem(GameMode.CLASSIC, R.string.mode_classic, R.string.mode_classic_desc, "watermelon", FruviColors.Leaf, Stat.BEST_CLASSIC),
    ModeItem(GameMode.TIME_ATTACK, R.string.mode_time_attack, R.string.mode_time_attack_desc, "lemon", FruviColors.Orange, Stat.BEST_TIME_ATTACK),
    ModeItem(GameMode.RELAX, R.string.mode_relax, R.string.mode_relax_desc, "peach", FruviColors.Sky, Stat.BEST_RELAX),
    ModeItem(GameMode.CHALLENGE, R.string.mode_challenge, R.string.mode_challenge_desc, "pomegranate", FruviColors.Strawberry, null),
    ModeItem(GameMode.TAP, R.string.mode_tap, R.string.mode_tap_desc, "blueberry", FruviColors.Grape, Stat.BEST_TAP),
    ModeItem(GameMode.TWO_PLAYER, R.string.mode_two_player, R.string.mode_two_player_desc, "cherry", FruviColors.Mint, null),
)

@Composable
fun PlayMenuScreen(
    onBack: (() -> Unit)?,
    onStart: (GameMode) -> Unit,
    onChallenges: () -> Unit,
    onTwoPlayer: () -> Unit,
) {
    val container = LocalAppContainer.current
    val stats by container.progress.stats.collectAsStateWithLifecycle(initialValue = emptyMap())
    val settings by container.settingsStore.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
    FruviScaffold(title = stringResource(R.string.play_title), onBack = onBack) {
        LazyColumn(
            Modifier.fillMaxSize().testTag("play_menu"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(MODES.filter { it.mode != GameMode.TWO_PLAYER || settings.twoPlayerEnabled }, key = { it.mode.name }) { item ->
                GameCard(
                    Modifier.fillMaxWidth().testTag("mode_${item.mode.name}"),
                    onClick = {
                        when (item.mode) {
                            GameMode.CHALLENGE -> onChallenges()
                            GameMode.TWO_PLAYER -> onTwoPlayer()
                            else -> onStart(item.mode)
                        }
                    },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                            androidx.compose.foundation.Canvas(Modifier.size(72.dp)) { drawCircle(item.color.copy(alpha = 0.25f)) }
                            FruitImage(FruitCatalog.require(item.fruit).visual, null, Modifier.size(60.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(item.title), style = MaterialTheme.typography.titleLarge, color = Fruvi.palette.text)
                            Text(stringResource(item.desc), style = MaterialTheme.typography.bodyMedium, color = Fruvi.palette.textMuted)
                            item.best?.let { stat ->
                                val best = stats[stat] ?: 0L
                                if (best > 0) Pill(stringResource(R.string.best_score_value, best.toInt()), item.color)
                            }
                        }
                        GameIconView(GameIcon.PLAY, Modifier.size(36.dp), accent = item.color)
                    }
                }
            }
        }
    }
}

@Composable
fun ChallengeSelectScreen(onBack: () -> Unit, onStart: (Int) -> Unit) {
    val container = LocalAppContainer.current
    val cleared by container.progress.challengeProgress.collectAsStateWithLifecycle(initialValue = emptyMap())
    val highestCleared = cleared.keys.maxOrNull() ?: 0
    FruviScaffold(title = stringResource(R.string.challenge_title), onBack = onBack) {
        LazyColumn(
            Modifier.fillMaxSize().testTag("challenge_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(ChallengeCatalog.levels, key = { it.number }) { level ->
                val unlocked = level.number <= highestCleared + 1
                val done = cleared.containsKey(level.number)
                GameCard(
                    Modifier.fillMaxWidth().testTag("challenge_${level.number}"),
                    onClick = if (unlocked) ({ onStart(level.number) }) else null,
                    color = if (unlocked) Fruvi.palette.card else Fruvi.palette.card.copy(alpha = 0.6f),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (unlocked) {
                            FruitImage(FruitCatalog.require(level.fruitId ?: level.fruitPool[level.number % level.fruitPool.size]).visual, null, Modifier.size(52.dp))
                        } else {
                            GameIconView(GameIcon.LOCK, Modifier.size(44.dp), tint = Fruvi.palette.textMuted)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.challenge_level, level.number), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text)
                            Text(objectiveText(level), style = MaterialTheme.typography.bodyMedium, color = Fruvi.palette.text)
                            Text(
                                if (unlocked) stringResource(R.string.challenge_limits, level.timeLimitSec, androidx.compose.ui.res.pluralStringResource(R.plurals.challenge_max_mistakes, level.maxMistakes, level.maxMistakes))
                                else stringResource(R.string.challenge_locked_hint),
                                style = MaterialTheme.typography.bodySmall, color = Fruvi.palette.textMuted,
                            )
                        }
                        if (done) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                StarIcon(true, Modifier.size(28.dp))
                                Text(stringResource(R.string.challenge_cleared), style = MaterialTheme.typography.labelSmall, color = FruviColors.LeafDark)
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun objectiveText(level: ChallengeLevel): String = when (level.objective) {
    ChallengeObjective.SCORE -> stringResource(R.string.challenge_obj_score, level.target)
    ChallengeObjective.SLICE_ANY -> stringResource(R.string.challenge_obj_slice_any, level.target)
    ChallengeObjective.SLICE_FRUIT -> stringResource(
        R.string.challenge_obj_slice_fruit, level.target,
        stringResource(FruitCatalog.require(level.fruitId ?: "apple").nameRes),
    )
    ChallengeObjective.COMBO -> stringResource(R.string.challenge_obj_combo, level.target)
    ChallengeObjective.PERFECT -> androidx.compose.ui.res.pluralStringResource(R.plurals.challenge_obj_perfect, level.target, level.target)
}
