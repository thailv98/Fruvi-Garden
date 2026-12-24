package com.fruvi.garden.feature.parent

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.core.net.toUri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fruvi.garden.R
import com.fruvi.garden.core.audio.Sfx
import com.fruvi.garden.core.datastore.AppSettings
import com.fruvi.garden.core.designsystem.ButtonStyle
import com.fruvi.garden.core.designsystem.Fruvi
import com.fruvi.garden.core.designsystem.FruviColors
import com.fruvi.garden.core.designsystem.FruviScaffold
import com.fruvi.garden.core.designsystem.GameButton
import com.fruvi.garden.core.designsystem.GameCard
import com.fruvi.garden.core.designsystem.GameIcon
import com.fruvi.garden.core.designsystem.GameIconView
import com.fruvi.garden.core.designsystem.LocalToaster
import com.fruvi.garden.core.designsystem.SectionTitle
import com.fruvi.garden.core.designsystem.ToastKind
import com.fruvi.garden.core.di.LocalAppContainer
import com.fruvi.garden.core.navigation.Routes
import com.fruvi.garden.feature.settings.ToggleRow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ParentZoneScreen(onBack: () -> Unit, onNavigate: (String) -> Unit) {
    var unlocked by rememberSaveable { mutableStateOf(false) }
    FruviScaffold(title = stringResource(R.string.parent_title), onBack = onBack) {
        if (!unlocked) ParentGateView { unlocked = true } else ParentContent(onNavigate)
    }
}

