package com.fruvi.garden.feature.garden

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fruvi.garden.R
import com.fruvi.garden.core.audio.Sfx
import com.fruvi.garden.core.designsystem.ButtonStyle
import com.fruvi.garden.core.designsystem.CoinChip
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
import com.fruvi.garden.core.designsystem.Pill
import com.fruvi.garden.core.designsystem.SectionTitle
import com.fruvi.garden.core.designsystem.ToastKind
import com.fruvi.garden.core.designsystem.rarityColor
import com.fruvi.garden.core.designsystem.rarityName
import com.fruvi.garden.core.di.LocalAppContainer
import com.fruvi.garden.data.repository.GardenActionResult
import com.fruvi.garden.domain.catalog.DecorationCatalog
import com.fruvi.garden.domain.catalog.FruitCatalog
import com.fruvi.garden.domain.model.GardenRules
import com.fruvi.garden.domain.model.PlantStage
import com.fruvi.garden.domain.model.PlotStatus
import com.fruvi.garden.domain.repository.PurchaseResult

@Composable
fun rememberGardenViewModel(): GardenViewModel {
    val c = LocalAppContainer.current
    return viewModel { GardenViewModel(c.garden, c.progress, c.coordinator, c.time) }
}

fun stageName(stage: PlantStage): Int = when (stage) {
    PlantStage.EMPTY -> R.string.stage_empty
    PlantStage.SEED -> R.string.stage_seed
    PlantStage.SPROUT -> R.string.stage_sprout
    PlantStage.GROWING -> R.string.stage_growing
    PlantStage.MATURE -> R.string.stage_mature
    PlantStage.HARVEST -> R.string.stage_harvest
}

/** Shows toasts and plays sounds for garden results. */
@Composable
private fun GardenEvents(vm: GardenViewModel) {
    val toaster = LocalToaster.current
    val audio = LocalAudio.current
    val context = LocalContext.current
    LaunchedEffect(vm) {
        vm.events.collect { e ->
            when (e) {
                is GardenEvent.Action -> when (val r = e.result) {
                    GardenActionResult.InsufficientCoins -> { audio.play(Sfx.WRONG); toaster.show(context.getString(R.string.not_enough_coins), ToastKind.ERROR) }
                    GardenActionResult.NotAllowed -> { audio.play(Sfx.WRONG); toaster.show(context.getString(R.string.garden_not_now), ToastKind.ERROR) }
                    is GardenActionResult.Harvested -> {
                        audio.play(Sfx.HARVEST)
                        toaster.show(
                            context.getString(R.string.garden_harvested, context.getString(FruitCatalog.require(r.fruitId).nameRes), r.reward.coins, r.reward.xp),
                            ToastKind.COINS, r.fruitId,
                        )
                    }
                    GardenActionResult.Success -> when (e.kind) {
                        GardenEvent.Kind.WATER -> audio.play(Sfx.WATER)
                        GardenEvent.Kind.PLANT -> { audio.play(Sfx.GARDEN); toaster.show(context.getString(R.string.garden_planted), ToastKind.SUCCESS) }
                        GardenEvent.Kind.BUY_PLOT -> { audio.play(Sfx.COIN); toaster.show(context.getString(R.string.garden_plot_bought), ToastKind.SUCCESS) }
                        GardenEvent.Kind.UPGRADE -> { audio.play(Sfx.COIN); toaster.show(context.getString(R.string.garden_upgraded), ToastKind.SUCCESS) }
                        GardenEvent.Kind.HARVEST -> audio.play(Sfx.HARVEST)
                    }
                }
                is GardenEvent.Decoration -> when (e.result) {
                    PurchaseResult.SUCCESS -> { audio.play(Sfx.COIN); toaster.show(context.getString(R.string.purchase_success), ToastKind.SUCCESS) }
                    PurchaseResult.INSUFFICIENT_COINS -> { audio.play(Sfx.WRONG); toaster.show(context.getString(R.string.not_enough_coins), ToastKind.ERROR) }
                    PurchaseResult.ALREADY_OWNED, PurchaseResult.NOT_AVAILABLE -> Unit
                }
            }
        }
    }
}

@Composable
private fun remainingText(ms: Long): String {
    val (m, s) = GrowthTime.parts(ms)
    return stringResource(R.string.garden_time_left, m, s)
}

