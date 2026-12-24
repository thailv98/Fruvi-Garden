package com.fruvi.garden.core.di

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import com.fruvi.garden.core.audio.AudioPlayer
import com.fruvi.garden.core.audio.SoundManager
import com.fruvi.garden.core.common.SystemTimeProvider
import com.fruvi.garden.core.common.TimeProvider
import com.fruvi.garden.core.database.FruviDatabase
import com.fruvi.garden.core.datastore.SettingsStore
import com.fruvi.garden.data.repository.AchievementRepository
import com.fruvi.garden.data.repository.GardenRepository
import com.fruvi.garden.data.repository.LearningRepository
import com.fruvi.garden.data.repository.MissionRepository
import com.fruvi.garden.data.repository.ProgressRepositoryImpl
import com.fruvi.garden.data.repository.SmoothieRepository
import com.fruvi.garden.domain.usecase.ProgressCoordinator
import com.fruvi.garden.domain.repository.ProgressRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Lightweight manual dependency injection. One instance lives in [com.fruvi.garden.FruviApp];
 * tests can build their own with an in-memory database and fake clock.
 */
class AppContainer(
    val context: Context,
    val database: FruviDatabase,
    val settingsStore: SettingsStore,
    val time: TimeProvider,
    audioFactory: () -> AudioPlayer,
) {
    val appScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val progress: ProgressRepository = ProgressRepositoryImpl(database, time)
    val smoothies = SmoothieRepository(database, progress, time)
    val garden = GardenRepository(database, progress, time)
    val missions = MissionRepository(database, progress, time)
    val achievements = AchievementRepository(database, progress, time)
    val learning = LearningRepository(database)
    val toaster = com.fruvi.garden.core.designsystem.Toaster()
    val coordinator = ProgressCoordinator(progress, smoothies, garden, missions, achievements, learning)

    /** Creates first-run rows for every system (idempotent). */
    suspend fun initialize() {
        progress.ensureInitialized()
        garden.ensureInitialized()
        missions.ensureToday()
        coordinator.afterChange()
    }
    val audio: AudioPlayer by lazy(audioFactory)

    companion object {
        fun create(context: Context): AppContainer {
            val app = context.applicationContext
            return AppContainer(
                context = app,
                database = FruviDatabase.build(app),
                settingsStore = SettingsStore.create(app, CoroutineScope(SupervisorJob() + Dispatchers.IO)),
                time = SystemTimeProvider,
                audioFactory = { SoundManager(app) },
            )
        }
    }
}

val LocalAppContainer = staticCompositionLocalOf<AppContainer> { error("AppContainer not provided") }
