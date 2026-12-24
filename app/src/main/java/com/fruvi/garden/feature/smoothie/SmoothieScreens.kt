package com.fruvi.garden.feature.smoothie

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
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
import com.fruvi.garden.core.audio.Sfx
import com.fruvi.garden.core.designsystem.ButtonStyle
import com.fruvi.garden.core.designsystem.CoinIcon
import com.fruvi.garden.core.designsystem.Fruvi
import com.fruvi.garden.core.designsystem.FruitImage
import com.fruvi.garden.core.designsystem.FruviColors
import com.fruvi.garden.core.designsystem.FruviProgressBar
import com.fruvi.garden.core.designsystem.FruviScaffold
import com.fruvi.garden.core.designsystem.GameButton
import com.fruvi.garden.core.designsystem.GameCard
import com.fruvi.garden.core.designsystem.GameIcon
import com.fruvi.garden.core.designsystem.GameIconView
import com.fruvi.garden.core.designsystem.LoadingState
import com.fruvi.garden.core.designsystem.LocalAudio
import com.fruvi.garden.core.designsystem.LocalToaster
import com.fruvi.garden.core.designsystem.OutlinedTitle
import com.fruvi.garden.core.designsystem.Pill
import com.fruvi.garden.core.designsystem.SectionTitle
import com.fruvi.garden.core.designsystem.ToastKind
import com.fruvi.garden.core.designsystem.blendColors
import com.fruvi.garden.core.di.LocalAppContainer
import com.fruvi.garden.data.repository.BlendError
import com.fruvi.garden.data.repository.SmoothieRules
import com.fruvi.garden.domain.catalog.FruitCatalog
import com.fruvi.garden.domain.catalog.RecipeCatalog
import com.fruvi.garden.domain.model.RecipeDef
import com.fruvi.garden.domain.model.Stat
import java.util.UUID
import kotlinx.coroutines.launch

fun recipeColor(ids: Collection<String>): Color = blendColors(ids.mapNotNull { FruitCatalog.byId(it)?.juiceColor })

@Composable
fun SmoothieLabScreen(onSelect: () -> Unit, onRecipeBook: () -> Unit) {
    val container = LocalAppContainer.current
    val discovered by container.smoothies.discovered.collectAsStateWithLifecycle(initialValue = emptyMap())
    val stats by container.progress.stats.collectAsStateWithLifecycle(initialValue = emptyMap())
    val reduced = Fruvi.reducedMotion
    val transition = rememberInfiniteTransition(label = "lab")
    val phase by transition.animateFloat(0f, 2f, infiniteRepeatable(tween(3000, easing = LinearEasing)), label = "phase")
    val bob by transition.animateFloat(-4f, 4f, infiniteRepeatable(tween(1400), RepeatMode.Reverse), label = "bob")
    val featured = remember(discovered) {
        RecipeCatalog.all.firstOrNull { it.id in discovered } ?: RecipeCatalog.all.first()
    }

    FruviScaffold(title = stringResource(R.string.smoothie_title), onBack = null) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 110.dp).testTag("smoothie_lab"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(stringResource(R.string.smoothie_intro), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text, textAlign = TextAlign.Center)
            Canvas(
                Modifier.size(200.dp).padding(top = if (reduced) 0.dp else (bob + 4).dp),
            ) {
                drawSmoothieCup(recipeColor(featured.ingredients), FruitCatalog.byId(featured.ingredients.first())?.visual, 0.85f, if (reduced) 0f else phase)
            }
            GameCard(Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.smoothie_discovered, discovered.size, RecipeCatalog.all.size), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text)
                Spacer(Modifier.height(6.dp))
                FruviProgressBar(discovered.size / RecipeCatalog.all.size.toFloat(), Modifier.fillMaxWidth(), color = FruviColors.Strawberry)
                Spacer(Modifier.height(6.dp))
                val made = (stats[Stat.SMOOTHIES_MADE] ?: 0L).toInt()
                Text(pluralStringResource(R.plurals.smoothies_made, made, made), style = MaterialTheme.typography.labelLarge, color = Fruvi.palette.textMuted)
            }
            GameButton(
                stringResource(R.string.smoothie_make), onSelect, Modifier.fillMaxWidth().testTag("smoothie_make"),
                style = ButtonStyle.PINK, height = 64.dp, textStyle = MaterialTheme.typography.headlineSmall,
                leading = { GameIconView(GameIcon.SMOOTHIE, Modifier.size(32.dp), tint = Color.White, accent = FruviColors.Lemon) },
            )
            GameButton(
                stringResource(R.string.recipe_book_title), onRecipeBook, Modifier.fillMaxWidth().testTag("smoothie_book"),
                style = ButtonStyle.ORANGE,
                leading = { GameIconView(GameIcon.BOOK, Modifier.size(28.dp), accent = FruviColors.Strawberry) },
            )
            GameCard(Modifier.fillMaxWidth(), color = Fruvi.palette.card.copy(alpha = 0.9f)) {
                Text(stringResource(R.string.smoothie_tip_title), style = MaterialTheme.typography.titleSmall, color = FruviColors.LeafDark)
                Text(stringResource(R.string.smoothie_tip), style = MaterialTheme.typography.bodyMedium, color = Fruvi.palette.text)
            }
        }
    }
}

