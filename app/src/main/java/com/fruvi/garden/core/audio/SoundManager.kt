package com.fruvi.garden.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.SoundPool
import androidx.annotation.RawRes
import com.fruvi.garden.R
import com.fruvi.garden.core.datastore.AppSettings
import com.fruvi.garden.core.datastore.MusicTrack

enum class Sfx(@RawRes val res: Int) {
    SLICE(R.raw.sfx_slice), SPLASH(R.raw.sfx_splash), BUTTON(R.raw.sfx_button), ACHIEVEMENT(R.raw.sfx_achievement),
    GARDEN(R.raw.sfx_garden), BLENDER(R.raw.sfx_blender), CORRECT(R.raw.sfx_correct), WRONG(R.raw.sfx_wrong),
    MISS(R.raw.sfx_miss), COIN(R.raw.sfx_coin), COMBO(R.raw.sfx_combo), WATER(R.raw.sfx_water), HARVEST(R.raw.sfx_harvest),
}

/** Abstraction so features and tests can run without real audio hardware. */
interface AudioPlayer {
    fun play(sfx: Sfx)
    fun playNote(index: Int)
    fun applySettings(settings: AppSettings)
    fun onForeground()
    fun onBackground()
    fun release()
}

object SilentAudioPlayer : AudioPlayer {
    override fun play(sfx: Sfx) = Unit
    override fun playNote(index: Int) = Unit
    override fun applySettings(settings: AppSettings) = Unit
    override fun onForeground() = Unit
    override fun onBackground() = Unit
    override fun release() = Unit
}

/**
 * SoundPool for short effects and a looping MediaPlayer for music.
 * Music respects audio focus and pauses whenever the app goes to the background.
 */
class SoundManager(context: Context) : AudioPlayer {
    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()
    private val pool: SoundPool = SoundPool.Builder().setMaxStreams(8).setAudioAttributes(attributes).build()
    private val loaded = HashMap<Int, Boolean>()
    private val ids = HashMap<Sfx, Int>()
    private val noteIds = IntArray(NOTES.size)

    private var settings = AppSettings()
    private var player: MediaPlayer? = null
    private var playerTrack: MusicTrack? = null
    private var inForeground = false
    private var hasFocus = false
    private var lastPlay = HashMap<Sfx, Long>()

    private val focusRequest: AudioFocusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
        .setAudioAttributes(attributes)
        .setOnAudioFocusChangeListener { change ->
            when (change) {
                AudioManager.AUDIOFOCUS_LOSS, AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                    hasFocus = change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK
                    if (!hasFocus) player?.takeIf { it.isPlaying }?.pause()
                }
                AudioManager.AUDIOFOCUS_GAIN -> {
                    hasFocus = true
                    refreshMusic()
                }
            }
        }
        .build()

    init {
        pool.setOnLoadCompleteListener { _, sampleId, status -> loaded[sampleId] = status == 0 }
        Sfx.entries.forEach { ids[it] = pool.load(appContext, it.res, 1) }
        NOTES.forEachIndexed { i, res -> noteIds[i] = pool.load(appContext, res, 1) }
    }

    override fun play(sfx: Sfx) {
        val volume = settings.effectiveSfxVolume
        if (volume <= 0f || !inForeground) return
        val now = System.nanoTime()
        // Throttle identical effects (e.g. rapid multi-slices) to avoid harsh stacking.
        if (now - (lastPlay[sfx] ?: 0L) < 40_000_000L) return
        lastPlay[sfx] = now
        val id = ids[sfx] ?: return
        if (loaded[id] == true) pool.play(id, volume, volume, 1, 0, 1f)
    }

    override fun playNote(index: Int) {
        val volume = settings.effectiveSfxVolume
        if (volume <= 0f) return
        val id = noteIds.getOrNull(index) ?: return
        if (loaded[id] == true) pool.play(id, volume, volume, 1, 0, 1f)
    }

    override fun applySettings(settings: AppSettings) {
        this.settings = settings
        refreshMusic()
    }

    override fun onForeground() {
        inForeground = true
        refreshMusic()
    }

    override fun onBackground() {
        inForeground = false
        player?.takeIf { it.isPlaying }?.pause()
        if (hasFocus) {
            audioManager.abandonAudioFocusRequest(focusRequest)
            hasFocus = false
        }
    }

    private fun refreshMusic() {
        val volume = settings.effectiveMusicVolume
        if (!inForeground || volume <= 0f) {
            player?.takeIf { it.isPlaying }?.pause()
            return
        }
        if (!hasFocus) {
            hasFocus = audioManager.requestAudioFocus(focusRequest) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            if (!hasFocus) return
        }
        val track = settings.musicTrack
        if (player == null || playerTrack != track) {
            player?.release()
            val res = if (track == MusicTrack.PLAYFUL) R.raw.music_playful else R.raw.music_garden
            player = runCatching { MediaPlayer.create(appContext, res) }.getOrNull()?.apply { isLooping = true }
            playerTrack = track
        }
        player?.let {
            it.setVolume(volume, volume)
            if (!it.isPlaying) runCatching { it.start() }
        }
    }

    override fun release() {
        player?.release()
        player = null
        pool.release()
    }

    companion object {
        val NOTES = intArrayOf(
            R.raw.note_0, R.raw.note_1, R.raw.note_2, R.raw.note_3,
            R.raw.note_4, R.raw.note_5, R.raw.note_6, R.raw.note_7,
        )
    }
}
