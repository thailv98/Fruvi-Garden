package com.fruvi.garden.feature.learning

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fruvi.garden.R
import com.fruvi.garden.core.designsystem.ButtonStyle
import com.fruvi.garden.core.designsystem.CoinIcon
import com.fruvi.garden.core.designsystem.Fruvi
import com.fruvi.garden.core.designsystem.FruitImage
import com.fruvi.garden.core.designsystem.FruviColors
import com.fruvi.garden.core.designsystem.FruviProgressBar
import com.fruvi.garden.core.designsystem.FruviScaffold
import com.fruvi.garden.core.designsystem.GameButton
import com.fruvi.garden.core.designsystem.GameCard
import com.fruvi.garden.core.designsystem.LoadingState
import com.fruvi.garden.core.designsystem.OutlinedTitle
import com.fruvi.garden.core.designsystem.SectionTitle
import com.fruvi.garden.core.designsystem.StarRow
import com.fruvi.garden.core.designsystem.colorFamilyName
import com.fruvi.garden.core.designsystem.colorFamilySwatch
import com.fruvi.garden.core.di.LocalAppContainer
import com.fruvi.garden.domain.catalog.FruitCatalog
import com.fruvi.garden.domain.catalog.QuizCatalog
import com.fruvi.garden.domain.learning.LearningDifficulty
import com.fruvi.garden.domain.learning.LearningGame
import com.fruvi.garden.domain.learning.LearningOption
import com.fruvi.garden.domain.learning.LearningQuestion
import com.fruvi.garden.domain.learning.LearningTask
import com.fruvi.garden.domain.learning.LearningTaskBank

fun gameTitle(g: LearningGame): Int = when (g) {
    LearningGame.RECOGNITION -> R.string.learn_recognition
    LearningGame.COLORS -> R.string.learn_colors
    LearningGame.COUNTING -> R.string.learn_counting
    LearningGame.MATCH -> R.string.learn_match
    LearningGame.SHADOWS -> R.string.learn_shadows
    LearningGame.MEMORY -> R.string.learn_memory
    LearningGame.QUIZ -> R.string.learn_quiz
}

private fun gameDesc(g: LearningGame): Int = when (g) {
    LearningGame.RECOGNITION -> R.string.learn_recognition_desc
    LearningGame.COLORS -> R.string.learn_colors_desc
    LearningGame.COUNTING -> R.string.learn_counting_desc
    LearningGame.MATCH -> R.string.learn_match_desc
    LearningGame.SHADOWS -> R.string.learn_shadows_desc
    LearningGame.MEMORY -> R.string.learn_memory_desc
    LearningGame.QUIZ -> R.string.learn_quiz_desc
}

private fun gameIcon(g: LearningGame): String = when (g) {
    LearningGame.RECOGNITION -> "apple"
    LearningGame.COLORS -> "grapes"
    LearningGame.COUNTING -> "cherry"
    LearningGame.MATCH -> "pear"
    LearningGame.SHADOWS -> "banana"
    LearningGame.MEMORY -> "strawberry"
    LearningGame.QUIZ -> "lemon"
}

fun difficultyName(d: LearningDifficulty): Int = when (d) {
    LearningDifficulty.EASY -> R.string.difficulty_easy
    LearningDifficulty.MEDIUM -> R.string.difficulty_medium
    LearningDifficulty.HARD -> R.string.difficulty_hard
}

