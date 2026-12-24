package com.fruvi.garden.core.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/**
 * Reads fruit names aloud with the device's own text-to-speech engine. Works offline with the
 * installed voices, needs no permission, and is simply unavailable when the device has no engine.
 */
class Speaker(context: Context) {
    var ready by mutableStateOf(false)
        private set
    private var tts: TextToSpeech? = null

    init {
        tts = runCatching {
            TextToSpeech(context.applicationContext) { status -> ready = status == TextToSpeech.SUCCESS }
        }.getOrNull()
    }

    fun speak(text: String, locale: Locale) {
        val engine = tts ?: return
        if (!ready) return
        val result = engine.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) return
        engine.setSpeechRate(0.85f)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "fruvi")
    }

    fun shutdown() {
        tts?.shutdown()
        tts = null
        ready = false
    }
}

@Composable
fun rememberSpeaker(): Speaker {
    val context = LocalContext.current
    val speaker = remember { Speaker(context) }
    DisposableEffect(speaker) { onDispose { speaker.shutdown() } }
    return speaker
}