@Composable
fun GardenScreen(onPlot: (Int) -> Unit, onShop: () -> Unit) {
    val vm = rememberGardenViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    GardenEvents(vm)
    val transition = rememberInfiniteTransition(label = "garden")
    val sway by transition.animateFloat(-3f, 3f, infiniteRepeatable(tween(1600), RepeatMode.Reverse), label = "sway")
    val reduced = Fruvi.reducedMotion

    FruviScaffold(
        title = stringResource(R.string.garden_title),
        onBack = null,
        actions = { CoinChip(state.coins) },
    ) {
        if (!state.loaded) { LoadingState(); return@FruviScaffold }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp).padding(bottom = 110.dp).testTag("garden_screen"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DecorationStrip(state.decorations.filterValues { it }.keys.toList())
            Text(
                if (state.readyCount > 0) stringResource(R.string.garden_ready_count, state.readyCount) else stringResource(R.string.garden_hint),
                style = MaterialTheme.typography.titleSmall, color = Fruvi.palette.text,
            )
            val cells: List<PlotStatus?> = state.plots + if (state.canBuyPlot) listOf(null) else emptyList()
            cells.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    row.forEach { status ->
                        if (status == null) {
                            BuyPlotCell(state.nextPlotPrice, Modifier.weight(1f), onShop)
                        } else {
                            PlotCell(status, if (reduced) 0f else sway, Modifier.weight(1f), onOpen = { onPlot(status.plot.index) }, onQuick = {
                                when {
                                    status.stage == PlantStage.HARVEST -> vm.harvest(status.plot.index)
                                    status.canWater -> vm.water(status.plot.index)
                                    else -> onPlot(status.plot.index)
                                }
                            })
                        }
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            GameButton(
                stringResource(R.string.garden_shop_title), onShop, Modifier.fillMaxWidth().testTag("garden_shop_button"), style = ButtonStyle.ORANGE,
                leading = { GameIconView(GameIcon.GARDEN, Modifier.size(28.dp), tint = Color.White, accent = FruviColors.Lemon) },
            )
            GameCard(Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.garden_how_title), style = MaterialTheme.typography.titleSmall, color = FruviColors.LeafDark)
                Text(stringResource(R.string.garden_how), style = MaterialTheme.typography.bodyMedium, color = Fruvi.palette.text)
            }
        }
    }
}

@Composable
private fun DecorationStrip(placed: List<String>) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        Modifier.fillMaxWidth().height(110.dp).clip(shape)
            .background(Brush.verticalGradient(listOf(FruviColors.SkyLight, Color(0xFFCFF3B8), FruviColors.Leaf)))
            .border(2.dp, Fruvi.palette.cardBorder, shape)
            .testTag("decoration_strip"),
        contentAlignment = Alignment.Center,
    ) {
        if (placed.isEmpty()) {
            Text(stringResource(R.string.garden_no_decor), style = MaterialTheme.typography.labelLarge, color = FruviColors.Cocoa, textAlign = TextAlign.Center, modifier = Modifier.padding(12.dp))
        } else {
            Row(Modifier.fillMaxSize().padding(6.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Bottom) {
                placed.take(6).forEach { id ->
                    val def = DecorationCatalog.byId(id) ?: return@forEach
                    val name = stringResource(def.nameRes)
                    Canvas(Modifier.size(64.dp).semantics { contentDescription = name }) { drawDecoration(def.kind) }
                }
            }
        }
    }
}