@Composable
fun LearningMenuScreen(onBack: () -> Unit, onStart: (LearningGame, LearningDifficulty) -> Unit) {
    val c = LocalAppContainer.current
    val stars by c.learning.stars.collectAsStateWithLifecycle(initialValue = emptyMap())
    var difficulty by rememberSaveable { mutableStateOf(LearningDifficulty.EASY) }
    FruviScaffold(title = stringResource(R.string.learning_title), onBack = onBack) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp).navigationBarsPadding().padding(bottom = 24.dp).testTag("learning_menu"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.learning_intro, LearningTaskBank.total), style = MaterialTheme.typography.bodyMedium, color = Fruvi.palette.text)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LearningDifficulty.entries.forEach { d ->
                    val sel = d == difficulty
                    Text(
                        stringResource(difficultyName(d)),
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(50))
                            .background(if (sel) FruviColors.Leaf else Fruvi.palette.card)
                            .border(2.dp, if (sel) FruviColors.LeafDark else Fruvi.palette.cardBorder, RoundedCornerShape(50))
                            .selectable(sel, role = Role.RadioButton) { difficulty = d }
                            .padding(vertical = 8.dp).testTag("difficulty_${d.name}"),
                        style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center,
                        color = if (sel) Color.White else Fruvi.palette.text,
                    )
                }
            }
            LearningGame.entries.forEach { g ->
                GameCard(Modifier.fillMaxWidth().testTag("learn_${g.name}"), onClick = { onStart(g, difficulty) }, contentPadding = 12.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FruitImage(FruitCatalog.require(gameIcon(g)).visual, null, Modifier.size(52.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(gameTitle(g)), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text)
                            Text(stringResource(gameDesc(g)), style = MaterialTheme.typography.bodySmall, color = Fruvi.palette.textMuted)
                        }
                        StarRow(stars["${g.name}|${difficulty.name}"] ?: 0, size = 18.dp)
                    }
                }
            }
        }
    }
}

@Composable
fun QuizGameScreen(game: LearningGame, difficulty: LearningDifficulty, onBack: () -> Unit, onFinished: (correct: Int, total: Int, session: String) -> Unit) {
    val c = LocalAppContainer.current
    val vm: QuizGameViewModel = viewModel(key = "learn-$game-$difficulty") { QuizGameViewModel(game, difficulty, c.audio) }
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.finished) { if (state.finished) onFinished(state.correct, state.total, vm.sessionId) }

    FruviScaffold(title = stringResource(gameTitle(game)), onBack = onBack) {
        val q = state.current ?: run { LoadingState(); return@FruviScaffold }
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp).testTag("quiz_screen"), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.learning_question, state.index + 1, state.total), style = MaterialTheme.typography.labelLarge, color = Fruvi.palette.textMuted, modifier = Modifier.weight(1f))
                Text(stringResource(R.string.learning_score, state.correct), style = MaterialTheme.typography.labelLarge, color = FruviColors.LeafDark)
            }
            FruviProgressBar(state.index / state.total.toFloat(), Modifier.fillMaxWidth().padding(vertical = 6.dp))
            Prompt(q)
            Spacer(Modifier.height(12.dp))
            val cols = if (q.options.size <= 4) 2 else 3
            q.options.withIndex().chunked(cols).forEach { row ->
                Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { (i, option) -> OptionCard(option, i, state.picked, q.correctIndex, Modifier.weight(1f)) { vm.pick(i) } }
                    repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            if (state.picked != null) {
                val right = state.picked == q.correctIndex
                Text(
                    stringResource(if (right) R.string.learning_correct else R.string.learning_wrong),
                    style = MaterialTheme.typography.headlineSmall, color = if (right) FruviColors.LeafDark else FruviColors.Strawberry,
                    modifier = Modifier.padding(top = 8.dp).testTag("feedback"),
                )
            }
        }
    }
}

