package com.fruvi.garden.feature.garden

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fruvi.garden.core.common.TimeProvider
import com.fruvi.garden.data.repository.GardenActionResult
import com.fruvi.garden.data.repository.GardenRepository
import com.fruvi.garden.domain.model.GardenRules
import com.fruvi.garden.domain.model.PlotStatus
import com.fruvi.garden.domain.repository.ProgressRepository
import com.fruvi.garden.domain.repository.PurchaseResult
import com.fruvi.garden.domain.usecase.ProgressCoordinator
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GardenUiState(
    val loaded: Boolean = false,
    val plots: List<PlotStatus> = emptyList(),
    val decorations: Map<String, Boolean> = emptyMap(),
    val coins: Long = 0,
    val unlocked: Set<String> = emptySet(),
) {
    val canBuyPlot: Boolean get() = plots.size < GardenRules.MAX_PLOTS
    val nextPlotPrice: Int get() = GardenRules.plotPrice(plots.size)
    val readyCount: Int get() = plots.count { it.stage == com.fruvi.garden.domain.model.PlantStage.HARVEST }
}

sealed interface GardenEvent {
    data class Action(val kind: Kind, val result: GardenActionResult) : GardenEvent
    data class Decoration(val result: PurchaseResult) : GardenEvent
    enum class Kind { PLANT, WATER, HARVEST, BUY_PLOT, UPGRADE }
}

/** Garden state with a one-second clock so growth progress (including offline growth) is always current. */
class GardenViewModel(
    private val garden: GardenRepository,
    progress: ProgressRepository,
    private val coordinator: ProgressCoordinator,
    time: TimeProvider,
) : ViewModel() {
    private val clock = flow {
        while (true) {
            emit(time.nowMillis())
            delay(1000)
        }
    }

    val state: StateFlow<GardenUiState> = combine(
        garden.plots, garden.decorations, progress.player.map { it.coins }, progress.unlockedFruits, clock,
    ) { plots, decor, coins, unlocked, now ->
        GardenUiState(true, plots.sortedBy { it.index }.map { GardenRules.status(it, now) }, decor, coins, unlocked)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GardenUiState())

    private val _events = MutableSharedFlow<GardenEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<GardenEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch { garden.ensureInitialized() }
    }

    private fun act(kind: GardenEvent.Kind, block: suspend () -> GardenActionResult) {
        viewModelScope.launch { _events.emit(GardenEvent.Action(kind, block())) }
    }

    fun plant(index: Int, fruitId: String) = act(GardenEvent.Kind.PLANT) { coordinator.plant(index, fruitId) }
    fun water(index: Int) = act(GardenEvent.Kind.WATER) { coordinator.water(index) }
    fun harvest(index: Int) = act(GardenEvent.Kind.HARVEST) { coordinator.harvest(index) }
    fun buyPlot() = act(GardenEvent.Kind.BUY_PLOT) { coordinator.buyPlot() }
    fun upgrade(index: Int) = act(GardenEvent.Kind.UPGRADE) { coordinator.upgradePlot(index) }

    fun buyDecoration(id: String) {
        viewModelScope.launch { _events.emit(GardenEvent.Decoration(coordinator.buyDecoration(id))) }
    }

    fun setPlaced(id: String, placed: Boolean) {
        viewModelScope.launch { garden.setDecorationPlaced(id, placed) }
    }
}

/** "3m 05s" style remaining-time formatting split into parts for localized templates. */
object GrowthTime {
    fun parts(ms: Long): Pair<Long, Long> {
        val total = (ms + 999) / 1000
        return total / 60 to total % 60
    }
}
