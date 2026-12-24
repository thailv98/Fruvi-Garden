package com.fruvi.garden.feature.collection

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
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
import com.fruvi.garden.core.navigation.Routes
import com.fruvi.garden.domain.catalog.AchievementCatalog
import com.fruvi.garden.domain.catalog.DecorationCatalog
import com.fruvi.garden.domain.catalog.FruitCatalog
import com.fruvi.garden.domain.catalog.RecipeCatalog
import com.fruvi.garden.domain.model.DailyMission
import com.fruvi.garden.domain.model.FruitDef
import com.fruvi.garden.domain.model.LevelCurve
import com.fruvi.garden.domain.model.MissionType
import com.fruvi.garden.domain.model.PlayerProfile
import com.fruvi.garden.domain.model.Stat
import com.fruvi.garden.domain.repository.PurchaseResult
import kotlinx.coroutines.launch

@Composable
fun CollectionScreen(onNavigate: (String) -> Unit) {
    val c = LocalAppContainer.current
    val toaster = LocalToaster.current
    val audio = LocalAudio.current
    val res = androidx.compose.ui.platform.LocalResources.current
    val vm: CollectionViewModel = viewModel { CollectionViewModel(c.coordinator) }
    val player by c.progress.player.collectAsStateWithLifecycle(initialValue = PlayerProfile("", "apple", 0, 0))
    val unlocked by c.progress.unlockedFruits.collectAsStateWithLifecycle(initialValue = emptySet())
    val recipes by c.smoothies.discovered.collectAsStateWithLifecycle(initialValue = emptyMap())
    val decor by c.garden.decorations.collectAsStateWithLifecycle(initialValue = emptyMap())
    val achievements by c.achievements.unlocked.collectAsStateWithLifecycle(initialValue = emptyMap())
    var selected by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(vm) {
        vm.results.collect { (id, r) ->
            when (r) {
                PurchaseResult.SUCCESS -> {
                    audio.play(Sfx.ACHIEVEMENT)
                    toaster.show(res.getString(R.string.collection_unlocked_toast, res.getString(FruitCatalog.require(id).nameRes)), ToastKind.SUCCESS, id)
                }
                PurchaseResult.INSUFFICIENT_COINS -> { audio.play(Sfx.WRONG); toaster.show(res.getString(R.string.not_enough_coins), ToastKind.ERROR) }
                else -> Unit
            }
        }
    }

    FruviScaffold(title = stringResource(R.string.collection_title), onBack = null, actions = { CoinChip(player.coins) }) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(96.dp),
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp).testTag("collection_screen"),
            contentPadding = PaddingValues(bottom = 110.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SummaryCard(stringResource(R.string.collection_recipes), recipes.size, RecipeCatalog.all.size, GameIcon.SMOOTHIE, Modifier.weight(1f).testTag("summary_recipes")) { onNavigate(Routes.RECIPE_BOOK) }
                        SummaryCard(stringResource(R.string.collection_achievements), achievements.size, AchievementCatalog.all.size, GameIcon.TROPHY, Modifier.weight(1f).testTag("summary_achievements")) { onNavigate(Routes.ACHIEVEMENTS) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SummaryCard(stringResource(R.string.collection_decorations), decor.size, DecorationCatalog.all.size, GameIcon.GARDEN, Modifier.weight(1f)) { onNavigate(Routes.GARDEN_SHOP) }
                        SummaryCard(stringResource(R.string.collection_profile), player.level, LevelCurve.MAX_LEVEL, GameIcon.PROFILE, Modifier.weight(1f).testTag("summary_profile")) { onNavigate(Routes.PROFILE) }
                    }
                    SectionTitle(stringResource(R.string.collection_fruits, unlocked.size, FruitCatalog.all.size))
                }
            }
            items(FruitCatalog.all, key = { it.id }) { fruit ->
                val owned = fruit.id in unlocked
                val name = stringResource(fruit.nameRes)
                GameCard(
                    Modifier.testTag("collection_${fruit.id}").semantics { stateDescription = if (owned) res.getString(R.string.unlocked) else res.getString(R.string.locked) },
                    onClick = { selected = fruit.id }, contentPadding = 8.dp,
                ) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        FruitImage(fruit.visual, null, Modifier.size(60.dp), silhouette = if (owned) null else Color(0x66000000))
                        if (!owned) GameIconView(GameIcon.LOCK, Modifier.size(24.dp))
                    }
                    Text(
                        if (owned) name else stringResource(R.string.collection_level_short, fruit.unlockLevel),
                        style = MaterialTheme.typography.labelMedium, color = Fruvi.palette.text,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.align(Alignment.CenterHorizontally),
                    )
                }
            }
        }
    }

    selected?.let { id ->
        val fruit = FruitCatalog.byId(id) ?: return@let
        FruitInfoDialog(
            fruit = fruit, owned = id in unlocked, level = player.level, coins = player.coins,
            onUnlock = { vm.unlock(id) },
            onLearnMore = { selected = null; onNavigate(Routes.fruitDetail(id)) },
            onDismiss = { selected = null },
        )
    }
}

