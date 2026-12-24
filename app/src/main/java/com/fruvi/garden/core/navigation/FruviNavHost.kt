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
import com.fruvi.garden.feature.settings.SettingsScreen
import com.fruvi.garden.feature.splash.SplashScreen

private data class Tab(val route: String, @StringRes val label: Int, val icon: GameIcon, val accent: Color)

private val TABS = listOf(
    Tab(Routes.HOME, R.string.tab_home, GameIcon.HOME, FruviColors.Strawberry),
    Tab(Routes.PLAY, R.string.tab_play, GameIcon.PLAY, FruviColors.Orange),
    Tab(Routes.SETTINGS, R.string.tab_settings, GameIcon.SETTINGS, FruviColors.Grape),
)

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
                    onNavigate = { navController.navigate(it) },
                    onPlayNow = { navController.navigateTab(Routes.PLAY) },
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
                ChallengeSelectScreen(onBack = { navController.popBackStack() }, onStart = { navController.navigate(Routes.game(GameMode.CHALLENGE, it)) })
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
                    onQuit = { navController.popBackStack() },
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
            composable(Routes.SETTINGS) {
                SettingsScreen(onBack = null, links = emptyList(), onNavigate = { navController.navigate(it) })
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
