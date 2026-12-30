package org.breezyweather.background.updater

/**
 * Converts WorkManager progress into a value that is safe to expose as a
 * percentage in the update dialog. Missing, negative, or overflowing values
 * mean that the worker has not published a trustworthy percentage yet.
 */
internal object OtaProgressPolicy {
    fun displayPercentage(raw: Int): Int? = raw.takeIf { it in 0..100 }
}
