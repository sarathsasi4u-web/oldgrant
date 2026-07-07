package com.tinytots.study3d.audio

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember

/**
 * Short generated chime feedback (no audio asset files needed) played on
 * correct taps and gentle "try again" nudges.
 */
class FeedbackSounds {

    private val toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 85)

    fun playSuccess() {
        toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP2, 90)
    }

    fun playTryAgain() {
        toneGenerator.startTone(ToneGenerator.TONE_PROP_NACK, 120)
    }

    fun playTap() {
        toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 60)
    }

    fun release() {
        toneGenerator.release()
    }
}

@Composable
fun rememberFeedbackSounds(): FeedbackSounds {
    val sounds = remember { FeedbackSounds() }
    DisposableEffect(Unit) {
        onDispose { sounds.release() }
    }
    return sounds
}
