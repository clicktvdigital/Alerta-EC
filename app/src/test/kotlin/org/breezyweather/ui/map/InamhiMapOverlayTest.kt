package org.breezyweather.ui.map

import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.Runs
import io.mockk.verify
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.Layer
import org.maplibre.android.style.sources.Source

class InamhiMapOverlayTest {
    @Test
    fun retriesRemovalOfPreviousOverlayAfterTransientStyleFailure() {
        val style = mockk<Style>(relaxed = true)
        val renderedLayer = mockk<Layer>(relaxed = true)
        val source = mockk<Source>(relaxed = true)
        every { style.getLayer("waterway_line_label") } returns null
        every { style.getLayer(match<String> { it.startsWith("alerta-ec-") }) } returns renderedLayer
        every { style.getSource<Source>(any()) } returns source
        every { style.addSource(any()) } just Runs
        every { style.addLayer(any()) } just Runs
        every { style.removeLayer(any<Layer>()) } returnsMany listOf(false, true)
        every { style.removeSource(any<Source>()) } returns true

        val overlay = InamhiMapOverlay(style)
        val firstTime = Instant.parse("2026-12-19T18:00:00Z")
        val replacementTime = firstTime.plusSeconds(3 * 3600L)

        overlay.apply(InamhiLayers.PRECIPITATION_3H, firstTime)
        assertThrows(IllegalStateException::class.java) {
            overlay.apply(InamhiLayers.PRECIPITATION_3H, replacementTime)
        }
        assertEquals(replacementTime, overlay.forecastTime(InamhiLayers.PRECIPITATION_3H))

        // Re-applying the active time must retry stale cleanup, not return early.
        overlay.apply(InamhiLayers.PRECIPITATION_3H, replacementTime)

        verify(exactly = 2) { style.removeLayer(any()) }
        verify(exactly = 1) { style.removeSource(any()) }
        assertEquals(replacementTime, overlay.forecastTime(InamhiLayers.PRECIPITATION_3H))
    }
}
