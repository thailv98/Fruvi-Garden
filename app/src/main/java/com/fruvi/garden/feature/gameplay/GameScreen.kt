package com.fruvi.garden.feature.gameplay

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fruvi.garden.R
import com.fruvi.garden.core.designsystem.ButtonStyle
import com.fruvi.garden.core.designsystem.Fruvi
import com.fruvi.garden.core.designsystem.FruviColors
import com.fruvi.garden.core.designsystem.GameButton
import com.fruvi.garden.core.designsystem.GameCard
import com.fruvi.garden.core.designsystem.LoadingState
import com.fruvi.garden.core.designsystem.OutlinedTitle
import com.fruvi.garden.core.designsystem.RoundIconButton
import com.fruvi.garden.core.designsystem.StatChip
import com.fruvi.garden.core.di.LocalAppContainer
import com.fruvi.garden.core.gameengine.GameEngine
import com.fruvi.garden.core.gameengine.HudState
import com.fruvi.garden.domain.catalog.ChallengeCatalog
import com.fruvi.garden.domain.model.GameMode

@Composable
fun GameScreen(
    mode: GameMode,
    challengeLevel: Int,
    onFinished: (GameSummary) -> Unit,
    onQuit: () -> Unit,
    seed: Long? = null,
    sessionKey: String = "",
) {
    val container = LocalAppContainer.current
    // A fixed seed gives both two-player rounds the identical fruit sequence.
    val vm: GameViewModel = viewModel(key = "game-$mode-$challengeLevel-$sessionKey") {
        GameViewModel(
            mode, challengeLevel, container.progress, container.coordinator, container.settingsStore, container.audio,
            seed = seed ?: System.nanoTime(),
        )
    }
    val state by vm.state.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { vm.pause() }

    when (val s = state) {
        GameUiState.Loading -> LoadingState()
        is GameUiState.Finished -> LaunchedEffect(s) { onFinished(s.summary) }
        is GameUiState.Running -> RunningGame(
            engine = s.engine,
            mode = mode,
            challengeLevel = challengeLevel,
            onPause = vm::pause,
            onResume = vm::resume,
            onEndRound = vm::endRound,
            onGameOver = vm::onGameOver,
            onQuit = onQuit,
        )
    }
}

@Composable
private fun RunningGame(
    engine: GameEngine,
    mode: GameMode,
    challengeLevel: Int,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onEndRound: () -> Unit,
    onGameOver: () -> Unit,
    onQuit: () -> Unit,
) {
    val hud by engine.hud.collectAsStateWithLifecycle()
    LaunchedEffect(hud.isOver) { if (hud.isOver) onGameOver() }
    BackHandler(enabled = !hud.isOver) { if (hud.paused) onResume() else onPause() }

    Box(Modifier.fillMaxSize().testTag("game_screen")) {
        GameCanvas(
            engine = engine,
            modifier = Modifier.fillMaxSize().testTag("game_canvas"),
            reducedMotion = Fruvi.reducedMotion,
            darkTheme = isSystemInDarkTheme(),
        )
        GameHud(hud, mode, challengeLevel, onPause = onPause, onFinish = onEndRound)
        StartBanner()
        AnimatedVisibility(hud.paused, enter = fadeIn(), exit = fadeOut()) {
            PauseOverlay(onResume = onResume, onEndRound = onEndRound, onQuit = onQuit)
        }
    }
}

@Composable
private fun StartBanner() {
    val alpha = remember { Animatable(1f) }
    LaunchedEffect(Unit) { alpha.animateTo(0f, tween(1400, delayMillis = 500)) }
    if (alpha.value > 0f) {
        Box(Modifier.fillMaxSize().alpha(alpha.value), contentAlignment = Alignment.Center) {
            OutlinedTitle(stringResource(R.string.go), fontSize = 56, fill = FruviColors.Orange)
        }
    }
}

