package com.fruvi.garden.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.room.Room
import com.fruvi.garden.core.audio.SilentAudioPlayer
import com.fruvi.garden.core.common.FakeTimeProvider
import com.fruvi.garden.core.database.FruviDatabase
import com.fruvi.garden.core.datastore.SettingsStore
import com.fruvi.garden.core.designsystem.FruviTheme
import com.fruvi.garden.core.designsystem.LocalAudio
import com.fruvi.garden.core.di.AppContainer
import com.fruvi.garden.core.di.LocalAppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.util.UUID

object TestApp {
    fun container(context: Context, time: FakeTimeProvider = FakeTimeProvider(System.currentTimeMillis())): AppContainer {
        val db = Room.inMemoryDatabaseBuilder(context, FruviDatabase::class.java).allowMainThreadQueries().build()
        val store = SettingsStore.create(context, CoroutineScope(SupervisorJob() + Dispatchers.IO), "test_settings_${UUID.randomUUID()}")
        return AppContainer(context, db, store, time) { SilentAudioPlayer }
    }
}

@Composable
fun TestHost(container: AppContainer, dark: Boolean = false, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalAppContainer provides container, LocalAudio provides container.audio) {
        FruviTheme(darkTheme = dark) { content() }
    }
}