@Composable
private fun SummaryCard(title: String, value: Int, total: Int, icon: GameIcon, modifier: Modifier, onClick: () -> Unit) {
    GameCard(modifier, onClick = onClick, contentPadding = 10.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GameIconView(icon, Modifier.size(30.dp))
            Spacer(Modifier.width(6.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelLarge, color = Fruvi.palette.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(stringResource(R.string.count_of, value, total), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text)
            }
        }
        FruviProgressBar(value / total.toFloat(), Modifier.fillMaxWidth().padding(top = 4.dp), color = FruviColors.Orange)
    }
}

@Composable
fun FruitInfoDialog(fruit: FruitDef, owned: Boolean, level: Int, coins: Long, onUnlock: () -> Unit, onLearnMore: () -> Unit, onDismiss: () -> Unit) {
    val price = fruit.rarity.unlockPrice
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("fruit_dialog"),
        containerColor = Fruvi.palette.card,
        title = { Text(stringResource(fruit.nameRes), style = MaterialTheme.typography.headlineSmall, color = Fruvi.palette.text) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                FruitImage(fruit.visual, null, Modifier.size(110.dp), silhouette = if (owned) null else Color(0x66000000))
                Pill(stringResource(rarityName(fruit.rarity)), rarityColor(fruit.rarity))
                Spacer(Modifier.height(8.dp))
                if (owned) {
                    Text(stringResource(fruit.descriptionRes), style = MaterialTheme.typography.bodyMedium, color = Fruvi.palette.text, textAlign = TextAlign.Center)
                } else {
                    Text(stringResource(R.string.collection_unlock_info, fruit.unlockLevel, price), style = MaterialTheme.typography.bodyMedium, color = Fruvi.palette.text, textAlign = TextAlign.Center)
                    Text(stringResource(R.string.collection_your_level, level), style = MaterialTheme.typography.labelLarge, color = Fruvi.palette.textMuted)
                }
            }
        },
        confirmButton = {
            if (owned) {
                GameButton(stringResource(R.string.collection_learn_more), onLearnMore, Modifier.testTag("learn_more_button"), height = 48.dp, style = ButtonStyle.BLUE)
            } else {
                GameButton(
                    stringResource(R.string.collection_unlock_now, price), onUnlock, Modifier.testTag("unlock_button"), height = 48.dp,
                    enabled = coins >= price, style = ButtonStyle.ORANGE, leading = { CoinIcon(Modifier.size(18.dp)) },
                )
            }
        },
        dismissButton = { GameButton(stringResource(R.string.close), onDismiss, height = 48.dp, style = ButtonStyle.CREAM) },
    )
}