@Composable
private fun Prompt(q: LearningQuestion) {
    val task = q.task
    val fruitId = LearningTaskBank.fruitOf(task)
    val fruit = fruitId?.let { FruitCatalog.require(it) }
    val name = fruit?.let { stringResource(it.nameRes) }.orEmpty()
    val locale = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]
    val text = when (task) {
        is LearningTask.Recognize -> stringResource(R.string.prompt_recognize, name.lowercase(locale))
        is LearningTask.ColorOf -> stringResource(R.string.prompt_color, name.lowercase(locale))
        is LearningTask.Count -> stringResource(R.string.prompt_count)
        is LearningTask.Match -> stringResource(R.string.prompt_match)
        is LearningTask.Shadow -> stringResource(R.string.prompt_shadow)
        is LearningTask.Quiz -> stringResource(QuizCatalog.all.first { it.id == task.questionId }.textRes)
        is LearningTask.MemoryBoard -> ""
    }
    Text(text, style = MaterialTheme.typography.titleLarge, color = Fruvi.palette.text, textAlign = TextAlign.Center, modifier = Modifier.testTag("prompt"))
    Spacer(Modifier.height(8.dp))
    when (task) {
        is LearningTask.ColorOf, is LearningTask.Match -> FruitImage(fruit!!.visual, if (task is LearningTask.ColorOf) name else stringResource(R.string.cd_target_fruit), Modifier.size(130.dp))
        is LearningTask.Shadow -> FruitImage(fruit!!.visual, stringResource(R.string.cd_shadow), Modifier.size(130.dp), silhouette = Color(0xFF3A3340))
        is LearningTask.Count -> {
            val desc = stringResource(R.string.cd_count_group)
            Column(Modifier.semantics(mergeDescendants = true) { contentDescription = desc }, horizontalAlignment = Alignment.CenterHorizontally) {
                (0 until task.count).chunked(5).forEach { row ->
                    Row { row.forEach { FruitImage(fruit!!.visual, null, Modifier.size(if (task.count > 10) 40.dp else 52.dp)) } }
                }
            }
        }
        else -> Unit
    }
}

