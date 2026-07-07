package com.tinytots.study3d.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/** Thin, kid-friendly wrapper around the on-device Android TextToSpeech engine. */
class TtsManager(context: Context) {

    private var ready = false
    private val tts: TextToSpeech = TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
            ready = true
        }
    }

    init {
        tts.language = Locale.US
        tts.setSpeechRate(0.85f)
        tts.setPitch(1.15f)
    }

    fun speak(text: String) {
        if (!ready) return
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "tinytots_utterance")
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }
}

/** Creates a [TtsManager] scoped to the composition and shuts it down when it leaves. */
@Composable
fun rememberTtsManager(): TtsManager {
    val context = LocalContext.current
    val manager = remember { TtsManager(context) }
    DisposableEffect(Unit) {
        onDispose { manager.shutdown() }
    }
    return manager
}