@Composable
fun ProfileScreen(onBack: () -> Unit, onNavigate: (String) -> Unit) {
    val c = LocalAppContainer.current
    val scope = rememberCoroutineScope()
    val toaster = LocalToaster.current
    val res = androidx.compose.ui.platform.LocalResources.current
    val player by c.progress.player.collectAsStateWithLifecycle(initialValue = null)
    val stats by c.progress.stats.collectAsStateWithLifecycle(initialValue = emptyMap())
    val unlocked by c.progress.unlockedFruits.collectAsStateWithLifecycle(initialValue = emptySet())

    FruviScaffold(title = stringResource(R.string.profile_title), onBack = onBack) {
        val p = player ?: run { LoadingState(); return@FruviScaffold }
        var name by rememberSaveable(p.name) { mutableStateOf(p.name) }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).navigationBarsPadding().padding(bottom = 24.dp).testTag("profile_screen"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GameCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FruitImage(FruitCatalog.require(p.avatarFruit).visual, stringResource(R.string.profile_avatar), Modifier.size(72.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(p.name, style = MaterialTheme.typography.headlineSmall, color = Fruvi.palette.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(stringResource(R.string.home_level, p.level), style = MaterialTheme.typography.titleSmall, color = FruviColors.LeafDark)
                        FruviProgressBar(LevelCurve.progressInLevel(p.xp), Modifier.fillMaxWidth())
                        Text(stringResource(R.string.profile_total_xp, p.xp), style = MaterialTheme.typography.labelSmall, color = Fruvi.palette.textMuted)
                    }
                }
            }
            GameCard(Modifier.fillMaxWidth()) {
                SectionTitle(stringResource(R.string.profile_name))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(16) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_field"),
                    supportingText = { Text(stringResource(R.string.profile_name_hint, 16)) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                )
                GameButton(
                    stringResource(R.string.profile_save), {
                        scope.launch {
                            c.progress.updateProfile(name, p.avatarFruit)
                            toaster.show(res.getString(R.string.profile_saved), ToastKind.SUCCESS)
                        }
                    },
                    Modifier.fillMaxWidth().testTag("profile_save"), enabled = name.isNotBlank() && name.trim() != p.name, height = 48.dp,
                )
            }
            GameCard(Modifier.fillMaxWidth()) {
                SectionTitle(stringResource(R.string.profile_avatar))
                FruitCatalog.all.filter { it.id in unlocked }.chunked(6).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { fruit ->
                            val sel = fruit.id == p.avatarFruit
                            val label = stringResource(fruit.nameRes)
                            Box(
                                Modifier.weight(1f).height(52.dp).clip(RoundedCornerShape(14.dp))
                                    .background(if (sel) Color(0xFFFFE3B3) else Color.Transparent)
                                    .border(2.dp, if (sel) FruviColors.Orange else Color.Transparent, RoundedCornerShape(14.dp))
                                    .selectable(sel, role = Role.RadioButton) { scope.launch { c.progress.updateProfile(p.name, fruit.id) } }
                                    .semantics { contentDescription = label }
                                    .testTag("avatar_${fruit.id}"),
                                contentAlignment = Alignment.Center,
                            ) { FruitImage(fruit.visual, null, Modifier.size(42.dp)) }
                        }
                        repeat(6 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }
            GameCard(Modifier.fillMaxWidth()) {
                SectionTitle(stringResource(R.string.profile_stats))
                PROFILE_STATS.forEach { (stat, label) -> StatRow(stringResource(label), (stats[stat] ?: 0L).toString()) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GameButton(stringResource(R.string.achievements_title), { onNavigate(Routes.ACHIEVEMENTS) }, Modifier.weight(1f), style = ButtonStyle.ORANGE)
                GameButton(stringResource(R.string.missions_title), { onNavigate(Routes.MISSIONS) }, Modifier.weight(1f), style = ButtonStyle.BLUE)
            }
        }
    }
}

private val PROFILE_STATS = listOf(
    Stat.GAMES_PLAYED to R.string.stat_games_played,
    Stat.FRUITS_SLICED to R.string.stat_fruits_sliced,
    Stat.BEST_COMBO to R.string.stat_best_combo,
    Stat.PERFECT_SLICES to R.string.stat_perfect_slices,
    Stat.BEST_CLASSIC to R.string.stat_best_classic,
    Stat.BEST_TIME_ATTACK to R.string.stat_best_time_attack,
    Stat.BEST_TAP to R.string.stat_best_tap,
    Stat.CHALLENGE_CLEARED to R.string.stat_challenges,
    Stat.SMOOTHIES_MADE to R.string.stat_smoothies,
    Stat.HARVESTS to R.string.stat_harvests,
    Stat.QUIZ_CORRECT to R.string.stat_correct_answers,
    Stat.MISSIONS_CLAIMED to R.string.stat_missions,
    Stat.COINS_EARNED to R.string.stat_coins_earned,
)

@Composable
private fun StatRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp).semantics(mergeDescendants = true) {}) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Fruvi.palette.text, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.titleSmall, color = FruviColors.LeafDark)
    }
}

