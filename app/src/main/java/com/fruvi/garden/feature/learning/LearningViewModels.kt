package com.fruvi.garden.feature.learning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fruvi.garden.core.audio.AudioPlayer
import com.fruvi.garden.core.audio.Sfx
import com.fruvi.garden.domain.learning.LearningDifficulty
import com.fruvi.garden.domain.learning.LearningGame
import com.fruvi.garden.domain.learning.LearningGenerator
import com.fruvi.garden.domain.learning.LearningQuestion
import com.fruvi.garden.domain.learning.MemoryGame
import com.fruvi.garden.domain.model.Stat
import com.fruvi.garden.domain.usecase.LearningOutcome
import com.fruvi.garden.domain.usecase.ProgressCoordinator
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

data class QuizUiState(
    val questions: List<LearningQuestion>,
    val index: Int = 0,
    val picked: Int? = null,
    val correct: Int = 0,
    val finished: Boolean = false,
) {
    val current: LearningQuestion? get() = questions.getOrNull(index)
    val total: Int get() = questions.size
}

/** Runs one round of a multiple-choice learning game. */
class QuizGameViewModel(
    game: LearningGame,
    difficulty: LearningDifficulty,
    private val audio: AudioPlayer,
    seed: Long = System.nanoTime(),
    private val feedbackMs: Long = 900,
) : ViewModel() {
    val sessionId: String = UUID.randomUUID().toString()
    private val _state = MutableStateFlow(QuizUiState(LearningGenerator.session(game, difficulty, Random(seed))))
    val state: StateFlow<QuizUiState> = _state.asStateFlow()

    fun pick(option: Int) {
        val s = _state.value
        val q = s.current ?: return
        if (s.picked != null || s.finished || option !in q.options.indices) return
        val right = option == q.correctIndex
        audio.play(if (right) Sfx.CORRECT else Sfx.WRONG)
        _state.value = s.copy(picked = option, correct = s.correct + if (right) 1 else 0)
        viewModelScope.launch {
            delay(feedbackMs)
            _state.update { cur ->
                val next = cur.index + 1
                if (next >= cur.total) cur.copy(finished = true) else cur.copy(index = next, picked = null)
            }
        }
    }
}

data class MemoryUiState(val version: Int = 0, val complete: Boolean = false)

class MemoryGameViewModel(
    difficulty: LearningDifficulty,
    private val audio: AudioPlayer,
    private val coordinator: ProgressCoordinator,
    seed: Long = System.nanoTime(),
) : ViewModel() {
    val sessionId: String = UUID.randomUUID().toString()
    val game = MemoryGame(LearningGenerator.memoryBoard(difficulty, Random(seed)), Random(seed + 1))
    private val _state = MutableStateFlow(MemoryUiState())
    val state: StateFlow<MemoryUiState> = _state.asStateFlow()

    fun flip(i: Int) {
        when (game.flip(i)) {
            MemoryGame.FlipResult.IGNORED -> return
            MemoryGame.FlipResult.FIRST -> audio.play(Sfx.BUTTON)
            MemoryGame.FlipResult.MATCH -> audio.play(Sfx.CORRECT)
            MemoryGame.FlipResult.MISMATCH -> {
                audio.play(Sfx.WRONG)
                viewModelScope.launch {
                    delay(800)
                    game.hideMismatch()
                    bump()
                }
            }
        }
        bump()
        if (game.isComplete && game.perfect) {
            viewModelScope.launch { coordinator.recordUnique("memory_perfect:$sessionId", Stat.MEMORY_PERFECT) }
        }
    }

    private fun bump() = _state.update { it.copy(version = it.version + 1, complete = game.isComplete) }
}

sealed interface LearningResultState {
    data object Saving : LearningResultState
    data class Done(val outcome: LearningOutcome) : LearningResultState
}

/** Saves a finished round once per session id. */
class LearningResultViewModel(
    session: String, game: LearningGame, difficulty: LearningDifficulty, correct: Int, total: Int,
    coordinator: ProgressCoordinator,
) : ViewModel() {
    private val _state = MutableStateFlow<LearningResultState>(LearningResultState.Saving)
    val state: StateFlow<LearningResultState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.value = LearningResultState.Done(coordinator.recordLearning(session, game.name, difficulty.name, correct, total))
        }
    }
}
