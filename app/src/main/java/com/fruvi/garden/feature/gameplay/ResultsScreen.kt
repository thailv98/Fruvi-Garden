package com.fruvi.garden.feature.gameplay

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.unit.dp
import com.fruvi.garden.R
import com.fruvi.garden.core.designsystem.ButtonStyle
import com.fruvi.garden.core.designsystem.CoinIcon
import com.fruvi.garden.core.designsystem.EmptyState
import com.fruvi.garden.core.designsystem.Fruvi
import com.fruvi.garden.core.designsystem.FruitImage
import com.fruvi.garden.core.designsystem.FruviColors
import com.fruvi.garden.core.designsystem.FruviScaffold
import com.fruvi.garden.core.designsystem.GameButton
import com.fruvi.garden.core.designsystem.GameCard
import com.fruvi.garden.core.designsystem.OutlinedTitle
import com.fruvi.garden.core.designsystem.Pill
import com.fruvi.garden.core.designsystem.StatChip
import com.fruvi.garden.core.designsystem.StarIcon
import com.fruvi.garden.domain.catalog.ChallengeCatalog
import com.fruvi.garden.domain.catalog.FruitCatalog
import com.fruvi.garden.domain.model.GameMode

@Composable
fun ResultsScreen(
    summary: GameSummary?,
    onPlayAgain: (GameSummary) -> Unit,
    onNextLevel: (Int) -> Unit,
    onHome: () -> Unit,
) {
    FruviScaffold(title = stringResource(R.string.results_title), onBack = onHome) {
        if (summary == null) {
            EmptyState(stringResource(R.string.results_already_claimed), action = {
                GameButton(stringResource(R.string.results_home), onHome)
            })
            return@FruviScaffold
        }
        val headline = when {
            summary.mode == GameMode.CHALLENGE && summary.won -> R.string.results_challenge_won
            summary.mode == GameMode.CHALLENGE -> R.string.results_challenge_failed
            summary.mode == GameMode.RELAX -> R.string.results_relax
            summary.mode == GameMode.CLASSIC -> R.string.results_game_over
            else -> R.string.results_title
        }
        val pop = remember { Animatable(0.6f) }
        LaunchedEffect(Unit) { pop.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow)) }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            OutlinedTitle(
                stringResource(headline), fontSize = 34, fill = FruviColors.Strawberry,
                modifier = Modifier.scale(pop.value).semantics { heading() }.testTag("results_headline"),
            )
            if (summary.newBest) {
                Pill(stringResource(R.string.results_new_best), FruviColors.Orange)
            }
            Spacer(Modifier.height(12.dp))
            GameCard(Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.results_score), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.textMuted, modifier = Modifier.align(Alignment.CenterHorizontally))
                OutlinedTitle(summary.score.toString(), fontSize = 56, fill = FruviColors.Orange, modifier = Modifier.align(Alignment.CenterHorizontally).testTag("results_score"))
                if (summary.mode == GameMode.CHALLENGE) {
                    Row(Modifier.align(Alignment.CenterHorizontally)) {
                        repeat(3) { StarIcon(filled = summary.won && it < starsFor(summary), Modifier.size(36.dp)) }
                    }
                }
                Spacer(Modifier.height(8.dp))
                StatLine(stringResource(R.string.results_sliced), summary.sliced.toString())
                StatLine(stringResource(R.string.results_perfect), summary.perfect.toString())
                StatLine(stringResource(R.string.results_combo), "x${summary.combo}")
                StatLine(stringResource(R.string.results_time), stringResource(R.string.results_seconds, summary.duration))
            }
            Spacer(Modifier.height(12.dp))
            GameCard(Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.results_rewards), style = MaterialTheme.typography.titleLarge, color = Fruvi.palette.text)
                Spacer(Modifier.height(8.dp))
                if (summary.granted) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatChip(stringResource(R.string.results_coins, summary.coins)) { CoinIcon() }
                        StatChip(stringResource(R.string.results_xp, summary.xp)) { StarIcon(true, Modifier.size(20.dp)) }
                    }
                } else {
                    Text(stringResource(R.string.results_already_claimed), color = Fruvi.palette.textMuted)
                }
                if (summary.levelAfter > summary.levelBefore) {
                    Spacer(Modifier.height(8.dp))
                    Pill(stringResource(R.string.results_level_up, summary.levelAfter), FruviColors.LeafDark)
                }
                if (summary.unlocked.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.results_unlocked), style = MaterialTheme.typography.titleMedium, color = FruviColors.Strawberry)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        summary.unlocked.mapNotNull { FruitCatalog.byId(it) }.forEach { f ->
                            FruitImage(f.visual, stringResource(f.nameRes), Modifier.size(48.dp))
                        }
                    }
                }
            }
            if (summary.topFruits.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                GameCard(Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.results_top_fruits), style = MaterialTheme.typography.titleLarge, color = Fruvi.palette.text)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        summary.topFruits.forEach { (id, count) ->
                            val def = FruitCatalog.byId(id) ?: return@forEach
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                FruitImage(def.visual, stringResource(def.nameRes), Modifier.size(44.dp))
                                Text("×$count", style = MaterialTheme.typography.labelLarge, color = Fruvi.palette.text)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            val hasNext = summary.mode == GameMode.CHALLENGE && summary.won && summary.challengeLevel < ChallengeCatalog.levels.size
            if (hasNext) {
                GameButton(stringResource(R.string.results_next_level), { onNextLevel(summary.challengeLevel + 1) }, Modifier.fillMaxWidth().testTag("next_level_button"))
                Spacer(Modifier.height(10.dp))
            }
            GameButton(
                stringResource(R.string.results_play_again), { onPlayAgain(summary) },
                Modifier.fillMaxWidth().testTag("play_again_button"), style = if (hasNext) ButtonStyle.ORANGE else ButtonStyle.PRIMARY,
            )
            Spacer(Modifier.height(10.dp))
            GameButton(stringResource(R.string.results_home), onHome, Modifier.fillMaxWidth().testTag("results_home_button"), style = ButtonStyle.CREAM)
            Spacer(Modifier.height(24.dp))
        }
    }
}

private fun starsFor(summary: GameSummary): Int {
    val level = ChallengeCatalog.level(summary.challengeLevel.coerceAtLeast(1))
    val limitSec = level.timeLimitSec
    return when {
        summary.duration <= limitSec * 0.5f -> 3
        summary.duration <= limitSec * 0.8f -> 2
        else -> 1
    }
}

@Composable
private fun StatLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = Fruvi.palette.textMuted, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text)
    }
}