@Composable
fun IngredientSelectScreen(onBack: () -> Unit, onBlend: (List<String>) -> Unit) {
    val container = LocalAppContainer.current
    val toaster = LocalToaster.current
    val audio = LocalAudio.current
    val context = LocalContext.current
    val vm: IngredientSelectViewModel = viewModel { IngredientSelectViewModel() }
    val selection by vm.selection.collectAsStateWithLifecycle()
    val unlocked by container.progress.unlockedFruits.collectAsStateWithLifecycle(initialValue = emptySet())
    val discovered by container.smoothies.discovered.collectAsStateWithLifecycle(initialValue = emptyMap())
    val preview = IngredientSelection.preview(selection)
    val fruits = remember(unlocked) { FruitCatalog.all.sortedBy { if (it.id in unlocked) 0 else 1 } }

    FruviScaffold(title = stringResource(R.string.ingredients_title), onBack = onBack) {
        Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
            // Tray with the selected fruits
            GameCard(Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                Text(
                    stringResource(R.string.ingredients_hint, SmoothieRules.MIN_INGREDIENTS, SmoothieRules.MAX_INGREDIENTS),
                    style = MaterialTheme.typography.labelLarge, color = Fruvi.palette.textMuted,
                )
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp).testTag("ingredient_tray"), horizontalArrangement = Arrangement.SpaceEvenly) {
                    for (i in 0 until SmoothieRules.MAX_INGREDIENTS) {
                        val id = selection.getOrNull(i)
                        val name = id?.let { stringResource(FruitCatalog.require(it).nameRes) }
                        Box(
                            Modifier.size(52.dp).clip(CircleShape)
                                .background(if (id != null) Color(0xFFFFF1D6) else Color(0x14000000))
                                .border(2.dp, if (id != null) FruviColors.Orange else Color(0x22000000), CircleShape)
                                .then(if (id != null) Modifier.clickable(role = Role.Button, onClickLabel = stringResource(R.string.ingredients_remove)) { vm.toggle(id, unlocked) } else Modifier)
                                .semantics { contentDescription = name ?: context.getString(R.string.ingredients_empty_slot) },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (id != null) FruitImage(FruitCatalog.require(id).visual, null, Modifier.size(44.dp))
                            else Text("+", style = MaterialTheme.typography.titleLarge, color = Fruvi.palette.textMuted)
                        }
                    }
                }
                val previewText = when {
                    selection.size < SmoothieRules.MIN_INGREDIENTS -> stringResource(R.string.ingredients_need_more)
                    preview != null && preview.id in discovered -> stringResource(R.string.ingredients_known_recipe, stringResource(preview.nameRes))
                    preview != null -> stringResource(R.string.ingredients_new_recipe)
                    else -> stringResource(R.string.ingredients_mystery)
                }
                Text(previewText, style = MaterialTheme.typography.bodyMedium, color = FruviColors.LeafDark, modifier = Modifier.testTag("ingredient_preview"))
            }
            Spacer(Modifier.height(8.dp))
            LazyVerticalGrid(
                columns = GridCells.Adaptive(92.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(fruits, key = { it.id }) { fruit ->
                    val isUnlocked = fruit.id in unlocked
                    val selected = fruit.id in selection
                    val name = stringResource(fruit.nameRes)
                    val state = when {
                        !isUnlocked -> stringResource(R.string.locked)
                        selected -> stringResource(R.string.ingredients_selected)
                        else -> ""
                    }
                    Column(
                        Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (selected) Color(0xFFFFE3B3) else Fruvi.palette.card)
                            .border(if (selected) 3.dp else 2.dp, if (selected) FruviColors.Orange else Fruvi.palette.cardBorder, RoundedCornerShape(18.dp))
                            .selectable(selected = selected, role = Role.Checkbox) {
                                when (vm.toggle(fruit.id, unlocked)) {
                                    IngredientSelection.Change.Full -> toaster.show(context.getString(R.string.ingredients_full, SmoothieRules.MAX_INGREDIENTS), ToastKind.ERROR)
                                    IngredientSelection.Change.Locked -> toaster.show(context.getString(R.string.ingredients_locked), ToastKind.ERROR)
                                    is IngredientSelection.Change.Updated -> audio.play(Sfx.SPLASH)
                                }
                            }
                            .semantics { stateDescription = state }
                            .padding(8.dp)
                            .testTag("ingredient_${fruit.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            FruitImage(fruit.visual, null, Modifier.size(56.dp), silhouette = if (isUnlocked) null else Color(0x55000000))
                            if (!isUnlocked) GameIconView(GameIcon.LOCK, Modifier.size(24.dp))
                        }
                        Text(name, style = MaterialTheme.typography.labelMedium, color = Fruvi.palette.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GameButton(stringResource(R.string.ingredients_clear), { vm.clear() }, Modifier.weight(1f), style = ButtonStyle.CREAM, enabled = selection.isNotEmpty())
                GameButton(
                    stringResource(R.string.ingredients_blend), { onBlend(selection) }, Modifier.weight(1.6f).testTag("blend_button"),
                    style = ButtonStyle.PINK, enabled = SmoothieRules.validate(selection, unlocked) == null,
                )
            }
        }
    }
}

