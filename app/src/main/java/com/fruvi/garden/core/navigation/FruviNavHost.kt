package com.fruvi.garden.core.navigation

import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fruvi.garden.R
import com.fruvi.garden.core.audio.Sfx
import com.fruvi.garden.core.designsystem.Fruvi
import com.fruvi.garden.core.designsystem.FruviColors
import com.fruvi.garden.core.designsystem.GameIcon
import com.fruvi.garden.core.designsystem.GameIconView
import com.fruvi.garden.core.designsystem.LocalAudio
import com.fruvi.garden.domain.model.GameMode
import com.fruvi.garden.feature.gameplay.ChallengeSelectScreen
import com.fruvi.garden.feature.gameplay.GameScreen
import com.fruvi.garden.feature.gameplay.GameSummary
import com.fruvi.garden.feature.gameplay.PlayMenuScreen
import com.fruvi.garden.feature.gameplay.ResultsScreen
import com.fruvi.garden.feature.home.HomeScreen
import com.fruvi.garden.feature.collection.AchievementsScreen
import com.fruvi.garden.feature.collection.CollectionScreen
import com.fruvi.garden.feature.collection.MissionsScreen
import com.fruvi.garden.feature.collection.ProfileScreen
import com.fruvi.garden.feature.garden.GardenScreen
import com.fruvi.garden.feature.garden.GardenShopScreen
import com.fruvi.garden.feature.garden.PlantDetailsScreen
import com.fruvi.garden.feature.smoothie.BlenderScreen
import com.fruvi.garden.feature.smoothie.IngredientSelectScreen
import com.fruvi.garden.feature.smoothie.IngredientSelection
import com.fruvi.garden.feature.smoothie.RecipeBookScreen
import com.fruvi.garden.feature.smoothie.SmoothieLabScreen
import com.fruvi.garden.feature.smoothie.SmoothieResultScreen
import com.fruvi.garden.core.designsystem.LocalToaster
import com.fruvi.garden.core.designsystem.ToastHost
import com.fruvi.garden.core.designsystem.ToastKind
import com.fruvi.garden.core.di.LocalAppContainer
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fruvi.garden.feature.settings.SettingsScreen
import com.fruvi.garden.feature.settings.SettingsLink
import com.fruvi.garden.domain.learning.LearningDifficulty
import com.fruvi.garden.domain.learning.LearningGame
import com.fruvi.garden.feature.learning.LearningMenuScreen
import com.fruvi.garden.feature.learning.LearningResultScreen
import com.fruvi.garden.feature.learning.MemoryGameScreen
import com.fruvi.garden.feature.learning.QuizGameScreen
import com.fruvi.garden.feature.encyclopedia.EncyclopediaScreen
import com.fruvi.garden.feature.encyclopedia.FruitDetailScreen
import com.fruvi.garden.feature.twoplayer.TwoPlayerMenuScreen
import com.fruvi.garden.feature.twoplayer.TwoPlayerMatchScreen
import com.fruvi.garden.feature.music.MusicScreen
import com.fruvi.garden.feature.parent.ParentZoneScreen
import com.fruvi.garden.feature.about.AboutScreen
import com.fruvi.garden.feature.about.PrivacyScreen
import com.fruvi.garden.feature.splash.SplashScreen

private data class Tab(val route: String, @StringRes val label: Int, val icon: GameIcon, val accent: Color)

private val TABS = listOf(
    Tab(Routes.HOME, R.string.tab_home, GameIcon.HOME, FruviColors.Strawberry),
    Tab(Routes.PLAY, R.string.tab_play, GameIcon.PLAY, FruviColors.Orange),
    Tab(Routes.SMOOTHIE, R.string.tab_smoothie, GameIcon.SMOOTHIE, FruviColors.Strawberry),
    Tab(Routes.GARDEN, R.string.tab_garden, GameIcon.GARDEN, FruviColors.Leaf),
    Tab(Routes.COLLECTION, R.string.tab_collection, GameIcon.COLLECTION, FruviColors.Lemon),
    Tab(Routes.SETTINGS, R.string.tab_settings, GameIcon.SETTINGS, FruviColors.Grape),
)

