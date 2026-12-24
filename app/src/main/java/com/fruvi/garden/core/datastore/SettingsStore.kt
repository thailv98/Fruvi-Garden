package com.fruvi.garden.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

enum class MusicTrack { GARDEN, PLAYFUL, OFF }

data class AppSettings(
    val musicVolume: Float = 0.6f,
    val sfxVolume: Float = 0.8f,
    val muted: Boolean = false,
    val reducedMotion: Boolean = false,
    val hazardsEnabled: Boolean = true,
    val twoPlayerEnabled: Boolean = true,
    val musicTrack: MusicTrack = MusicTrack.GARDEN,
    val onboardingDone: Boolean = false,
) {
    val effectiveMusicVolume: Float get() = if (muted || musicTrack == MusicTrack.OFF) 0f else musicVolume
    val effectiveSfxVolume: Float get() = if (muted) 0f else sfxVolume
}

/** Preferences persisted with Jetpack DataStore. Corrupted files fall back to safe defaults. */
class SettingsStore(private val dataStore: DataStore<Preferences>) {

    val settings: Flow<AppSettings> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { p ->
            AppSettings(
                musicVolume = (p[MUSIC_VOLUME] ?: 0.6f).coerceIn(0f, 1f),
                sfxVolume = (p[SFX_VOLUME] ?: 0.8f).coerceIn(0f, 1f),
                muted = p[MUTED] ?: false,
                reducedMotion = p[REDUCED_MOTION] ?: false,
                hazardsEnabled = p[HAZARDS] ?: true,
                twoPlayerEnabled = p[TWO_PLAYER] ?: true,
                musicTrack = p[TRACK]?.let { runCatching { MusicTrack.valueOf(it) }.getOrNull() } ?: MusicTrack.GARDEN,
                onboardingDone = p[ONBOARDING] ?: false,
            )
        }

    suspend fun current(): AppSettings = settings.first()

    suspend fun setMusicVolume(v: Float) = dataStore.edit { it[MUSIC_VOLUME] = v.coerceIn(0f, 1f) }
    suspend fun setSfxVolume(v: Float) = dataStore.edit { it[SFX_VOLUME] = v.coerceIn(0f, 1f) }
    suspend fun setMuted(v: Boolean) = dataStore.edit { it[MUTED] = v }
    suspend fun setReducedMotion(v: Boolean) = dataStore.edit { it[REDUCED_MOTION] = v }
    suspend fun setHazards(v: Boolean) = dataStore.edit { it[HAZARDS] = v }
    suspend fun setTwoPlayer(v: Boolean) = dataStore.edit { it[TWO_PLAYER] = v }
    suspend fun setMusicTrack(v: MusicTrack) = dataStore.edit { it[TRACK] = v.name }
    suspend fun setOnboardingDone(v: Boolean) = dataStore.edit { it[ONBOARDING] = v }
    suspend fun reset() = dataStore.edit { it.clear() }

    companion object {
        private val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        private val SFX_VOLUME = floatPreferencesKey("sfx_volume")
        private val MUTED = booleanPreferencesKey("muted")
        private val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        private val HAZARDS = booleanPreferencesKey("hazards")
        private val TWO_PLAYER = booleanPreferencesKey("two_player")
        private val TRACK = stringPreferencesKey("music_track")
        private val ONBOARDING = booleanPreferencesKey("onboarding_done")

        fun create(context: Context, scope: CoroutineScope, fileName: String = "fruvi_settings"): SettingsStore =
            SettingsStore(
                PreferenceDataStoreFactory.create(
                    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
                    scope = scope,
                    produceFile = { context.applicationContext.preferencesDataStoreFile(fileName) },
                ),
            )
    }
}