@Composable
fun BlenderScreen(ingredients: List<String>, onDone: (sessionId: String) -> Unit, onBack: () -> Unit) {
    val audio = LocalAudio.current
    val reduced = Fruvi.reducedMotion
    val sessionId = rememberSaveable { UUID.randomUUID().toString() }
    val visuals = remember(ingredients) { ingredients.mapNotNull { FruitCatalog.byId(it)?.visual } }
    val color = remember(ingredients) { recipeColor(ingredients) }
    val drop = remember { Animatable(0f) }
    val fill = remember { Animatable(0f) }
    val spin = remember { Animatable(0f) }
    var stage by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        if (ingredients.size < SmoothieRules.MIN_INGREDIENTS) { onBack(); return@LaunchedEffect }
        val scale = if (reduced) 0.4f else 1f
        drop.animateTo(1f + visuals.size * 0.12f, tween((900 * scale).toInt()))
        stage = 1
        audio.play(Sfx.BLENDER)
        kotlinx.coroutines.coroutineScope {
            launch { spin.animateTo(360f * 6, tween((2200 * scale).toInt(), easing = LinearEasing)) }
            launch { fill.animateTo(0.85f, tween((2000 * scale).toInt())) }
        }
        stage = 2
        audio.play(Sfx.SPLASH)
        kotlinx.coroutines.delay((350 * scale).toLong())
        onDone(sessionId)
    }

    FruviScaffold(title = stringResource(R.string.blender_title), onBack = onBack) {
        Column(Modifier.fillMaxSize().padding(16.dp).testTag("blender_screen"), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                stringResource(if (stage == 0) R.string.blender_adding else if (stage == 1) R.string.blender_blending else R.string.blender_done),
                style = MaterialTheme.typography.headlineSmall, color = Fruvi.palette.text, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            Canvas(Modifier.fillMaxWidth(0.85f).aspectRatio(0.8f)) {
                val shake = if (stage == 1 && !reduced) kotlin.math.sin(spin.value / 15f) else 0f
                drawBlender(color, fill.value, spin.value, visuals, drop.value, shake)
            }
            Spacer(Modifier.height(16.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ingredients) { FruitImage(FruitCatalog.require(it).visual, stringResource(FruitCatalog.require(it).nameRes), Modifier.size(40.dp)) }
            }
        }
    }
}