@Composable
fun ParentGateView(onPassed: () -> Unit) {
    val c = LocalAppContainer.current
    val gate = remember { ParentGateLogic(c.time) }
    var input by rememberSaveable { mutableStateOf("") }
    var message by remember { mutableIntStateOf(0) }
    var question by remember { mutableIntStateOf(0) } // bumps on new question
    var lockMs by remember { mutableLongStateOf(0L) }
    LaunchedEffect(lockMs > 0) {
        while (gate.lockRemainingMs() > 0) { lockMs = gate.lockRemainingMs(); delay(500) }
        lockMs = 0
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp).navigationBarsPadding().testTag("parent_gate"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        GameIconView(GameIcon.PARENT, Modifier.size(64.dp))
        Text(stringResource(R.string.parent_gate_intro), style = MaterialTheme.typography.bodyMedium, color = Fruvi.palette.text, textAlign = TextAlign.Center)
        val (qa, qb) = remember(question) { gate.a to gate.b }
        Text(stringResource(R.string.parent_gate_question, qa, qb), style = MaterialTheme.typography.headlineMedium, color = Fruvi.palette.text, modifier = Modifier.testTag("gate_question"))
        Box(
            Modifier.fillMaxWidth(0.6f).height(56.dp).clip(RoundedCornerShape(16.dp)).background(Fruvi.palette.card)
                .border(2.dp, Fruvi.palette.cardBorder, RoundedCornerShape(16.dp)).testTag("gate_input"),
            contentAlignment = Alignment.Center,
        ) { Text(input.ifEmpty { "—" }, style = MaterialTheme.typography.headlineSmall, color = Fruvi.palette.text) }
        if (lockMs > 0) {
            Text((lockMs / 1000 + 1).toInt().let { sec -> androidx.compose.ui.res.pluralStringResource(R.plurals.parent_gate_locked, sec, sec) }, color = FruviColors.Strawberry, style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }.testTag("gate_locked"))
        } else if (message != 0) {
            Text(stringResource(message), color = FruviColors.Strawberry, style = MaterialTheme.typography.titleSmall, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        }
        val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "⌫", "0", "OK")
        keys.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { k ->
                    val label = when (k) { "⌫" -> stringResource(R.string.parent_gate_delete); "OK" -> stringResource(R.string.ok); else -> k }
                    GameButton(
                        label,
                        {
                            when (k) {
                                "⌫" -> input = input.dropLast(1)
                                "OK" -> {
                                    when (gate.submit(input)) {
                                        ParentGateLogic.Result.PASSED -> onPassed()
                                        ParentGateLogic.Result.WRONG -> { message = R.string.parent_gate_wrong; question++ }
                                        ParentGateLogic.Result.LOCKED -> { message = 0; lockMs = gate.lockRemainingMs(); question++ }
                                    }
                                    input = ""
                                }
                                else -> if (input.length < 3) input += k
                            }
                        },
                        Modifier.width(84.dp).testTag("key_$k"),
                        style = if (k == "OK") ButtonStyle.PRIMARY else ButtonStyle.CREAM,
                        enabled = lockMs == 0L, height = 56.dp,
                        textStyle = if (k.length > 1) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun ParentContent(onNavigate: (String) -> Unit) {
    val c = LocalAppContainer.current
    val context = LocalContext.current
    val res = androidx.compose.ui.platform.LocalResources.current
    val toaster = LocalToaster.current
    val scope = rememberCoroutineScope()
    val settings by c.settingsStore.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
    var confirmStep by rememberSaveable { mutableIntStateOf(0) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).navigationBarsPadding().testTag("parent_content"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        GameCard(Modifier.fillMaxWidth()) {
            SectionTitle(stringResource(R.string.parent_gameplay))
            ToggleRow(R.string.parent_hazards, settings.hazardsEnabled, "hazards_switch") { scope.launch { c.settingsStore.setHazards(it) } }
            Text(stringResource(R.string.parent_hazards_desc), style = MaterialTheme.typography.bodySmall, color = Fruvi.palette.textMuted)
            ToggleRow(R.string.parent_two_player, settings.twoPlayerEnabled, "two_player_switch") { scope.launch { c.settingsStore.setTwoPlayer(it) } }
            ToggleRow(R.string.settings_reduced_motion, settings.reducedMotion, "parent_motion_switch") { scope.launch { c.settingsStore.setReducedMotion(it) } }
        }
        GameCard(Modifier.fillMaxWidth()) {
            SectionTitle(stringResource(R.string.parent_info))
            ParentLink(R.string.privacy_title, GameIcon.SHIELD, "link_privacy") { onNavigate(Routes.PRIVACY) }
            ParentLink(R.string.about_title, GameIcon.INFO, "link_about") { onNavigate(Routes.ABOUT) }
            ParentLink(R.string.parent_rate, GameIcon.TROPHY, "link_rate") {
                val id = context.packageName
                val market = Intent(Intent.ACTION_VIEW, "market://details?id=$id".toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                try {
                    context.startActivity(market)
                } catch (_: ActivityNotFoundException) {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, "https://play.google.com/store/apps/details?id=$id".toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (_: ActivityNotFoundException) {
                        toaster.show(res.getString(R.string.parent_no_store), ToastKind.ERROR)
                    }
                }
            }
        }
        GameCard(Modifier.fillMaxWidth()) {
            SectionTitle(stringResource(R.string.parent_data))
            Text(stringResource(R.string.parent_data_desc), style = MaterialTheme.typography.bodySmall, color = Fruvi.palette.textMuted)
            Spacer(Modifier.height(8.dp))
            GameButton(stringResource(R.string.parent_reset), { confirmStep = 1 }, Modifier.fillMaxWidth().testTag("reset_button"), style = ButtonStyle.PINK)
        }
    }

    if (confirmStep > 0) {
        AlertDialog(
            onDismissRequest = { confirmStep = 0 },
            modifier = Modifier.testTag("reset_dialog"),
            containerColor = Fruvi.palette.card,
            title = { Text(stringResource(if (confirmStep == 1) R.string.parent_reset_title else R.string.parent_reset_final_title), color = Fruvi.palette.text) },
            text = { Text(stringResource(if (confirmStep == 1) R.string.parent_reset_body else R.string.parent_reset_final_body), color = Fruvi.palette.text) },
            confirmButton = {
                GameButton(
                    stringResource(if (confirmStep == 1) R.string.parent_reset_continue else R.string.parent_reset_confirm),
                    {
                        if (confirmStep == 1) confirmStep = 2 else {
                            confirmStep = 0
                            c.appScope.launch {
                                c.progress.resetAll()
                                c.initialize()
                                c.audio.play(Sfx.BUTTON)
                                c.toaster.show(res.getString(R.string.parent_reset_done), ToastKind.SUCCESS)
                            }
                        }
                    },
                    Modifier.testTag("reset_confirm"), style = ButtonStyle.PINK, height = 48.dp,
                )
            },
            dismissButton = { GameButton(stringResource(R.string.cancel), { confirmStep = 0 }, Modifier.testTag("reset_cancel"), style = ButtonStyle.CREAM, height = 48.dp) },
        )
    }
}

@Composable
private fun ParentLink(label: Int, icon: GameIcon, tag: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(14.dp)).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 4.dp).testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GameIconView(icon, Modifier.size(28.dp))
        Spacer(Modifier.width(12.dp))
        Text(stringResource(label), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text, modifier = Modifier.weight(1f))
        Text("›", style = MaterialTheme.typography.headlineSmall, color = Fruvi.palette.textMuted)
    }
}
