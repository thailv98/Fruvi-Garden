package com.fruvi.garden.feature.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fruvi.garden.core.common.TimeProvider
import com.fruvi.garden.data.repository.AchievementRepository
import com.fruvi.garden.data.repository.AchievementRules
import com.fruvi.garden.data.repository.AchievementSnapshot
import com.fruvi.garden.data.repository.GardenRepository
import com.fruvi.garden.data.repository.MissionRepository
import com.fruvi.garden.data.repository.SmoothieRepository
import com.fruvi.garden.domain.catalog.AchievementCatalog
import com.fruvi.garden.domain.model.AchievementDef
import com.fruvi.garden.domain.model.DailyMission
import com.fruvi.garden.domain.repository.ProgressRepository
import com.fruvi.garden.domain.repository.PurchaseResult
import com.fruvi.garden.domain.usecase.ProgressCoordinator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZonedDateTime

data class AchievementItem(val def: AchievementDef, val progress: Long, val unlockedAt: Long?) {
    val unlocked: Boolean get() = unlockedAt != null
    val fraction: Float get() = if (unlocked) 1f else (progress.toFloat() / def.target).coerceIn(0f, 1f)
}

/** Live snapshot of everything achievements can depend on. */
fun achievementSnapshots(
    progress: ProgressRepository,
    smoothies: SmoothieRepository,
    garden: GardenRepository,
): Flow<AchievementSnapshot> = combine(
    progress.stats, progress.player, progress.unlockedFruits, smoothies.discovered,
    combine(garden.plots, garden.decorations) { p, d -> p.size to d.size },
) { stats, player, unlocked, recipes, (plots, decor) ->
    AchievementSnapshot(stats, player.level, unlocked.size, recipes.size, plots, decor)
}

class AchievementsViewModel(
    progress: ProgressRepository,
    smoothies: SmoothieRepository,
    garden: GardenRepository,
    achievements: AchievementRepository,
) : ViewModel() {
    val items: StateFlow<List<AchievementItem>?> = combine(achievementSnapshots(progress, smoothies, garden), achievements.unlocked) { snap, unlocked ->
        AchievementCatalog.all.map { AchievementItem(it, AchievementRules.progress(it, snap), unlocked[it.id]) }
            .sortedWith(compareBy<AchievementItem> { if (it.unlocked) 1 else 0 }.thenByDescending { it.fraction })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
}

data class MissionsUiState(val missions: List<DailyMission>, val msUntilReset: Long)

/** Today's missions. The local date is re-evaluated every second, so a new day (or time-zone change) shows new missions. */
@OptIn(ExperimentalCoroutinesApi::class)
class MissionsViewModel(
    private val missions: MissionRepository,
    private val coordinator: ProgressCoordinator,
    private val time: TimeProvider,
) : ViewModel() {
    private val clock = flow { while (true) { emit(time.nowMillis()); delay(1000) } }
    private val today = clock.map { time.todayKey() }.distinctUntilChanged()

    val state: StateFlow<MissionsUiState?> = combine(
        today.flatMapLatest { key ->
            flow { missions.ensureToday(); emit(Unit) }.flatMapLatest { missions.observeToday(key) }
        },
        clock,
    ) { list, now -> MissionsUiState(list, msUntilMidnight(now)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _claims = MutableSharedFlow<Pair<DailyMission, Boolean>>(extraBufferCapacity = 4)
    val claims: SharedFlow<Pair<DailyMission, Boolean>> = _claims.asSharedFlow()

    fun claim(mission: DailyMission) {
        viewModelScope.launch { _claims.emit(mission to coordinator.claimMission(mission.def.id)) }
    }

    private fun msUntilMidnight(now: Long): Long {
        val zone = time.zone()
        val next = ZonedDateTime.ofInstant(Instant.ofEpochMilli(now), zone).toLocalDate().plusDays(1).atStartOfDay(zone)
        return (next.toInstant().toEpochMilli() - now).coerceAtLeast(0)
    }
}

class CollectionViewModel(private val coordinator: ProgressCoordinator) : ViewModel() {
    private val _results = MutableSharedFlow<Pair<String, PurchaseResult>>(extraBufferCapacity = 4)
    val results: SharedFlow<Pair<String, PurchaseResult>> = _results.asSharedFlow()

    fun unlock(fruitId: String) {
        viewModelScope.launch { _results.emit(fruitId to coordinator.unlockFruit(fruitId)) }
    }
}