@Composable
fun SmoothieResultScreen(
    ingredients: List<String>,
    sessionId: String,
    onAgain: () -> Unit,
    onRecipeBook: () -> Unit,
    onDone: () -> Unit,
) {
    val container = LocalAppContainer.current
    val audio = LocalAudio.current
    val vm: SmoothieResultViewModel = viewModel(key = "smoothie-$sessionId") {
        SmoothieResultViewModel(sessionId, ingredients, container.coordinator)
    }
    val state by vm.state.collectAsStateWithLifecycle()
    val transition = rememberInfiniteTransition(label = "result")
    val phase by transition.animateFloat(0f, 2f, infiniteRepeatable(tween(2800, easing = LinearEasing)), label = "p")
    val reduced = Fruvi.reducedMotion

    FruviScaffold(title = stringResource(R.string.smoothie_result_title), onBack = onDone) {
        when (val s = state) {
            SmoothieResultState.Loading -> LoadingState()
            is SmoothieResultState.Failed -> Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(blendErrorText(s.error)), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text, textAlign = TextAlign.Center)
                Spacer(Modifier.height(16.dp))
                GameButton(stringResource(R.string.smoothie_try_again), onAgain, Modifier.fillMaxWidth(), style = ButtonStyle.PINK)
            }
            is SmoothieResultState.Done -> {
                val outcome = s.outcome
                LaunchedEffect(outcome) {
                    if (outcome.newlyGranted) audio.play(if (outcome.firstDiscovery) Sfx.ACHIEVEMENT else Sfx.COIN)
                }
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).testTag("smoothie_result"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (outcome.firstDiscovery) Pill(stringResource(R.string.smoothie_new_discovery), FruviColors.Strawberry, Modifier.testTag("new_discovery"))
                    val name = outcome.recipe?.let { stringResource(it.nameRes) } ?: stringResource(R.string.smoothie_mystery_mix)
                    OutlinedTitle(name, 34, if (outcome.recipe != null) FruviColors.Strawberry else FruviColors.Grape, Modifier.testTag("smoothie_name"))
                    Canvas(Modifier.size(200.dp)) {
                        drawSmoothieCup(recipeColor(s.ingredients), FruitCatalog.byId(s.ingredients.first())?.visual, 0.9f, if (reduced) 0f else phase)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        s.ingredients.forEach { FruitImage(FruitCatalog.require(it).visual, stringResource(FruitCatalog.require(it).nameRes), Modifier.size(40.dp)) }
                    }
                    if (outcome.recipe == null) {
                        Text(stringResource(R.string.smoothie_mystery_desc), style = MaterialTheme.typography.bodyMedium, color = Fruvi.palette.text, textAlign = TextAlign.Center)
                    }
                    GameCard(Modifier.fillMaxWidth()) {
                        SectionTitle(stringResource(R.string.results_rewards))
                        if (outcome.newlyGranted) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CoinIcon(Modifier.size(26.dp))
                                Text(" " + stringResource(R.string.results_coins, outcome.reward.coins), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text)
                                Spacer(Modifier.width(16.dp))
                                Text(stringResource(R.string.results_xp, outcome.reward.xp), style = MaterialTheme.typography.titleMedium, color = FruviColors.LeafDark)
                            }
                        } else {
                            Text(stringResource(R.string.results_already_claimed), style = MaterialTheme.typography.bodyMedium, color = Fruvi.palette.textMuted)
                        }
                    }
                    GameButton(stringResource(R.string.smoothie_make_another), onAgain, Modifier.fillMaxWidth().testTag("smoothie_again"), style = ButtonStyle.PINK)
                    GameButton(stringResource(R.string.recipe_book_title), onRecipeBook, Modifier.fillMaxWidth(), style = ButtonStyle.ORANGE)
                    GameButton(stringResource(R.string.smoothie_back_to_lab), onDone, Modifier.fillMaxWidth(), style = ButtonStyle.CREAM)
                }
            }
        }
    }
}