@Composable
private fun PlotCell(status: PlotStatus, sway: Float, modifier: Modifier, onOpen: () -> Unit, onQuick: () -> Unit) {
    val fruit = status.plot.fruitId?.let { FruitCatalog.require(it) }
    val fruitName = fruit?.let { stringResource(it.nameRes) }
    val stage = stringResource(stageName(status.stage))
    GameCard(modifier.testTag("plot_${status.plot.index}"), onClick = onOpen, contentPadding = 6.dp, onClickLabel = stringResource(R.string.garden_open_plot)) {
        Canvas(
            Modifier.fillMaxWidth().aspectRatio(1f).semantics {
                contentDescription = if (fruitName != null) "$fruitName, $stage" else stage
            },
        ) { drawPlot(status.stage, fruit?.visual, status.plot.level, if (status.stage == PlantStage.EMPTY) 0f else sway, status.progress) }
        Text(
            when (status.stage) {
                PlantStage.EMPTY -> stringResource(R.string.garden_tap_to_plant)
                PlantStage.HARVEST -> stringResource(R.string.stage_harvest)
                else -> remainingText(status.remainingMs)
            },
            style = MaterialTheme.typography.labelMedium, color = Fruvi.palette.text, maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        when {
            status.stage == PlantStage.HARVEST -> GameButton(stringResource(R.string.garden_harvest), onQuick, Modifier.fillMaxWidth().testTag("plot_harvest_${status.plot.index}"), style = ButtonStyle.ORANGE, height = 40.dp, textStyle = MaterialTheme.typography.labelLarge)
            status.canWater -> GameButton(stringResource(R.string.garden_water), onQuick, Modifier.fillMaxWidth().testTag("plot_water_${status.plot.index}"), style = ButtonStyle.BLUE, height = 40.dp, textStyle = MaterialTheme.typography.labelLarge)
            else -> Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun BuyPlotCell(price: Int, modifier: Modifier, onShop: () -> Unit) {
    GameCard(modifier.testTag("plot_buy"), onClick = onShop, contentPadding = 6.dp, color = Fruvi.palette.card.copy(alpha = 0.7f)) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f), contentAlignment = Alignment.Center) {
            GameIconView(GameIcon.LOCK, Modifier.size(40.dp))
        }
        Row(Modifier.align(Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
            CoinIcon(Modifier.size(16.dp))
            Text(" $price", style = MaterialTheme.typography.labelMedium, color = Fruvi.palette.text)
        }
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
fun PlantDetailsScreen(index: Int, onBack: () -> Unit) {
    val vm = rememberGardenViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    GardenEvents(vm)
    val status = state.plots.firstOrNull { it.plot.index == index }

    FruviScaffold(title = stringResource(R.string.plant_details_title, index + 1), onBack = onBack, actions = { CoinChip(state.coins) }) {
        when {
            !state.loaded -> LoadingState()
            status == null -> Text(stringResource(R.string.garden_not_now), Modifier.padding(24.dp), color = Fruvi.palette.text)
            status.stage == PlantStage.EMPTY -> SeedPicker(status, state.unlocked, state.coins) { vm.plant(index, it) }
            else -> GrowingDetails(status, state.coins, vm)
        }
    }
}

@Composable
private fun SeedPicker(status: PlotStatus, unlocked: Set<String>, coins: Long, onPlant: (String) -> Unit) {
    val seeds = FruitCatalog.all.filter { it.id in unlocked }
    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        Text(stringResource(R.string.garden_choose_seed), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text)
        Spacer(Modifier.height(6.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 24.dp), modifier = Modifier.navigationBarsPadding().testTag("seed_list")) {
            items(seeds, key = { it.id }) { fruit ->
                val price = GardenRules.seedPrice(fruit.id)
                val minutes = (GardenRules.growthMs(fruit.id, status.plot.level) / 60_000L).toInt().coerceAtLeast(1)
                val reward = GardenRules.harvestReward(fruit.id, status.plot.level)
                GameCard(Modifier.fillMaxWidth(), contentPadding = 10.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FruitImage(fruit.visual, null, Modifier.size(52.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(fruit.nameRes), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text)
                            Pill(stringResource(rarityName(fruit.rarity)), rarityColor(fruit.rarity))
                            Text(stringResource(R.string.garden_seed_info, minutes, reward.coins), style = MaterialTheme.typography.labelMedium, color = Fruvi.palette.textMuted)
                        }
                        GameButton(
                            price.toString(), { onPlant(fruit.id) }, Modifier.testTag("plant_${fruit.id}"),
                            enabled = coins >= price, height = 48.dp, textStyle = MaterialTheme.typography.titleSmall,
                            leading = { CoinIcon(Modifier.size(18.dp)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GrowingDetails(status: PlotStatus, coins: Long, vm: GardenViewModel) {
    val fruit = FruitCatalog.require(status.plot.fruitId!!)
    val transition = rememberInfiniteTransition(label = "plant")
    val sway by transition.animateFloat(-4f, 4f, infiniteRepeatable(tween(1500), RepeatMode.Reverse), label = "sway")
    val reduced = Fruvi.reducedMotion
    val index = status.plot.index
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).testTag("plant_details"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(stringResource(fruit.nameRes), style = MaterialTheme.typography.headlineSmall, color = Fruvi.palette.text)
        Pill(stringResource(stageName(status.stage)), FruviColors.Leaf, Modifier.testTag("plant_stage"))
        Canvas(Modifier.size(220.dp)) { drawPlot(status.stage, fruit.visual, status.plot.level, if (reduced) 0f else sway, status.progress) }
        StageTimeline(status.stage)
        FruviProgressBar(status.progress, Modifier.fillMaxWidth())
        Text(
            if (status.stage == PlantStage.HARVEST) stringResource(R.string.garden_ready) else remainingText(status.remainingMs),
            style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text,
        )
        Text(stringResource(R.string.garden_offline_note), style = MaterialTheme.typography.bodySmall, color = Fruvi.palette.textMuted, textAlign = TextAlign.Center)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            GameButton(
                stringResource(R.string.garden_water), { vm.water(index) }, Modifier.weight(1f).testTag("water_button"),
                style = ButtonStyle.BLUE, enabled = status.canWater,
                leading = { GameIconView(GameIcon.WATER, Modifier.size(24.dp), tint = Color.White, accent = Color.White) },
            )
            GameButton(
                stringResource(R.string.garden_harvest), { vm.harvest(index) }, Modifier.weight(1f).testTag("harvest_button"),
                style = ButtonStyle.ORANGE, enabled = status.stage == PlantStage.HARVEST,
            )
        }
        if (!status.canWater && status.stage != PlantStage.HARVEST) {
            Text(stringResource(R.string.garden_watered_note), style = MaterialTheme.typography.labelMedium, color = Fruvi.palette.textMuted, textAlign = TextAlign.Center)
        }
        UpgradeCard(status.plot.level, coins) { vm.upgrade(index) }
    }
}

@Composable
private fun StageTimeline(current: PlantStage) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        PlantStage.entries.drop(1).forEach { stage ->
            val reached = stage.ordinal <= current.ordinal
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Canvas(Modifier.size(40.dp)) { drawPlot(stage, null, 1) }
                Text(
                    stringResource(stageName(stage)), style = MaterialTheme.typography.labelSmall,
                    color = if (reached) FruviColors.LeafDark else Fruvi.palette.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun UpgradeCard(level: Int, coins: Long, onUpgrade: () -> Unit) {
    GameCard(Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.garden_plot_level, level, GardenRules.MAX_PLOT_LEVEL), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text)
        Text(stringResource(R.string.garden_upgrade_desc), style = MaterialTheme.typography.bodySmall, color = Fruvi.palette.textMuted)
        Spacer(Modifier.height(6.dp))
        if (level >= GardenRules.MAX_PLOT_LEVEL) {
            Pill(stringResource(R.string.garden_max_level), FruviColors.Grape)
        } else {
            val price = GardenRules.upgradePrice(level)
            GameButton(
                stringResource(R.string.garden_upgrade_price, price), onUpgrade, Modifier.fillMaxWidth().testTag("upgrade_button"),
                style = ButtonStyle.PURPLE, enabled = coins >= price, leading = { CoinIcon(Modifier.size(20.dp)) },
            )
        }
    }
}

@Composable
fun GardenShopScreen(onBack: () -> Unit) {
    val vm = rememberGardenViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    GardenEvents(vm)
    FruviScaffold(title = stringResource(R.string.garden_shop_title), onBack = onBack, actions = { CoinChip(state.coins) }) {
        if (!state.loaded) { LoadingState(); return@FruviScaffold }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp).navigationBarsPadding().padding(bottom = 24.dp).testTag("garden_shop"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SectionTitle(stringResource(R.string.garden_shop_plots))
            GameCard(Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.garden_plots_owned, state.plots.size, GardenRules.MAX_PLOTS), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text, modifier = Modifier.testTag("plots_owned_${state.plots.size}"))
                Spacer(Modifier.height(6.dp))
                if (state.canBuyPlot) {
                    GameButton(
                        stringResource(R.string.garden_buy_plot, state.nextPlotPrice), { vm.buyPlot() }, Modifier.fillMaxWidth().testTag("buy_plot_button"),
                        enabled = state.coins >= state.nextPlotPrice, leading = { CoinIcon(Modifier.size(20.dp)) },
                    )
                } else {
                    Pill(stringResource(R.string.garden_all_plots), FruviColors.Grape)
                }
                Text(stringResource(R.string.garden_upgrade_hint), style = MaterialTheme.typography.bodySmall, color = Fruvi.palette.textMuted, modifier = Modifier.padding(top = 6.dp))
            }
            SectionTitle(stringResource(R.string.garden_shop_decor))
            DecorationCatalog.all.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    row.forEach { def ->
                        val owned = def.id in state.decorations
                        val placed = state.decorations[def.id] == true
                        GameCard(Modifier.weight(1f).testTag("decor_${def.id}"), contentPadding = 10.dp) {
                            Canvas(Modifier.fillMaxWidth().height(80.dp)) { drawDecoration(def.kind) }
                            Text(stringResource(def.nameRes), style = MaterialTheme.typography.titleSmall, color = Fruvi.palette.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(4.dp))
                            if (!owned) {
                                GameButton(
                                    def.price.toString(), { vm.buyDecoration(def.id) }, Modifier.fillMaxWidth().testTag("buy_decor_${def.id}"),
                                    enabled = state.coins >= def.price, height = 44.dp, textStyle = MaterialTheme.typography.titleSmall,
                                    leading = { CoinIcon(Modifier.size(18.dp)) },
                                )
                            } else {
                                GameButton(
                                    stringResource(if (placed) R.string.garden_decor_remove else R.string.garden_decor_place),
                                    { vm.setPlaced(def.id, !placed) }, Modifier.fillMaxWidth().testTag("place_decor_${def.id}"),
                                    style = if (placed) ButtonStyle.CREAM else ButtonStyle.BLUE, height = 44.dp, textStyle = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
