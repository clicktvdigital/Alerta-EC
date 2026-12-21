package org.breezyweather.ui.map

import java.time.Instant
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class InamhiLegendPresentationTest {
    private val now = Instant.parse("2026-12-21T12:00:00Z")

    @Test
    fun metadataChangesWithDateAndNeverDisplaysExpiredForecastAsCurrent() {
        val previous = InamhiLegendPresentation.source(true, now, now)
        val next = InamhiLegendPresentation.source(true, now.plusSeconds(3600), now)
        assertTrue(previous.contains("21/12/2026 07:00"))
        assertTrue(next.contains("21/12/2026 08:00"))
        assertFalse(InamhiLegendPresentation.source(true, now.minusSeconds(1), now).contains("fecha WMS"))
        assertTrue(InamhiLegendPresentation.source(false, null, now).contains("orientativo"))
    }

    @Test
    fun secondaryLayersChangeWithoutChangingPrimary() {
        val rain = InamhiLayers.PRECIPITATION_3H
        assertNull(InamhiLegendPresentation.otherLayers(listOf(rain)))
        assertEquals("También: Temperatura 3 h",
            InamhiLegendPresentation.otherLayers(listOf(rain, InamhiLayers.TEMPERATURE_3H)))
        assertEquals("También: Viento 3 h",
            InamhiLegendPresentation.otherLayers(listOf(rain, InamhiLayers.WIND_3H)))
    }
}
