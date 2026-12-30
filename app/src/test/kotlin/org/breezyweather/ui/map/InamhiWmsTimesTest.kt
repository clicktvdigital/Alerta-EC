package org.breezyweather.ui.map

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant

class InamhiWmsTimesTest {
    private val now = Instant.parse("2026-10-18T12:00:00Z")

    @Test
    fun selectsNearestUpcomingForecast() {
        val times = listOf(now.plusSeconds(7200), now.plusSeconds(1800), now.plusSeconds(3600))
        assertEquals(now.plusSeconds(1800), InamhiWmsTimes.selectUpcoming(times, now))
    }

    @Test
    fun rejectsExpiredForecasts() {
        assertNull(InamhiWmsTimes.selectUpcoming(listOf(now.minusSeconds(60)), now))
    }

    @Test
    fun rejectsForecastsBeyondSixHours() {
        assertNull(InamhiWmsTimes.selectUpcoming(listOf(now.plusSeconds(21601)), now))
    }

    @Test
    fun selectsForecastAtCurrentTime() {
        val times = listOf(now.minusSeconds(3600), now, now.plusSeconds(3600))
        assertEquals(now, InamhiWmsTimes.selectUpcoming(times, now))
    }

    @Test
    fun acceptsForecastAtSixHourBoundary() {
        assertEquals(
            now.plusSeconds(21600),
            InamhiWmsTimes.selectUpcoming(listOf(now.plusSeconds(21600)), now)
        )
    }

    @Test
    fun supportsDailyForecastWindow() {
        val tomorrow = now.plusSeconds(23 * 3600L)
        assertEquals(
            tomorrow,
            InamhiWmsTimes.selectUpcoming(listOf(tomorrow), now, horizonHours = 24)
        )
    }

    @Test
    fun rejectsForecastBeyondConfiguredWindow() {
        val tooLate = now.plusSeconds(25 * 3600L)
        assertNull(
            InamhiWmsTimes.selectUpcoming(listOf(tooLate), now, horizonHours = 24)
        )
    }

    @Test
    fun rejectsInvalidHorizon() {
        org.junit.jupiter.api.Assertions.assertThrows(
            IllegalArgumentException::class.java
        ) {
            InamhiWmsTimes.selectUpcoming(emptyList(), now, horizonHours = 0)
        }
    }

    @Test
    fun usesCorrectHorizonForEachLayer() {
        assertEquals(
            6L,
            InamhiWmsTimes.horizonHoursFor(InamhiLayers.PRECIPITATION_3H)
        )
        assertEquals(
            24L,
            InamhiWmsTimes.horizonHoursFor(InamhiLayers.PRECIPITATION_24H)
        )
        assertEquals(
            6L,
            InamhiWmsTimes.horizonHoursFor(InamhiLayers.TEMPERATURE_3H)
        )
    }

    @Test
    fun handlesEmptyAvailability() {
        assertNull(InamhiWmsTimes.selectUpcoming(emptyList(), now))
    }
    @Test
    fun expandsOnlyAdvertisedFixedIntervalSteps() {
        assertEquals(listOf(now, now.plusSeconds(10800), now.plusSeconds(21600)),
            InamhiWmsTimes.parseDimension("$now/${now.plusSeconds(25000)}/PT3H"))
    }

    @Test
    fun sortsAndDeduplicatesExplicitDatesWithOffsets() {
        assertEquals(listOf(now, now.plusSeconds(3600)), InamhiWmsTimes.parseDimension(
            "2026-10-18T08:00:00-05:00, $now, 2026-10-18T07:00:00-05:00"
        ))
    }

    @Test
    fun rejectsInvalidOrUnboundedIntervalsInsteadOfInventingTimes() {
        listOf(
            "$now/${now.plusSeconds(3600)}/PT0S",
            "$now/${now.plusSeconds(3600)}/PT-1S",
            "$now/${now.minusSeconds(1)}/PT1H",
            "$now/${now.plusSeconds(3600)}/P1M",
            "$now/${now.plusSeconds(10000)}/PT1S",
            "current", "not-a-date", "$now/invalid"
        ).forEach { value ->
            org.junit.jupiter.api.Assertions.assertThrows(RuntimeException::class.java) {
                InamhiWmsTimes.parseDimension(value)
            }
        }
    }

    @Test
    fun revalidatesDateAfterSlowNetworkResponse() {
        assertNull(InamhiWmsTimes.selectUpcoming(listOf(now), now.plusSeconds(1)))
    }

    @Test
    fun selectsStableAnimationIndexWithoutCountingDuplicatesOrExpiredDates() {
        val next = now.plusSeconds(3600)
        val times = listOf(now.minusSeconds(1), next, now, next, now.plusSeconds(49 * 3600L))
        val layer = InamhiLayers.PRECIPITATION_3H
        assertEquals(now, InamhiWmsTimes.selectFrame(layer, times, now, 0))
        assertEquals(next, InamhiWmsTimes.selectFrame(layer, times, now, 1))
        assertEquals(now, InamhiWmsTimes.selectFrame(layer, times, now, 2))
        assertNull(InamhiWmsTimes.selectFrame(layer, emptyList(), now, 1))
    }

    @Test
    fun animationDoesNotSelectFramesOutsideTheLayerHorizon() {
        val layer = InamhiLayers.HUMIDITY_1H
        val withinHorizon = now.plusSeconds(2 * 3600L)
        val outsideHorizon = now.plusSeconds(3 * 3600L)
        val times = listOf(now, now.plusSeconds(3600L), outsideHorizon)

        assertEquals(now, InamhiWmsTimes.selectFrame(layer, times, now, 2))
        assertTrue(
            InamhiWmsTimes.selectFrame(layer, times, now, 1)!! <= withinHorizon
        )
    }

    @Test
    fun slowProbeCannotApplyExpiredDateOrTransferEvidenceToAnotherDate() {
        val layer = InamhiLayers.PRECIPITATION_3H
        val next = now.plusSeconds(3600)
        val resolved = InamhiWmsTimes.resolveAfterProbe(layer, listOf(now, next), now, now.plusSeconds(1), 0, true)
        assertEquals(next, resolved.forecastTime)
        assertEquals(InamhiLayerStatus.Phase.REQUESTED, resolved.phase)
        val unavailable = InamhiWmsTimes.resolveAfterProbe(layer, listOf(now), now, now.plusSeconds(1), 0, true)
        assertNull(unavailable.forecastTime)
        assertEquals(InamhiLayerStatus.Phase.NO_DATA, unavailable.phase)
    }

    @Test
    fun evidenceForCurrentDateNeverClaimsRendering() {
        val layer = InamhiLayers.PRECIPITATION_3H
        val same = InamhiWmsTimes.resolveAfterProbe(layer, listOf(now), now, now, 0, true)
        assertEquals(now, same.forecastTime)
        assertEquals(InamhiLayerStatus.Phase.DATA_RECEIVED, same.phase)
        val unconfirmed = InamhiWmsTimes.resolveAfterProbe(layer, listOf(now), now, now, 0, false)
        assertEquals(InamhiLayerStatus.Phase.REQUESTED, unconfirmed.phase)
    }

    @Test
    fun emptyDimensionHasNoInventedCurrentTime() {
        assertEquals(emptyList<Instant>(), InamhiWmsTimes.parseDimension("  "))
    }
}