@Composable
fun AchievementsScreen(onBack: () -> Unit) {
    val c = LocalAppContainer.current
    val vm: AchievementsViewModel = viewModel { AchievementsViewModel(c.progress, c.smoothies, c.garden, c.achievements) }
    val items by vm.items.collectAsStateWithLifecycle()
    FruviScaffold(title = stringResource(R.string.achievements_title), onBack = onBack) {
        val list = items ?: run { LoadingState(); return@FruviScaffold }
        Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
            Text(stringResource(R.string.count_of, list.count { it.unlocked }, list.size), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text, modifier = Modifier.testTag("achievement_count"))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 8.dp), modifier = Modifier.navigationBarsPadding().testTag("achievement_list")) {
                items(list, key = { it.def.id }) { item ->
                    GameCard(
                        Modifier.fillMaxWidth().testTag("achievement_${item.def.id}"),
                        color = if (item.unlocked) Color(0xFFFFF6D6) else Fruvi.palette.card, contentPadding = 10.dp,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(contentAlignment = Alignment.Center) {
                                FruitImage(FruitCatalog.require(item.def.iconFruit).visual, null, Modifier.size(48.dp), silhouette = if (item.unlocked) null else Color(0x55000000))
                                if (item.unlocked) GameIconView(GameIcon.TROPHY, Modifier.size(22.dp).align(Alignment.BottomEnd))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(stringResource(item.def.titleRes), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text)
                                Text(stringResource(item.def.descRes), style = MaterialTheme.typography.bodySmall, color = Fruvi.palette.textMuted)
                                if (!item.unlocked) {
                                    FruviProgressBar(item.fraction, Modifier.fillMaxWidth().padding(top = 4.dp), color = FruviColors.Orange)
                                    Text(stringResource(R.string.count_of_long, item.progress.coerceAtMost(item.def.target), item.def.target), style = MaterialTheme.typography.labelSmall, color = Fruvi.palette.textMuted)
                                } else {
                                    Text(stringResource(R.string.achievement_done), style = MaterialTheme.typography.labelMedium, color = FruviColors.LeafDark)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CoinIcon(Modifier.size(16.dp)); Text(" ${item.def.coins}", style = MaterialTheme.typography.labelMedium, color = Fruvi.palette.text)
                                }
                                Text(stringResource(R.string.results_xp, item.def.xp), style = MaterialTheme.typography.labelMedium, color = FruviColors.LeafDark)
                            }
                        }
                    }
                }
            }
        }
    }
}

