package org.breezyweather.alertaec.observation

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/** Reject invalid values instead of interpreting an unavailable observation as dry weather. */
internal object QuitoRainReadingPolicy {
    private const val CACHE_MS = 10 * 60 * 1000L

    fun isUsable(retrievedAtMillis: Long, mm: Double, nowMillis: Long): Boolean =
        retrievedAtMillis > 0L && retrievedAtMillis <= nowMillis &&
            nowMillis - retrievedAtMillis < CACHE_MS && mm.isFinite() && mm >= 0.0

    /** The single-station response contains exactly one accumulation, as a number or string. */
    fun parseAccumulation(body: String): Double? = runCatching {
        val root = Json.parseToJsonElement(body) as? JsonObject ?: return@runCatching null
        val values = root["valor"] as? JsonArray ?: return@runCatching null
        val value = values.singleOrNull() as? JsonPrimitive ?: return@runCatching null
        value.content.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 }
    }.getOrNull()
}
