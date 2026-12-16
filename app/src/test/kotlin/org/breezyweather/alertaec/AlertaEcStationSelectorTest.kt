package org.breezyweather.alertaec

import org.breezyweather.alertaec.observation.AlertaEcStationSelector
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class AlertaEcStationSelectorTest {
    private val now = 1_700_000_000_000L

    @Test
    fun selectsThreeFreshStationsByDistance() {
        val result = AlertaEcStationSelector.rank(
            listOf(
                candidate("far", 4.0, 2.0),
                candidate("near", 1.0, 1.0),
                candidate("middle", 2.0, 1.5),
                candidate("fourth", 3.0, 1.7),
            ), now,
        )
        assertEquals(listOf("near", "middle", "fourth"), result.map { it.candidate.id })
    }

    @Test
    fun excludesStaleDisconnectedAndMissingMeasurements() {
        val result = AlertaEcStationSelector.rank(
            listOf(
                candidate("fresh", 1.0, 1.0),
                candidate("stale", 0.5, 1.0, observedAt = now - 3 * 60 * 60 * 1000L),
                candidate("offline", 0.2, null, connected = false),
                candidate("missing", 0.3, null),
            ), now,
        )
        assertEquals(listOf("fresh"), result.map { it.candidate.id })
        assertTrue(result.all { it.candidate.precipitationMm != null })
    }

    @Test
    fun computesDistanceUsingEarthCoordinates() {
        val distance = AlertaEcStationSelector.distanceKm(-0.1807, -78.4678, -0.1800, -78.4678)
        assertTrue(distance in 0.07..0.09)
    }

    private fun candidate(
        id: String,
        distance: Double,
        precipitation: Double?,
        observedAt: Long = now,
        connected: Boolean = true,
    ) = AlertaEcStationSelector.Candidate(
        id = id,
        name = id,
        latitude = -0.18,
        longitude = -78.47,
        distanceKm = distance,
        precipitationMm = precipitation,
        observedAtMillis = observedAt,
        connected = connected,
    )
}