@Composable
private fun OptionCard(option: LearningOption, index: Int, picked: Int?, correctIndex: Int, modifier: Modifier, onClick: () -> Unit) {
    val context = LocalContext.current
    val revealed = picked != null
    val border = when {
        revealed && index == correctIndex -> FruviColors.Leaf
        revealed && index == picked -> FruviColors.Strawberry
        else -> Fruvi.palette.cardBorder
    }
    val label = when (option) {
        is LearningOption.Fruit -> context.getString(FruitCatalog.require(option.fruitId).nameRes)
        is LearningOption.Number -> option.value.toString()
        is LearningOption.Color -> context.getString(colorFamilyName(option.family))
    }
    val scale by animateFloatAsState(if (revealed && index == correctIndex) 1.06f else 1f, tween(250), label = "pick")
    Box(
        modifier.aspectRatio(1.15f).graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(20.dp)).background(Fruvi.palette.card)
            .border(if (revealed && (index == correctIndex || index == picked)) 4.dp else 2.dp, border, RoundedCornerShape(20.dp))
            .selectable(selected = picked == index, enabled = !revealed, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label; if (revealed && index == correctIndex) stateDescription = context.getString(R.string.learning_correct) }
            .testTag("option_$index"),
        contentAlignment = Alignment.Center,
    ) {
        when (option) {
            is LearningOption.Fruit -> FruitImage(FruitCatalog.require(option.fruitId).visual, null, Modifier.fillMaxSize(0.8f))
            is LearningOption.Number -> Text(label, style = MaterialTheme.typography.displaySmall, color = Fruvi.palette.text)
            is LearningOption.Color -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(48.dp).clip(RoundedCornerShape(50)).background(colorFamilySwatch(option.family)).border(2.dp, Color(0x33000000), RoundedCornerShape(50)))
                Text(label, style = MaterialTheme.typography.labelLarge, color = Fruvi.palette.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun MemoryGameScreen(difficulty: LearningDifficulty, onBack: () -> Unit, onFinished: (correct: Int, total: Int, session: String) -> Unit) {
    val c = LocalAppContainer.current
    val vm: MemoryGameViewModel = viewModel(key = "memory-$difficulty") { MemoryGameViewModel(difficulty, c.audio, c.coordinator) }
    val state by vm.state.collectAsStateWithLifecycle()
    val game = vm.game
    LaunchedEffect(state.complete) {
        if (state.complete) {
            kotlinx.coroutines.delay(700)
            onFinished(game.score, game.pairs, vm.sessionId)
        }
    }
    val hidden = stringResource(R.string.cd_card_hidden)
    FruviScaffold(title = stringResource(R.string.learn_memory), onBack = onBack) {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp).testTag("memory_screen")) {
            Text(stringResource(R.string.memory_moves, game.moves, game.pairs), style = MaterialTheme.typography.titleSmall, color = Fruvi.palette.text)
            Spacer(Modifier.height(10.dp))
            val cols = if (game.cards.size <= 6) 3 else 4
            state.version // read so the grid recomposes on every flip
            game.cards.indices.chunked(cols).forEach { row ->
                Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { i ->
                        val up = game.isFaceUp(i)
                        val name = stringResource(FruitCatalog.require(game.cards[i]).nameRes)
                        val rotation by animateFloatAsState(if (up) 0f else 180f, tween(if (Fruvi.reducedMotion) 0 else 250), label = "flip")
                        Box(
                            Modifier.weight(1f).aspectRatio(0.8f).graphicsLayer { rotationY = rotation; cameraDistance = 12f * density }
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (rotation < 90f) Fruvi.palette.card else FruviColors.Grape)
                                .border(2.dp, if (game.isMatched(i)) FruviColors.Leaf else Fruvi.palette.cardBorder, RoundedCornerShape(16.dp))
                                .selectable(selected = up, enabled = !up, role = Role.Button) { vm.flip(i) }
                                .semantics { contentDescription = if (up) name else hidden }
                                .testTag("card_$i"),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (rotation < 90f) FruitImage(FruitCatalog.require(game.cards[i]).visual, null, Modifier.fillMaxSize(0.75f))
                            else Text("?", style = MaterialTheme.typography.headlineMedium.copy(fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif, fontWeight = androidx.compose.ui.text.font.FontWeight.Black), color = Color.White)
                        }
                    }
                    repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
fun LearningResultScreen(
    game: LearningGame, difficulty: LearningDifficulty, correct: Int, total: Int, session: String,
    onAgain: () -> Unit, onMenu: () -> Unit,
) {
    val c = LocalAppContainer.current
    val vm: LearningResultViewModel = viewModel(key = "learn-result-$session") {
        LearningResultViewModel(session, game, difficulty, correct, total, c.coordinator)
    }
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(state) {
        val s = state
        if (s is LearningResultState.Done && s.newlyGranted()) c.audio.play(com.fruvi.garden.core.audio.Sfx.ACHIEVEMENT)
    }
    FruviScaffold(title = stringResource(R.string.learning_result_title), onBack = onMenu) {
        val s = state as? LearningResultState.Done ?: run { LoadingState(); return@FruviScaffold }
        val o = s.outcome
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).testTag("learning_result"),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTitle(stringResource(if (o.stars >= 3) R.string.learning_great else if (o.stars >= 1) R.string.learning_good else R.string.learning_keep_trying), 34, FruviColors.Leaf)
            Text(stringResource(gameTitle(game)) + " · " + stringResource(difficultyName(difficulty)), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text)
            StarRow(o.stars, size = 48.dp, modifier = Modifier.testTag("result_stars"))
            Text(stringResource(R.string.learning_result_score, correct, total), style = MaterialTheme.typography.headlineSmall, color = Fruvi.palette.text)
            if (o.newBest) Text(stringResource(R.string.results_new_best), style = MaterialTheme.typography.titleMedium, color = FruviColors.Strawberry)
            GameCard(Modifier.fillMaxWidth()) {
                SectionTitle(stringResource(R.string.results_rewards))
                if (o.newlyGranted) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CoinIcon(Modifier.size(24.dp))
                        Text(" " + stringResource(R.string.results_coins, o.reward.coins), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text)
                        Spacer(Modifier.width(16.dp))
                        Text(stringResource(R.string.results_xp, o.reward.xp), style = MaterialTheme.typography.titleMedium, color = FruviColors.LeafDark)
                    }
                } else {
                    Text(stringResource(R.string.results_already_claimed), style = MaterialTheme.typography.bodyMedium, color = Fruvi.palette.textMuted)
                }
            }
            GameButton(stringResource(R.string.results_play_again), onAgain, Modifier.fillMaxWidth().testTag("learn_again"))
            GameButton(stringResource(R.string.learning_back_to_menu), onMenu, Modifier.fillMaxWidth(), style = ButtonStyle.CREAM)
        }
    }
}

private fun LearningResultState.Done.newlyGranted() = outcome.newlyGranted