fun missionPlural(type: MissionType): Int = when (type) {
    MissionType.SLICE_FRUITS -> R.plurals.mission_slice
    MissionType.PLAY_GAMES -> R.plurals.mission_play
    MissionType.PERFECT_SLICES -> R.plurals.mission_perfect
    MissionType.MAKE_SMOOTHIES -> R.plurals.mission_smoothie
    MissionType.HARVEST -> R.plurals.mission_harvest
    MissionType.WATER_PLANTS -> R.plurals.mission_water
    MissionType.QUIZ_CORRECT -> R.plurals.mission_quiz
    MissionType.LEARNING_SESSIONS -> R.plurals.mission_learn
    MissionType.TAP_POPS -> R.plurals.mission_tap
}

fun missionIcon(type: MissionType): String = when (type) {
    MissionType.SLICE_FRUITS -> "watermelon"
    MissionType.PLAY_GAMES -> "orange"
    MissionType.PERFECT_SLICES -> "starfruit"
    MissionType.MAKE_SMOOTHIES -> "strawberry"
    MissionType.HARVEST -> "apple"
    MissionType.WATER_PLANTS -> "blueberry"
    MissionType.QUIZ_CORRECT -> "lemon"
    MissionType.LEARNING_SESSIONS -> "pear"
    MissionType.TAP_POPS -> "cherry"
}

@Composable
fun MissionsScreen(onBack: () -> Unit) {
    val c = LocalAppContainer.current
    val toaster = LocalToaster.current
    val audio = LocalAudio.current
    val res = androidx.compose.ui.platform.LocalResources.current
    val vm: MissionsViewModel = viewModel { MissionsViewModel(c.missions, c.coordinator, c.time) }
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(vm) {
        vm.claims.collect { (m, ok) ->
            if (ok) { audio.play(Sfx.COIN); toaster.show(res.getString(R.string.missions_claimed_toast, m.def.coins, m.def.xp), ToastKind.COINS) }
        }
    }
    FruviScaffold(title = stringResource(R.string.missions_title), onBack = onBack) {
        val s = state ?: run { LoadingState(); return@FruviScaffold }
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp).testTag("missions_screen"), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val totalMinutes = s.msUntilReset / 60_000
            Text(stringResource(R.string.missions_reset_in, totalMinutes / 60, totalMinutes % 60), style = MaterialTheme.typography.titleSmall, color = Fruvi.palette.textMuted, modifier = Modifier.testTag("missions_reset"))
            s.missions.forEach { m -> MissionCard(m) { vm.claim(m) } }
            Text(stringResource(R.string.missions_note), style = MaterialTheme.typography.bodySmall, color = Fruvi.palette.textMuted)
        }
    }
}

@Composable
fun MissionCard(m: DailyMission, onClaim: (() -> Unit)?) {
    GameCard(Modifier.fillMaxWidth().testTag("mission_${m.def.id}"), contentPadding = 12.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FruitImage(FruitCatalog.require(missionIcon(m.def.type)).visual, null, Modifier.size(44.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(pluralStringResource(missionPlural(m.def.type), m.def.target, m.def.target), style = MaterialTheme.typography.titleSmall, color = Fruvi.palette.text)
                FruviProgressBar(m.fraction, Modifier.fillMaxWidth().padding(vertical = 3.dp), color = FruviColors.Orange)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.count_of, m.progress.coerceAtMost(m.def.target), m.def.target), style = MaterialTheme.typography.labelMedium, color = Fruvi.palette.textMuted)
                    Spacer(Modifier.width(10.dp))
                    CoinIcon(Modifier.size(14.dp))
                    Text(" ${m.def.coins}  " + stringResource(R.string.results_xp, m.def.xp), style = MaterialTheme.typography.labelMedium, color = Fruvi.palette.text)
                }
            }
            if (onClaim != null) {
                Spacer(Modifier.width(8.dp))
                when {
                    m.claimed -> Pill(stringResource(R.string.claimed), FruviColors.Leaf, Modifier.testTag("claimed_${m.def.id}"))
                    else -> GameButton(
                        stringResource(R.string.claim), onClaim, Modifier.testTag("claim_${m.def.id}"),
                        enabled = m.completed, height = 44.dp, style = ButtonStyle.ORANGE, textStyle = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}
