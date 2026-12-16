package org.breezyweather.alertaec.observation

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** Selección determinista de observaciones; no convierte datos faltantes en 0 mm. */
object AlertaEcStationSelector {
    enum class State { FRESH, STALE, DISCONNECTED, NO_DATA }

    data class Candidate(
        val id: String,
        val name: String,
        val latitude: Double,
        val longitude: Double,
        val distanceKm: Double,
        val precipitationMm: Double?,
        val observedAtMillis: Long?,
        val connected: Boolean = true,
        val type: String = "Pluviómetro",
        val altitudeMeters: Double? = null,
    )

    data class Ranked(
        val candidate: Candidate,
        val state: State,
    )

    fun rank(
        candidates: List<Candidate>,
        nowMillis: Long,
        maxAgeMillis: Long = 2 * 60 * 60 * 1000L,
        limit: Int = 3,
    ): List<Ranked> = candidates
        .mapNotNull { candidate ->
            val state = when {
                !candidate.connected -> State.DISCONNECTED
                candidate.observedAtMillis == null || candidate.precipitationMm == null -> State.NO_DATA
                nowMillis - candidate.observedAtMillis > maxAgeMillis -> State.STALE
                nowMillis < candidate.observedAtMillis -> State.STALE
                else -> State.FRESH
            }
            // Las estaciones sin medición reciente no se presentan como evidencia local.
            if (state == State.FRESH) Ranked(candidate, state) else null
        }
        .sortedWith(compareBy<Ranked> { it.candidate.distanceKm }
            .thenByDescending { it.candidate.observedAtMillis ?: Long.MIN_VALUE }
            .thenBy { it.candidate.altitudeMeters ?: Double.MAX_VALUE })
        .take(limit.coerceAtLeast(0))

    fun distanceKm(latitude1: Double, longitude1: Double, latitude2: Double, longitude2: Double): Double {
        val earthKm = 6371.0088
        val lat1 = Math.toRadians(latitude1)
        val lat2 = Math.toRadians(latitude2)
        val dLat = lat2 - lat1
        val dLon = Math.toRadians(longitude2 - longitude1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(lat1) * cos(lat2) * sin(dLon / 2) * sin(dLon / 2)
        return earthKm * 2 * atan2(sqrt(a), sqrt(1 - a))
    }
}
