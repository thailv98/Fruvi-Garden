package com.fruvi.garden.feature.gameplay

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fruvi.garden.core.audio.AudioPlayer
import com.fruvi.garden.core.audio.Sfx
import com.fruvi.garden.core.datastore.SettingsStore
import com.fruvi.garden.core.gameengine.GameEngine
import com.fruvi.garden.core.gameengine.GameEventKind
import com.fruvi.garden.core.gameengine.GameEventListener
import com.fruvi.garden.core.gameengine.ModeConfig
import com.fruvi.garden.domain.catalog.ChallengeCatalog
import com.fruvi.garden.domain.catalog.FruitCatalog
import com.fruvi.garden.domain.model.FruitDef
import com.fruvi.garden.domain.model.GameMode
import com.fruvi.garden.domain.repository.ProgressRepository
import com.fruvi.garden.domain.usecase.ProgressCoordinator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface GameUiState {
    data object Loading : GameUiState
    data class Running(val engine: GameEngine) : GameUiState
    data class Finished(val summary: GameSummary) : GameUiState
}

class GameViewModel(
    private val mode: GameMode,
    private val challengeLevel: Int,
    private val progress: ProgressRepository,
    private val coordinator: ProgressCoordinator,
    private val settings: SettingsStore,
    private val audio: AudioPlayer,
    private val seed: Long = System.nanoTime(),
) : ViewModel() {

    /** Unique id for this round: the reward ledger key that prevents duplicate rewards. */
    val sessionId: String = UUID.randomUUID().toString()

    private val _state = MutableStateFlow<GameUiState>(GameUiState.Loading)
    val state: StateFlow<GameUiState> = _state.asStateFlow()
    private var saving = false

    init {
        viewModelScope.launch {
            val hazards = settings.current().hazardsEnabled
            val level = if (mode == GameMode.CHALLENGE) ChallengeCatalog.level(challengeLevel.coerceAtLeast(1)) else null
            val pool: List<FruitDef> = if (level != null) {
                level.fruitPool.mapNotNull { FruitCatalog.byId(it) }
            } else {
                val unlocked = progress.currentUnlocked()
                FruitCatalog.all.filter { it.id in unlocked }.ifEmpty {
                    // Safe fallback when data is missing or corrupted.
                    FruitCatalog.all.filter { it.id in FruitCatalog.starterIds }
                }
            }
            val config = ModeConfig.forMode(mode, hazards, level)
            val engine = GameEngine(config, pool, seed, GameEventListener { kind, _ -> onEngineEvent(kind) })
            _state.value = GameUiState.Running(engine)
        }
    }

    private fun onEngineEvent(kind: GameEventKind) {
        when (kind) {
            GameEventKind.SLICE -> { audio.play(Sfx.SLICE); audio.play(Sfx.SPLASH) }
            GameEventKind.PERFECT -> { audio.play(Sfx.SLICE); audio.play(Sfx.SPLASH); audio.play(Sfx.COIN) }
            GameEventKind.COMBO, GameEventKind.STREAK -> audio.play(Sfx.COMBO)
            GameEventKind.MISS -> audio.play(Sfx.MISS)
            GameEventKind.HAZARD -> audio.play(Sfx.WRONG)
            GameEventKind.WIN -> audio.play(Sfx.ACHIEVEMENT)
            GameEventKind.GAME_OVER -> audio.play(Sfx.MISS)
        }
    }

    fun pause() = (state.value as? GameUiState.Running)?.engine?.pause()
    fun resume() = (state.value as? GameUiState.Running)?.engine?.resume()

    /** Ends the round early (Relax "Finish" or pause-menu "End round"). */
    fun endRound() {
        val engine = (state.value as? GameUiState.Running)?.engine ?: return
        engine.finish()
        onGameOver()
    }

    /** Called by the screen once the engine reports game over. Saves the result exactly once. */
    fun onGameOver() {
        val engine = (state.value as? GameUiState.Running)?.engine ?: return
        if (saving || !engine.isOver) return
        saving = true
        viewModelScope.launch {
            val result = engine.result()
            val outcome = coordinator.recordGame(sessionId, result)
            _state.value = GameUiState.Finished(GameSummary.from(result, outcome))
        }
    }
}