private val SETTINGS_LINKS = listOf(
    SettingsLink(Routes.PARENT, R.string.parent_title, GameIcon.PARENT),
    SettingsLink(Routes.PRIVACY, R.string.privacy_title, GameIcon.SHIELD),
    SettingsLink(Routes.ABOUT, R.string.about_title, GameIcon.INFO),
)

private inline fun <reified E : Enum<E>> enumArg(value: String?, fallback: E): E =
    runCatching { enumValueOf<E>(value.orEmpty()) }.getOrDefault(fallback)

/**
 * Pops the back stack only while the current screen is fully on-screen (RESUMED). A second back or
 * quit tap during the exit transition would otherwise pop the screen underneath as well.
 */
fun NavHostController.popIfResumed(): Boolean =
    if (currentBackStackEntry?.lifecycle?.currentState == androidx.lifecycle.Lifecycle.State.RESUMED) popBackStack() else false

fun NavHostController.navigateTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

fun NavHostController.goHome() {
    navigate(Routes.HOME) {
        popUpTo(Routes.HOME) { inclusive = false }
        launchSingleTop = true
    }
}

@Composable
fun FruviNavHost(navController: NavHostController = rememberNavController(), startDestination: String = Routes.SPLASH) {
    val entry by navController.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val showBar = route in Routes.tabs
    val container = LocalAppContainer.current
    val audio = LocalAudio.current
    val res = androidx.compose.ui.platform.LocalResources.current
    val missions by remember(container) {
        container.missions.observeToday(container.time.todayKey())
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    // Celebrate every achievement as it unlocks, wherever the player is.
    LaunchedEffect(container) {
        container.coordinator.unlockedAchievements.collect { def ->
            audio.play(Sfx.ACHIEVEMENT)
            container.toaster.show(res.getString(R.string.achievement_unlocked, res.getString(def.titleRes)), ToastKind.TROPHY, def.iconFruit)
        }
    }

    CompositionLocalProvider(LocalToaster provides container.toaster) {
    Box(Modifier.fillMaxSize()) {
        NavHost(navController, startDestination = startDestination, modifier = Modifier.fillMaxSize()) {
            composable(Routes.SPLASH) {
                SplashScreen(onDone = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                        launchSingleTop = true
                    }
                })
            }
            composable(Routes.HOME) {
                HomeScreen(
                    onNavigate = { r -> if (r in Routes.tabs) navController.navigateTab(r) else navController.navigate(r) },
                    onPlayNow = { navController.navigateTab(Routes.PLAY) },
                    missions = missions,
                )
            }
            composable(Routes.PLAY) {
                PlayMenuScreen(
                    onBack = null,
                    onStart = { navController.navigate(Routes.game(it)) },
                    onChallenges = { navController.navigate(Routes.CHALLENGES) },
                    onTwoPlayer = { navController.navigate(Routes.TWO_PLAYER) },
                )
            }
            composable(Routes.CHALLENGES) {
                ChallengeSelectScreen(onBack = { navController.popIfResumed() }, onStart = { navController.navigate(Routes.game(GameMode.CHALLENGE, it)) })
            }
            composable(
                Routes.GAME,
                arguments = listOf(
                    navArgument("mode") { type = NavType.StringType },
                    navArgument("level") { type = NavType.IntType; defaultValue = 0 },
                ),
            ) { backStack ->
                val mode = runCatching { GameMode.valueOf(backStack.arguments?.getString("mode").orEmpty()) }.getOrDefault(GameMode.CLASSIC)
                val level = backStack.arguments?.getInt("level") ?: 0
                GameScreen(
                    mode = mode,
                    challengeLevel = level,
                    onFinished = { summary ->
                        navController.navigate(Routes.results(Uri.encode(summary.encode()))) {
                            popUpTo(Routes.GAME) { inclusive = true }
                        }
                    },
                    onQuit = { navController.popIfResumed() },
                )
            }
            composable(Routes.RESULTS, arguments = listOf(navArgument("summary") { type = NavType.StringType })) { backStack ->
                val summary = GameSummary.decode(backStack.arguments?.getString("summary")?.let { Uri.decode(it) })
                ResultsScreen(
                    summary = summary,
                    onPlayAgain = { s ->
                        navController.navigate(Routes.game(s.mode, s.challengeLevel)) { popUpTo(Routes.RESULTS) { inclusive = true } }
                    },
                    onNextLevel = { level ->
                        navController.navigate(Routes.game(GameMode.CHALLENGE, level)) { popUpTo(Routes.RESULTS) { inclusive = true } }
                    },
                    onHome = { navController.goHome() },
                )
            }
            composable(Routes.SMOOTHIE) {
                SmoothieLabScreen(onSelect = { navController.navigate(Routes.SMOOTHIE_SELECT) }, onRecipeBook = { navController.navigate(Routes.RECIPE_BOOK) })
            }
            composable(Routes.SMOOTHIE_SELECT) {
                IngredientSelectScreen(onBack = { navController.popIfResumed() }, onBlend = { navController.navigate(Routes.smoothieBlend(it)) })
            }
            composable(Routes.SMOOTHIE_BLEND, arguments = listOf(navArgument("ingredients") { type = NavType.StringType })) { backStack ->
                val ids = IngredientSelection.parse(backStack.arguments?.getString("ingredients"))
                BlenderScreen(
                    ingredients = ids,
                    onDone = { session ->
                        navController.navigate(Routes.smoothieResult(ids, session)) {
                            popUpTo(Routes.SMOOTHIE) { inclusive = false }
                        }
                    },
                    onBack = { navController.popIfResumed() },
                )
            }
            composable(
                Routes.SMOOTHIE_RESULT,
                arguments = listOf(navArgument("ingredients") { type = NavType.StringType }, navArgument("session") { type = NavType.StringType }),
            ) { backStack ->
                val ids = IngredientSelection.parse(backStack.arguments?.getString("ingredients"))
                val session = backStack.arguments?.getString("session").orEmpty()
                SmoothieResultScreen(
                    ingredients = ids, sessionId = session,
                    onAgain = { navController.navigate(Routes.SMOOTHIE_SELECT) { popUpTo(Routes.SMOOTHIE) { inclusive = false } } },
                    onRecipeBook = { navController.navigate(Routes.RECIPE_BOOK) { popUpTo(Routes.SMOOTHIE) { inclusive = false } } },
                    onDone = { navController.popBackStack(Routes.SMOOTHIE, inclusive = false) },
                )
            }
            composable(Routes.RECIPE_BOOK) { RecipeBookScreen(onBack = { navController.popIfResumed() }) }
            composable(Routes.GARDEN) {
                GardenScreen(onPlot = { navController.navigate(Routes.plantDetails(it)) }, onShop = { navController.navigate(Routes.GARDEN_SHOP) })
            }
            composable(Routes.PLANT_DETAILS, arguments = listOf(navArgument("index") { type = NavType.IntType })) { backStack ->
                PlantDetailsScreen(index = backStack.arguments?.getInt("index") ?: 0, onBack = { navController.popIfResumed() })
            }
            composable(Routes.GARDEN_SHOP) { GardenShopScreen(onBack = { navController.popIfResumed() }) }
            composable(Routes.COLLECTION) {
                CollectionScreen(onNavigate = { navController.navigate(it) })
            }
            composable(Routes.PROFILE) { ProfileScreen(onBack = { navController.popIfResumed() }, onNavigate = { navController.navigate(it) }) }
            composable(Routes.ACHIEVEMENTS) { AchievementsScreen(onBack = { navController.popIfResumed() }) }
            composable(Routes.MISSIONS) { MissionsScreen(onBack = { navController.popIfResumed() }) }
            composable(Routes.LEARNING) {
                LearningMenuScreen(onBack = { navController.popIfResumed() }, onStart = { g, d -> navController.navigate(Routes.learningGame(g.name, d.name)) })
            }
            composable(
                Routes.LEARNING_GAME,
                arguments = listOf(navArgument("game") { type = NavType.StringType }, navArgument("difficulty") { type = NavType.StringType }),
            ) { backStack ->
                val game = enumArg(backStack.arguments?.getString("game"), LearningGame.RECOGNITION)
                val difficulty = enumArg(backStack.arguments?.getString("difficulty"), LearningDifficulty.EASY)
                val finish: (Int, Int, String) -> Unit = { correct, total, session ->
                    navController.navigate(Routes.learningResult(game.name, difficulty.name, correct, total, session)) {
                        popUpTo(Routes.LEARNING) { inclusive = false }
                    }
                }
                if (game == LearningGame.MEMORY) {
                    MemoryGameScreen(difficulty, onBack = { navController.popIfResumed() }, onFinished = finish)
                } else {
                    QuizGameScreen(game, difficulty, onBack = { navController.popIfResumed() }, onFinished = finish)
                }
            }
            composable(
                Routes.LEARNING_RESULT,
                arguments = listOf(
                    navArgument("game") { type = NavType.StringType }, navArgument("difficulty") { type = NavType.StringType },
                    navArgument("correct") { type = NavType.IntType }, navArgument("total") { type = NavType.IntType },
                    navArgument("session") { type = NavType.StringType },
                ),
            ) { backStack ->
                val a = backStack.arguments
                val game = enumArg(a?.getString("game"), LearningGame.RECOGNITION)
                val difficulty = enumArg(a?.getString("difficulty"), LearningDifficulty.EASY)
                val total = (a?.getInt("total") ?: 0).coerceAtLeast(0)
                LearningResultScreen(
                    game, difficulty, (a?.getInt("correct") ?: 0).coerceIn(0, total), total, a?.getString("session").orEmpty(),
                    onAgain = { navController.navigate(Routes.learningGame(game.name, difficulty.name)) { popUpTo(Routes.LEARNING) { inclusive = false } } },
                    onMenu = { navController.popBackStack(Routes.LEARNING, inclusive = false) },
                )
            }
            composable(Routes.ENCYCLOPEDIA) {
                EncyclopediaScreen(onBack = { navController.popIfResumed() }, onFruit = { navController.navigate(Routes.fruitDetail(it)) })
            }
            composable(Routes.FRUIT_DETAIL, arguments = listOf(navArgument("fruitId") { type = NavType.StringType })) { backStack ->
                FruitDetailScreen(
                    fruitId = backStack.arguments?.getString("fruitId").orEmpty(),
                    onBack = { navController.popIfResumed() },
                    onFruit = { id -> navController.navigate(Routes.fruitDetail(id)) { popUpTo(Routes.FRUIT_DETAIL) { inclusive = true } } },
                )
            }
            composable(Routes.TWO_PLAYER) {
                TwoPlayerMenuScreen(onBack = { navController.popIfResumed() }, onStart = { navController.navigate(Routes.TWO_PLAYER_GAME) })
            }
            composable(Routes.TWO_PLAYER_GAME) { TwoPlayerMatchScreen(onExit = { navController.popBackStack(Routes.TWO_PLAYER, inclusive = false) }) }
            composable(Routes.MUSIC) { MusicScreen(onBack = { navController.popIfResumed() }) }
            composable(Routes.PARENT) { ParentZoneScreen(onBack = { navController.popIfResumed() }, onNavigate = { navController.navigate(it) }) }
            composable(Routes.PRIVACY) { PrivacyScreen(onBack = { navController.popIfResumed() }) }
            composable(Routes.ABOUT) { AboutScreen(onBack = { navController.popIfResumed() }) }
            composable(Routes.SETTINGS) {
                SettingsScreen(onBack = null, links = SETTINGS_LINKS, onNavigate = { navController.navigate(it) })
            }
        }
        AnimatedVisibility(
            visible = showBar,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
        ) {
            GameBottomBar(current = route, onSelect = { navController.navigateTab(it) })
        }
        ToastHost(container.toaster, Modifier.align(Alignment.TopCenter))
    }
    }
}

@Composable
private fun GameBottomBar(current: String?, onSelect: (String) -> Unit) {
    val audio = LocalAudio.current
    val shape = RoundedCornerShape(28.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .shadow(8.dp, shape)
            .clip(shape)
            .background(Fruvi.palette.card)
            .border(2.dp, Fruvi.palette.cardBorder, shape)
            .padding(horizontal = 4.dp, vertical = 6.dp)
            .testTag("bottom_bar"),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        TABS.forEach { tab ->
            val selected = tab.route == current
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (selected) tab.accent.copy(alpha = 0.2f) else Color.Transparent)
                    .selectable(selected = selected, role = Role.Tab, onClick = { audio.play(Sfx.BUTTON); onSelect(tab.route) })
                    .padding(vertical = 4.dp)
                    .testTag("tab_${tab.route}"),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                GameIconView(tab.icon, Modifier.size(if (selected) 30.dp else 26.dp), accent = tab.accent)
                Text(
                    stringResource(tab.label),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = if (selected) Fruvi.palette.text else Fruvi.palette.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
