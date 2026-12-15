/* Lightweight diagnostics for Android TV focus and scrolling. */
package org.breezyweather.ui.common.widgets

import android.os.SystemClock
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.os.Trace
import org.breezyweather.BuildConfig

internal object TvFocusDiagnostics {
    private const val TAG = "AlertaEcFocus"
    private const val EVENT_SAMPLE = 20
    private var keyEvents = 0
    private var lastKeyAt = 0L

    fun key(event: KeyEvent, handled: Boolean, focused: View?) {
        if (!BuildConfig.DEBUG || event.action != KeyEvent.ACTION_DOWN) return
        keyEvents++
        val now = SystemClock.uptimeMillis()
        val previous = lastKeyAt
        lastKeyAt = now
        val gap = if (previous == 0L) 0L else now - previous
        if (!handled || gap > 120L || keyEvents % EVENT_SAMPLE == 0) {
            Log.d(
                TAG,
                "dpad key=${KeyEvent.keyCodeToString(event.keyCode)} " +
                    "handled=$handled focused=${focused?.javaClass?.simpleName} " +
                    "event=$keyEvents gapMs=$gap",
            )
        }
    }

    fun focus(owner: String, view: View?, focused: Boolean) {
        if (!BuildConfig.DEBUG) return
        Log.d(TAG, "focus owner=$owner focused=$focused view=${view?.javaClass?.simpleName}")
    }

    fun scroll(owner: String, delta: Int) {
        if (!BuildConfig.DEBUG) return
        Log.d(TAG, "scroll owner=$owner delta=$delta")
    }

    inline fun <T> trace(name: String, block: () -> T): T {
        if (!BuildConfig.DEBUG) return block()
        Trace.beginSection(name)
        return try {
            block()
        } finally {
            Trace.endSection()
        }
    }
}
