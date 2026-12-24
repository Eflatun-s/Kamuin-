package com.example.audio

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class SoundFeedback(context: Context) {
    private val appContext = context.applicationContext
    private var toneGenerator: ToneGenerator? = runCatching {
        ToneGenerator(AudioManager.STREAM_MUSIC, 42)
    }.getOrNull()

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    var soundEnabled: Boolean = true
    var hapticsEnabled: Boolean = true

    fun playCoin() {
        if (!soundEnabled) return
        runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 40) }
    }

    fun playJump() {
        if (!soundEnabled) return
        runCatching { toneGenerator?.startTone(ToneGenerator.TONE_SUP_PIP, 55) }
        vibrate(18)
    }

    fun playRoll() {
        if (!soundEnabled) return
        runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 45) }
        vibrate(14)
    }

    fun playLaneSwitch() {
        if (hapticsEnabled) vibrate(10)
    }

    fun playPowerUp() {
        if (soundEnabled) {
            runCatching { toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 110) }
        }
        vibrate(35)
    }

    fun playShieldBreak() {
        if (soundEnabled) {
            runCatching { toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ABBR_INTERCEPT, 140) }
        }
        vibrate(60)
    }

    fun playCrash() {
        if (soundEnabled) {
            runCatching { toneGenerator?.startTone(ToneGenerator.TONE_SUP_ERROR, 260) }
        }
        vibrate(140)
    }

    fun playPurchase() {
        if (soundEnabled) {
            runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 120) }
        }
        vibrate(28)
    }

    private fun vibrate(ms: Long) {
        if (!hapticsEnabled) return
        runCatching {
            val v = vibrator ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(ms)
            }
        }
    }

    fun release() {
        runCatching { toneGenerator?.release() }
        toneGenerator = null
    }
}
