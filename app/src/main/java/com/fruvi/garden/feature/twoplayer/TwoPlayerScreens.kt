package com.fruvi.garden.feature.twoplayer

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fruvi.garden.R
import com.fruvi.garden.core.datastore.AppSettings
import com.fruvi.garden.core.designsystem.ButtonStyle
import com.fruvi.garden.core.designsystem.EmptyState
import com.fruvi.garden.core.designsystem.Fruvi
import com.fruvi.garden.core.designsystem.FruitImage
import com.fruvi.garden.core.designsystem.FruviColors
import com.fruvi.garden.core.designsystem.FruviScaffold
import com.fruvi.garden.core.designsystem.GameButton
import com.fruvi.garden.core.designsystem.GameCard
import com.fruvi.garden.core.designsystem.OutlinedTitle
import com.fruvi.garden.core.di.LocalAppContainer
import com.fruvi.garden.domain.catalog.FruitCatalog
import com.fruvi.garden.domain.model.GameMode
import com.fruvi.garden.feature.gameplay.GameScreen
import kotlin.random.Random

enum class MatchPhase { P1_READY, P1_PLAY, HANDOFF, P2_PLAY, RESULT }

/** Pure winner logic for a two-player match. 0 = draw. */
object TwoPlayerRules {
    fun winner(p1: Int, p2: Int): Int = when {
        p1 > p2 -> 1
        p2 > p1 -> 2
        else -> 0
    }
}

@Composable
fun TwoPlayerMenuScreen(onBack: () -> Unit, onStart: () -> Unit) {
    val c = LocalAppContainer.current
    val settings by c.settingsStore.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
    FruviScaffold(title = stringResource(R.string.mode_two_player), onBack = onBack) {
        if (!settings.twoPlayerEnabled) {
            EmptyState(stringResource(R.string.two_player_disabled), fruitId = "kiwi")
            return@FruviScaffold
        }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).testTag("two_player_menu"),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FruitImage(FruitCatalog.require("strawberry").visual, null, Modifier.size(80.dp), rotation = -12f)
                Text(stringResource(R.string.two_player_vs), style = MaterialTheme.typography.headlineMedium, color = Fruvi.palette.text)
                FruitImage(FruitCatalog.require("blueberry").visual, null, Modifier.size(80.dp), rotation = 12f)
            }
            GameCard(Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.two_player_rules_title), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text)
                Text(stringResource(R.string.two_player_rules), style = MaterialTheme.typography.bodyMedium, color = Fruvi.palette.text)
            }
            GameButton(stringResource(R.string.two_player_start), onStart, Modifier.fillMaxWidth().testTag("two_player_start"), style = ButtonStyle.PURPLE, height = 64.dp)
        }
    }
}

@Composable
fun TwoPlayerMatchScreen(onExit: () -> Unit) {
    var phase by rememberSaveable { mutableStateOf(MatchPhase.P1_READY) }
    val seed by rememberSaveable { mutableLongStateOf(Random.nextLong()) }
    var p1 by rememberSaveable { mutableIntStateOf(0) }
    var p2 by rememberSaveable { mutableIntStateOf(0) }
    var match by rememberSaveable { mutableIntStateOf(0) }

    when (phase) {
        MatchPhase.P1_PLAY -> GameScreen(
            mode = GameMode.TWO_PLAYER, challengeLevel = 0, seed = seed + match, sessionKey = "p1-$seed-$match",
            onFinished = { p1 = it.score; phase = MatchPhase.HANDOFF }, onQuit = onExit,
        )
        MatchPhase.P2_PLAY -> GameScreen(
            mode = GameMode.TWO_PLAYER, challengeLevel = 0, seed = seed + match, sessionKey = "p2-$seed-$match",
            onFinished = { p2 = it.score; phase = MatchPhase.RESULT }, onQuit = onExit,
        )
        else -> {
            BackHandler(onBack = onExit)
            FruviScaffold(title = stringResource(R.string.mode_two_player), onBack = onExit) {
                Column(
                    Modifier.fillMaxSize().padding(24.dp).navigationBarsPadding().testTag("match_${phase.name}"),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    when (phase) {
                        MatchPhase.P1_READY -> Handoff(stringResource(R.string.player_1), "strawberry", stringResource(R.string.two_player_get_ready_p1)) { phase = MatchPhase.P1_PLAY }
                        MatchPhase.HANDOFF -> {
                            Text(stringResource(R.string.two_player_p1_scored, p1), style = MaterialTheme.typography.titleLarge, color = Fruvi.palette.text)
                            Handoff(stringResource(R.string.player_2), "blueberry", stringResource(R.string.two_player_pass)) { phase = MatchPhase.P2_PLAY }
                        }
                        MatchPhase.RESULT -> {
                            val w = TwoPlayerRules.winner(p1, p2)
                            OutlinedTitle(
                                when (w) { 1 -> stringResource(R.string.two_player_wins, stringResource(R.string.player_1)); 2 -> stringResource(R.string.two_player_wins, stringResource(R.string.player_2)); else -> stringResource(R.string.two_player_draw) },
                                36, if (w == 2) FruviColors.Grape else FruviColors.Strawberry, Modifier.testTag("match_winner"),
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                ScoreCard(stringResource(R.string.player_1), "strawberry", p1, w == 1, Modifier.weight(1f))
                                ScoreCard(stringResource(R.string.player_2), "blueberry", p2, w == 2, Modifier.weight(1f))
                            }
                            Text(stringResource(R.string.two_player_fair), style = MaterialTheme.typography.bodySmall, color = Fruvi.palette.textMuted, textAlign = TextAlign.Center)
                            GameButton(stringResource(R.string.two_player_rematch), { match++; p1 = 0; p2 = 0; phase = MatchPhase.P1_READY }, Modifier.fillMaxWidth().testTag("rematch"), style = ButtonStyle.PURPLE)
                            GameButton(stringResource(R.string.results_home), onExit, Modifier.fillMaxWidth(), style = ButtonStyle.CREAM)
                        }
                        else -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun Handoff(player: String, fruit: String, message: String, onGo: () -> Unit) {
    FruitImage(FruitCatalog.require(fruit).visual, null, Modifier.size(120.dp))
    OutlinedTitle(player, 40, if (fruit == "blueberry") FruviColors.Grape else FruviColors.Strawberry)
    Text(message, style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text, textAlign = TextAlign.Center)
    Spacer(Modifier.height(8.dp))
    GameButton(stringResource(R.string.two_player_ready), onGo, Modifier.fillMaxWidth().testTag("ready_button"), height = 64.dp)
}

@Composable
private fun ScoreCard(player: String, fruit: String, score: Int, winner: Boolean, modifier: Modifier) {
    GameCard(modifier, color = if (winner) androidx.compose.ui.graphics.Color(0xFFFFF6D6) else Fruvi.palette.card) {
        FruitImage(FruitCatalog.require(fruit).visual, null, Modifier.size(56.dp).align(Alignment.CenterHorizontally))
        Text(player, style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text, modifier = Modifier.align(Alignment.CenterHorizontally))
        Text(score.toString(), style = MaterialTheme.typography.headlineMedium, color = FruviColors.LeafDark, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}
