package com.fruvi.garden.feature.settings

import android.app.Activity
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fruvi.garden.R
import com.fruvi.garden.core.common.LocaleHelper
import com.fruvi.garden.core.datastore.AppSettings
import com.fruvi.garden.core.datastore.MusicTrack
import com.fruvi.garden.core.designsystem.Fruvi
import com.fruvi.garden.core.designsystem.FruviColors
import com.fruvi.garden.core.designsystem.FruviScaffold
import com.fruvi.garden.core.designsystem.GameCard
import com.fruvi.garden.core.designsystem.GameIcon
import com.fruvi.garden.core.designsystem.GameIconView
import com.fruvi.garden.core.designsystem.SectionTitle
import com.fruvi.garden.core.di.LocalAppContainer
import kotlinx.coroutines.launch

data class SettingsLink(val route: String, @StringRes val label: Int, val icon: GameIcon)

@Composable
fun SettingsScreen(
    onBack: (() -> Unit)?,
    links: List<SettingsLink>,
    onNavigate: (String) -> Unit,
) {
    val container = LocalAppContainer.current
    val store = container.settingsStore
    val settings by store.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    FruviScaffold(title = stringResource(R.string.settings_title), onBack = onBack) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).testTag("settings_screen"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GameCard(Modifier.fillMaxWidth()) {
                SectionTitle(stringResource(R.string.settings_audio))
                VolumeSlider(R.string.settings_music_volume, settings.musicVolume, "music_slider") { v -> scope.launch { store.setMusicVolume(v) } }
                VolumeSlider(R.string.settings_sfx_volume, settings.sfxVolume, "sfx_slider") { v -> scope.launch { store.setSfxVolume(v) } }
                ToggleRow(R.string.settings_mute, settings.muted, "mute_switch") { scope.launch { store.setMuted(it) } }
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.settings_music_track), style = MaterialTheme.typography.titleSmall, color = Fruvi.palette.text)
                listOf(
                    MusicTrack.GARDEN to R.string.track_garden,
                    MusicTrack.PLAYFUL to R.string.track_playful,
                    MusicTrack.OFF to R.string.track_off,
                ).forEach { (track, label) ->
                    ChoiceRow(stringResource(label), settings.musicTrack == track, "track_${track.name}") { scope.launch { store.setMusicTrack(track) } }
                }
            }
            GameCard(Modifier.fillMaxWidth()) {
                SectionTitle(stringResource(R.string.settings_display))
                ToggleRow(R.string.settings_reduced_motion, settings.reducedMotion, "reduced_motion_switch") { scope.launch { store.setReducedMotion(it) } }
                Text(stringResource(R.string.settings_reduced_motion_desc), style = MaterialTheme.typography.bodySmall, color = Fruvi.palette.textMuted)
            }
            GameCard(Modifier.fillMaxWidth()) {
                SectionTitle(stringResource(R.string.settings_language))
                val current = remember { LocaleHelper.saved(context) }
                listOf(
                    LocaleHelper.SYSTEM to R.string.language_system,
                    LocaleHelper.ENGLISH to R.string.language_english,
                    LocaleHelper.VIETNAMESE to R.string.language_vietnamese,
                ).forEach { (code, label) ->
                    ChoiceRow(stringResource(label), current == code, "lang_$code") {
                        if (code != current) {
                            LocaleHelper.save(context, code)
                            (context as? Activity)?.recreate()
                        }
                    }
                }
            }
            if (links.isNotEmpty()) {
                GameCard(Modifier.fillMaxWidth()) {
                    SectionTitle(stringResource(R.string.settings_more))
                    links.forEach { link ->
                        Row(
                            Modifier.fillMaxWidth().height(56.dp)
                                .selectable(selected = false, role = Role.Button, onClick = { onNavigate(link.route) })
                                .testTag("link_${link.route}"),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            GameIconView(link.icon, Modifier.size(32.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(stringResource(link.label), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text, modifier = Modifier.weight(1f))
                            Text("›", style = MaterialTheme.typography.headlineSmall, color = Fruvi.palette.textMuted)
                        }
                    }
                }
            }
            Spacer(Modifier.height(90.dp))
        }
    }
}

@Composable
fun VolumeSlider(@StringRes label: Int, value: Float, tag: String, onChange: (Float) -> Unit) {
    var local by remember(value) { mutableFloatStateOf(value) }
    val name = stringResource(label)
    Text("$name · ${(local * 100).toInt()}%", style = MaterialTheme.typography.titleSmall, color = Fruvi.palette.text)
    Slider(
        value = local,
        onValueChange = { local = it },
        onValueChangeFinished = { onChange(local) },
        modifier = Modifier.fillMaxWidth().testTag(tag).semantics { contentDescription = name },
        colors = SliderDefaults.colors(thumbColor = FruviColors.Orange, activeTrackColor = FruviColors.Leaf),
    )
}

@Composable
fun ToggleRow(@StringRes label: Int, checked: Boolean, tag: String, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(56.dp).toggleable(checked, role = Role.Switch, onValueChange = onChange).testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(label), style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null, colors = SwitchDefaults.colors(checkedTrackColor = FruviColors.Leaf, checkedThumbColor = Color.White))
    }
}

@Composable
fun ChoiceRow(label: String, selected: Boolean, tag: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(52.dp).selectable(selected, role = Role.RadioButton, onClick = onClick).testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.titleMedium, color = Fruvi.palette.text)
    }
}
