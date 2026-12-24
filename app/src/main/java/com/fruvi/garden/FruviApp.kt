package com.fruvi.garden

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.fruvi.garden.core.di.AppContainer
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

class FruviApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = containerFactory?.invoke(this) ?: AppContainer.create(this)
        container.appScope.launch { container.progress.ensureInitialized() }
        // Music and effects follow the whole-app lifecycle so audio stops in the background.
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) = container.audio.onForeground()
            override fun onStop(owner: LifecycleOwner) = container.audio.onBackground()
        })
        container.appScope.launch {
            container.settingsStore.settings.distinctUntilChanged().collect { settings ->
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { container.audio.applySettings(settings) }
            }
        }
    }

    companion object {
        /** Test hook: lets instrumentation/Robolectric tests supply their own container. */
        @Volatile var containerFactory: ((Application) -> AppContainer)? = null
    }
}
