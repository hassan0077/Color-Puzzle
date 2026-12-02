package com.mubeendeveloper.puzzlegame.game

import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Built-in sound effect generator using ToneGenerator for snappy audio feedback.
 */
class SoundManager {

    private var toneGenerator: ToneGenerator? = null

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 70)
        } catch (e: Exception) {
            toneGenerator = null
        }
    }

    fun playTapSound() {
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 30)
    }

    fun playDeleteSound() {
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 40)
    }

    fun playSubmitSound() {
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 60)
    }

    fun playWinSound() {
        CoroutineScope(Dispatchers.Default).launch {
            toneGenerator?.startTone(ToneGenerator.TONE_DTMF_8, 100)
            delay(120)
            toneGenerator?.startTone(ToneGenerator.TONE_DTMF_0, 100)
            delay(120)
            toneGenerator?.startTone(ToneGenerator.TONE_SUP_CONFIRM, 250)
        }
    }

    fun playLoseSound() {
        CoroutineScope(Dispatchers.Default).launch {
            toneGenerator?.startTone(ToneGenerator.TONE_SUP_ERROR, 350)
        }
    }

    fun release() {
        toneGenerator?.release()
        toneGenerator = null
    }
}
