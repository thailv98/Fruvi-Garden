package com.fruvi.garden.feature.smoothie

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fruvi.garden.data.repository.BlendError
import com.fruvi.garden.data.repository.BlendOutcome
import com.fruvi.garden.data.repository.SmoothieRules
import com.fruvi.garden.domain.catalog.FruitCatalog
import com.fruvi.garden.domain.catalog.RecipeCatalog
import com.fruvi.garden.domain.model.RecipeDef
import com.fruvi.garden.domain.usecase.ProgressCoordinator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Pure selection logic for the ingredient picker (unit tested). */
object IngredientSelection {
    sealed interface Change {
        data class Updated(val selection: List<String>) : Change
        data object Full : Change
        data object Locked : Change
    }

    fun toggle(selection: List<String>, fruitId: String, unlocked: Set<String>): Change = when {
        fruitId in selection -> Change.Updated(selection - fruitId)
        fruitId !in unlocked -> Change.Locked
        selection.size >= SmoothieRules.MAX_INGREDIENTS -> Change.Full
        else -> Change.Updated(selection + fruitId)
    }

    /** Recipe that the current selection would make, if any. */
    fun preview(selection: List<String>): RecipeDef? =
        if (selection.size >= SmoothieRules.MIN_INGREDIENTS) RecipeCatalog.match(selection) else null

    fun parse(arg: String?): List<String> =
        arg.orEmpty().split(',').map { it.trim() }.filter { it.isNotEmpty() && FruitCatalog.byId(it) != null }.distinct()
}

sealed interface SmoothieResultState {
    data object Loading : SmoothieResultState
    data class Done(val outcome: BlendOutcome.Success, val ingredients: List<String>) : SmoothieResultState
    data class Failed(val error: BlendError) : SmoothieResultState
}

/** Blends exactly once per session id, so re-entering the screen never duplicates rewards. */
class SmoothieResultViewModel(
    private val sessionId: String,
    private val ingredients: List<String>,
    private val coordinator: ProgressCoordinator,
) : ViewModel() {
    private val _state = MutableStateFlow<SmoothieResultState>(SmoothieResultState.Loading)
    val state: StateFlow<SmoothieResultState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.value = when (val outcome = coordinator.blend(sessionId, ingredients)) {
                is BlendOutcome.Success -> SmoothieResultState.Done(outcome, ingredients)
                is BlendOutcome.Invalid -> SmoothieResultState.Failed(outcome.error)
            }
        }
    }
}

class IngredientSelectViewModel : ViewModel() {
    private val _selection = MutableStateFlow<List<String>>(emptyList())
    val selection: StateFlow<List<String>> = _selection.asStateFlow()

    fun toggle(fruitId: String, unlocked: Set<String>): IngredientSelection.Change {
        val change = IngredientSelection.toggle(_selection.value, fruitId, unlocked)
        if (change is IngredientSelection.Change.Updated) _selection.update { change.selection }
        return change
    }

    fun clear() { _selection.value = emptyList() }
}
