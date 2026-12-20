package app.photidy.core.platform

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Distinct, noticeable haptic waveforms for swipe gestures. Callers check the user's haptics
 * setting first; this object only talks to the system vibrator and stays silent on devices
 * without one. Waveforms use API 29 amplitude control, which is the app's minimum SDK.
 */
object PhotidyHaptics {

    /** Light tick when the drag crosses the commit threshold. */
    fun threshold(context: Context) {
        vibrate(context, longArrayOf(0L, 16L), intArrayOf(0, 150))
    }

    /** One positive pulse for keep, favorite, album and undo. */
    fun confirm(context: Context) {
        vibrate(context, longArrayOf(0L, 18L), intArrayOf(0, 200))
    }

    /** One deeper thud for adding a photo to the delete list. */
    fun delete(context: Context) {
        vibrate(context, longArrayOf(0L, 30L), intArrayOf(0, 255))
    }

    /** Soft settle pulse when a drag snaps back without committing. */
    fun settle(context: Context) {
        vibrate(context, longArrayOf(0L, 12L), intArrayOf(0, 90))
    }

    /** Very light tick when the timeline scrubber crosses a month. */
    fun tick(context: Context) {
        vibrate(context, longArrayOf(0L, 8L), intArrayOf(0, 70))
    }

    private fun vibrate(context: Context, timings: LongArray, amplitudes: IntArray) {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator == null || !vibrator.hasVibrator()) return
        runCatching {
            vibrator.vibrate(
                VibrationEffect.createWaveform(timings, amplitudes, -1),
            )
        }
    }
}
