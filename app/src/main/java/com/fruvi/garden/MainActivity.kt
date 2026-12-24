package com.fruvi.garden

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fruvi.garden.core.common.LocaleHelper
import com.fruvi.garden.core.datastore.AppSettings
import com.fruvi.garden.core.designsystem.FruviTheme
import com.fruvi.garden.core.designsystem.LocalAudio
import com.fruvi.garden.core.di.LocalAppContainer
import com.fruvi.garden.core.navigation.FruviNavHost

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as FruviApp).container
        setContent {
            val settings by container.settingsStore.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
            CompositionLocalProvider(
                LocalAppContainer provides container,
                LocalAudio provides container.audio,
            ) {
                FruviTheme(reducedMotion = settings.reducedMotion) {
                    FruviNavHost()
                }
            }
        }
    }
}