fun blendErrorText(error: BlendError): Int = when (error) {
    BlendError.TOO_FEW -> R.string.ingredients_need_more
    BlendError.TOO_MANY -> R.string.blend_error_too_many
    BlendError.DUPLICATE -> R.string.blend_error_duplicate
    BlendError.LOCKED_FRUIT -> R.string.ingredients_locked
    BlendError.UNKNOWN_FRUIT -> R.string.blend_error_unknown
}

@Composable
fun RecipeBookScreen(onBack: () -> Unit) {
    val container = LocalAppContainer.current
    val discovered by container.smoothies.discovered.collectAsStateWithLifecycle(initialValue = emptyMap())
    var tier by rememberSaveable { mutableIntStateOf(0) }
    val recipes = remember(tier) { RecipeCatalog.all.filter { tier == 0 || it.tier == tier } }

    FruviScaffold(title = stringResource(R.string.recipe_book_title), onBack = onBack) {
        Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
            Text(
                stringResource(R.string.smoothie_discovered, discovered.size, RecipeCatalog.all.size),
                style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text, modifier = Modifier.testTag("recipe_count"),
            )
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (0..5).filter { it != 1 }.forEach { t ->
                    val label = if (t == 0) stringResource(R.string.recipe_filter_all) else pluralStringResource(R.plurals.recipe_filter_fruits, t, t)
                    val selected = tier == t
                    Text(
                        label,
                        modifier = Modifier.clip(RoundedCornerShape(50))
                            .background(if (selected) FruviColors.Orange else Fruvi.palette.card)
                            .border(2.dp, if (selected) FruviColors.Orange else Fruvi.palette.cardBorder, RoundedCornerShape(50))
                            .selectable(selected, role = Role.Tab) { tier = t }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("recipe_filter_$t"),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) Color.White else Fruvi.palette.text,
                        maxLines = 1,
                    )
                }
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 24.dp), modifier = Modifier.navigationBarsPadding().testTag("recipe_list")) {
                items(recipes, key = { it.id }) { recipe -> RecipeRow(recipe, discovered[recipe.id]) }
            }
        }
    }
}

@Composable
private fun RecipeRow(recipe: RecipeDef, timesMade: Int?) {
    val known = timesMade != null
    // Undiscovered recipes reveal one ingredient as a gentle hint.
    val hint = remember(recipe) { recipe.ingredients.minOf { it } }
    GameCard(Modifier.fillMaxWidth().testTag("recipe_${recipe.id}"), contentPadding = 10.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.size(56.dp)) {
                drawSmoothieCup(if (known) recipeColor(recipe.ingredients) else Color(0xFFD9D2C5), null, 0.85f)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (known) stringResource(recipe.nameRes) else stringResource(R.string.recipe_unknown),
                    style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val ids = recipe.ingredients.sorted()
                    ids.forEach { id ->
                        if (known || id == hint) {
                            FruitImage(FruitCatalog.require(id).visual, stringResource(FruitCatalog.require(id).nameRes), Modifier.size(26.dp))
                        } else {
                            Box(Modifier.size(22.dp).clip(CircleShape).background(Color(0x22000000)), contentAlignment = Alignment.Center) {
                                Text("?", style = MaterialTheme.typography.labelMedium, color = Fruvi.palette.textMuted)
                            }
                        }
                        Spacer(Modifier.width(3.dp))
                    }
                }
                if (known) {
                    Text(pluralStringResource(R.plurals.recipe_times_made, timesMade!!, timesMade), style = MaterialTheme.typography.labelSmall, color = Fruvi.palette.textMuted)
                } else {
                    Text(pluralStringResource(R.plurals.recipe_hint, recipe.tier, recipe.tier), style = MaterialTheme.typography.labelSmall, color = Fruvi.palette.textMuted)
                }
            }
        }
    }
}
