package com.heavyandbrief.app.audio

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Provides subtle gym-friendly audio chimes via ToneGenerator and tactile vibration cues
 * at countdown warning marks (3-2-1s) and rest/drill completion.
 */
@Singleton
class WorkoutCuePlayer @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var toneGenerator: ToneGenerator? = null

    private fun getToneGenerator(): ToneGenerator? {
        return try {
            toneGenerator ?: ToneGenerator(AudioManager.STREAM_MUSIC, 75).also {
                toneGenerator = it
            }
        } catch (_: Throwable) {
            null
        }
    }

    private fun getVibrator(): Vibrator? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (_: Throwable) {
            null
        }
    }

    fun playWarningTick(enabled: Boolean) {
        if (!enabled) return
        try {
            getToneGenerator()?.startTone(ToneGenerator.TONE_PROP_BEEP, 110)
            vibrate(45L, 120)
        } catch (_: Throwable) {
            // Gracefully ignore on devices without audio/vibrator hardware
        }
    }

    fun playCompletionChime(enabled: Boolean) {
        if (!enabled) return
        try {
            getToneGenerator()?.startTone(ToneGenerator.TONE_PROP_ACK, 340)
            vibratePattern(longArrayOf(0, 120, 90, 180))
        } catch (_: Throwable) {
            // Gracefully ignore
        }
    }

    fun playSetLoggedHaptic(enabled: Boolean) {
        if (!enabled) return
        try {
            vibrate(60L, 160)
        } catch (_: Throwable) {
            // Gracefully ignore
        }
    }

    private fun vibrate(durationMs: Long, amplitude: Int) {
        val vibrator = getVibrator() ?: return
        if (!vibrator.hasVibrator()) return
        vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
    }

    private fun vibratePattern(timings: LongArray) {
        val vibrator = getVibrator() ?: return
        if (!vibrator.hasVibrator()) return
        vibrator.vibrate(VibrationEffect.createWaveform(timings, -1))
    }

    fun release() {
        try {
            toneGenerator?.release()
        } catch (_: Throwable) {
        } finally {
            toneGenerator = null
        }
    }
}