@Composable
private fun GameHud(hud: HudState, mode: GameMode, challengeLevel: Int, onPause: () -> Unit, onFinish: () -> Unit) {
    Column(Modifier.fillMaxWidth().statusBarsPadding().padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundIconButton(onClick = onPause, contentDescription = stringResource(R.string.cd_pause), modifier = Modifier.testTag("pause_button")) {
                PauseGlyph()
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.hud_score), style = MaterialTheme.typography.labelMedium, color = Color.White)
                OutlinedTitle(hud.score.toString(), fontSize = 30, fill = FruviColors.Orange, modifier = Modifier.testTag("hud_score"))
            }
            hud.secondsLeft?.let {
                StatChip(stringResource(R.string.hud_time, it)) { ClockGlyph() }
                Spacer(Modifier.width(8.dp))
            }
            hud.lives?.let { lives -> Lives(lives, hud.maxLives ?: lives) }
            if (mode == GameMode.RELAX) {
                GameButton(
                    stringResource(R.string.hud_finish), onFinish, style = ButtonStyle.ORANGE, height = 44.dp,
                    modifier = Modifier.testTag("finish_button"),
                )
            }
        }
        if (mode == GameMode.CHALLENGE && challengeLevel > 0) {
            val level = ChallengeCatalog.level(challengeLevel)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatChip(stringResource(R.string.hud_goal, hud.objectiveProgress.coerceAtMost(hud.objectiveTarget), hud.objectiveTarget)) { GoalGlyph() }
                StatChip(stringResource(R.string.hud_mistakes, hud.mistakes, level.maxMistakes)) { MissGlyph() }
            }
        }
        if (hud.combo >= 2) {
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.hud_combo, hud.combo),
                style = MaterialTheme.typography.titleLarge,
                color = FruviColors.Lemon,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}

@Composable
private fun Lives(lives: Int, max: Int) {
    val desc = lives.coerceAtLeast(0).let { n -> androidx.compose.ui.res.pluralStringResource(R.plurals.cd_lives, n, n) }
    Row(Modifier.semantics(mergeDescendants = true) { contentDescription = desc }) {
        for (i in 0 until max) {
            Canvas(Modifier.size(26.dp).padding(1.dp)) {
                val w = size.width
                val h = size.height
                val heart = Path().apply {
                    moveTo(w / 2, h * 0.9f)
                    cubicTo(-w * 0.2f, h * 0.45f, w * 0.15f, -h * 0.1f, w / 2, h * 0.28f)
                    cubicTo(w * 0.85f, -h * 0.1f, w * 1.2f, h * 0.45f, w / 2, h * 0.9f)
                }
                drawPath(heart, if (i < lives) FruviColors.Strawberry else Color(0x55FFFFFF))
            }
        }
    }
}

@Composable
private fun PauseGlyph() {
    Canvas(Modifier.size(20.dp)) {
        drawRoundRect(FruviColors.Cocoa, Offset(size.width * 0.18f, 0f), androidx.compose.ui.geometry.Size(size.width * 0.22f, size.height), androidx.compose.ui.geometry.CornerRadius(4f))
        drawRoundRect(FruviColors.Cocoa, Offset(size.width * 0.6f, 0f), androidx.compose.ui.geometry.Size(size.width * 0.22f, size.height), androidx.compose.ui.geometry.CornerRadius(4f))
    }
}

@Composable
private fun ClockGlyph() {
    Canvas(Modifier.size(20.dp)) {
        drawCircle(FruviColors.Sky, size.minDimension / 2)
        drawLine(Color.White, center, center + Offset(0f, -size.height * 0.32f), 4f)
        drawLine(Color.White, center, center + Offset(size.width * 0.25f, 0f), 4f)
    }
}

@Composable
private fun GoalGlyph() {
    Canvas(Modifier.size(20.dp)) {
        drawCircle(FruviColors.Strawberry, size.minDimension / 2)
        drawCircle(Color.White, size.minDimension / 3)
        drawCircle(FruviColors.Strawberry, size.minDimension / 6)
    }
}

@Composable
private fun MissGlyph() {
    Canvas(Modifier.size(20.dp)) {
        drawLine(FruviColors.Strawberry, Offset(0f, 0f), Offset(size.width, size.height), 6f)
        drawLine(FruviColors.Strawberry, Offset(size.width, 0f), Offset(0f, size.height), 6f)
    }
}

@Composable
private fun PauseOverlay(onResume: () -> Unit, onEndRound: () -> Unit, onQuit: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color(0x99000000)), contentAlignment = Alignment.Center) {
        GameCard(Modifier.widthIn(max = 360.dp).padding(24.dp)) {
            OutlinedTitle(stringResource(R.string.pause_title), fontSize = 40, fill = FruviColors.Leaf, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(16.dp))
            GameButton(stringResource(R.string.pause_resume), onResume, Modifier.fillMaxWidth().testTag("resume_button"))
            Spacer(Modifier.height(12.dp))
            GameButton(stringResource(R.string.pause_end_round), onEndRound, Modifier.fillMaxWidth().testTag("end_round_button"), style = ButtonStyle.ORANGE)
            Spacer(Modifier.height(12.dp))
            GameButton(stringResource(R.string.pause_quit), onQuit, Modifier.fillMaxWidth().testTag("quit_button"), style = ButtonStyle.CREAM)
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.pause_quit_hint),
                style = MaterialTheme.typography.bodySmall,
                color = Fruvi.palette.textMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
