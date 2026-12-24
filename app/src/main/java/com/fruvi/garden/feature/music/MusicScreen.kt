package com.fruvi.garden.feature.music

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.gestures.detectTapGestures
import com.fruvi.garden.R
import com.fruvi.garden.core.audio.AudioPlayer
import com.fruvi.garden.core.designsystem.ButtonStyle
import com.fruvi.garden.core.designsystem.Fruvi
import com.fruvi.garden.core.designsystem.FruitImage
import com.fruvi.garden.core.designsystem.FruviScaffold
import com.fruvi.garden.core.designsystem.GameButton
import com.fruvi.garden.core.di.LocalAppContainer
import com.fruvi.garden.domain.catalog.FruitCatalog
import com.fruvi.garden.domain.model.Stat
import com.fruvi.garden.domain.usecase.ProgressCoordinator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Eight xylophone bars, low to high, each with its fruit. */
val MUSIC_PADS = listOf("plum", "grapes", "blueberry", "kiwi", "lemon", "orange", "peach", "strawberry")

/** Original short melodies (note index, beats). */
object Melodies {
    val all: List<Pair<Int, List<Pair<Int, Int>>>> = listOf(
        R.string.melody_sunny_steps to listOf(0 to 1, 2 to 1, 4 to 1, 2 to 1, 3 to 1, 5 to 1, 4 to 2, 4 to 1, 5 to 1, 6 to 1, 7 to 1, 6 to 1, 4 to 1, 2 to 2),
        R.string.melody_garden_waltz to listOf(4 to 2, 2 to 1, 3 to 2, 1 to 1, 2 to 2, 0 to 1, 1 to 3, 4 to 2, 5 to 1, 6 to 2, 4 to 1, 7 to 3),
        R.string.melody_raindrops to listOf(7 to 1, 6 to 1, 7 to 1, 5 to 1, 6 to 1, 4 to 1, 5 to 1, 3 to 1, 4 to 1, 2 to 1, 3 to 1, 1 to 1, 0 to 2),
    )
}

class MusicViewModel(private val audio: AudioPlayer, private val coordinator: ProgressCoordinator) : ViewModel() {
    private val _lit = MutableStateFlow(-1)
    val lit: StateFlow<Int> = _lit.asStateFlow()
    private var unsaved = 0
    private var playback: Job? = null

    fun tap(i: Int) {
        audio.playNote(i)
        flash(i)
        unsaved++
        if (unsaved >= 10) flush()
    }

    private fun flash(i: Int) {
        _lit.value = i
        viewModelScope.launch {
            delay(180)
            if (_lit.value == i) _lit.value = -1
        }
    }

    fun playMelody(notes: List<Pair<Int, Int>>) {
        playback?.cancel()
        playback = viewModelScope.launch {
            for ((note, beats) in notes) {
                audio.playNote(note)
                flash(note)
                delay(beats * 320L)
            }
        }
    }

    private fun flush() {
        val n = unsaved
        unsaved = 0
        if (n > 0) viewModelScope.launch { coordinator.addStat(Stat.MUSIC_NOTES, n.toLong()) }
    }

    override fun onCleared() {
        // viewModelScope is cancelled here, so save the remaining notes on the app scope.
        val n = unsaved
        unsaved = 0
        if (n > 0) pendingFlush?.invoke(n)
    }

    var pendingFlush: ((Int) -> Unit)? = null
}

@Composable
fun MusicScreen(onBack: () -> Unit) {
    val c = LocalAppContainer.current
    val vm: MusicViewModel = viewModel {
        MusicViewModel(c.audio, c.coordinator).also { m ->
            m.pendingFlush = { n -> c.appScope.launch { c.coordinator.addStat(Stat.MUSIC_NOTES, n.toLong()) } }
        }
    }
    val lit by vm.lit.collectAsStateWithLifecycle()
    FruviScaffold(title = stringResource(R.string.music_title), onBack = onBack) {
        Column(Modifier.fillMaxSize().padding(horizontal = 12.dp).navigationBarsPadding().testTag("music_screen")) {
            Text(stringResource(R.string.music_intro), style = MaterialTheme.typography.bodyMedium, color = Fruvi.palette.text)
            Row(
                Modifier.fillMaxWidth().weight(1f).padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                MUSIC_PADS.forEachIndexed { i, id ->
                    val fruit = FruitCatalog.require(id)
                    val name = stringResource(fruit.nameRes)
                    val desc = stringResource(R.string.music_pad, name, i + 1)
                    val s by animateFloatAsState(if (lit == i) 0.92f else 1f, tween(90), label = "pad")
                    val color = Color(fruit.juiceColor)
                    Box(
                        Modifier.weight(1f).fillMaxHeight(1f - i * 0.06f).scale(s)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.verticalGradient(listOf(color.copy(alpha = 0.75f), color)))
                            .border(if (lit == i) 4.dp else 2.dp, Color.White, RoundedCornerShape(18.dp))
                            // Immediate response on touch-down so fast tapping feels like a real instrument.
                            .pointerInput(i) { detectTapGestures(onPress = { vm.tap(i) }) }
                            .semantics {
                                contentDescription = desc
                                role = Role.Button
                                onClick { vm.tap(i); true }
                            }
                            .testTag("pad_$i"),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        FruitImage(fruit.visual, null, Modifier.padding(top = 8.dp).size(38.dp))
                    }
                }
            }
            Text(stringResource(R.string.music_melodies), style = MaterialTheme.typography.titleSmall, color = Fruvi.palette.text)
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Melodies.all.forEachIndexed { i, (title, notes) ->
                    GameButton(
                        stringResource(title), { vm.playMelody(notes) }, Modifier.weight(1f).testTag("melody_$i"),
                        style = listOf(ButtonStyle.PINK, ButtonStyle.BLUE, ButtonStyle.PURPLE)[i], height = 52.dp,
                        textStyle = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}
