package org.breezyweather.ui.map

import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class InamhiMapOverlayTest {
    private val rain = InamhiLayers.PRECIPITATION_3H
    private val temperature = InamhiLayers.TEMPERATURE_3H
    private val firstTime = Instant.parse("2026-12-19T18:00:00Z")
    private val replacementTime = firstTime.plusSeconds(3 * 3600L)

    private data class Addition(val layer: String, val source: String)

    // Model what the adapter owns, not MapLibre's native constructors.
    private class FakeStyle : InamhiOverlayStyle {
        val additions = mutableListOf<Addition>()
        val layers = mutableSetOf<String>()
        val sources = mutableSetOf<String>()
        val layerRemovalAttempts = mutableListOf<String>()
        val sourceRemovalAttempts = mutableListOf<String>()
        var failNextLayerRemoval = false
        var failNextSourceRemoval = false
        var failNextLayerAddition = false

        override fun add(layerId: String, sourceId: String, weatherLayer: String, time: Instant) {
            additions.add(Addition(layerId, sourceId))
            check(sources.add(sourceId))
            if (failNextLayerAddition) {
                failNextLayerAddition = false
                error("Layer creation failed after adding source")
            }
            check(layers.add(layerId))
        }

        override fun removeLayerIfPresent(layerId: String): Boolean {
            if (layerId !in layers) return true
            layerRemovalAttempts.add(layerId)
            if (failNextLayerRemoval) {
                failNextLayerRemoval = false
                return false
            }
            return layers.remove(layerId)
        }

        override fun removeSourceIfPresent(sourceId: String): Boolean {
            if (sourceId !in sources) return true
            sourceRemovalAttempts.add(sourceId)
            if (failNextSourceRemoval) {
                failNextSourceRemoval = false
                return false
            }
            return sources.remove(sourceId)
        }
    }

    @Test
    fun retriesRemovalOfPreviousOverlayAfterTransientStyleFailure() {
        val style = FakeStyle()
        val overlay = InamhiMapOverlay(style)
        overlay.apply(rain, firstTime)
        val old = style.additions.single()
        style.failNextLayerRemoval = true

        assertThrows(IllegalStateException::class.java) { overlay.apply(rain, replacementTime) }
        val replacement = style.additions.last()
        assertEquals(replacementTime, overlay.forecastTime(rain))
        assertEquals(setOf(old.layer, replacement.layer), style.layers)
        assertEquals(emptyList<String>(), style.sourceRemovalAttempts)

        overlay.apply(rain, replacementTime)

        assertEquals(2, style.additions.size)
        assertEquals(listOf(old.layer, old.layer), style.layerRemovalAttempts)
        assertEquals(listOf(old.source), style.sourceRemovalAttempts)
        assertEquals(setOf(replacement.layer), style.layers)
        assertEquals(setOf(replacement.source), style.sources)
        assertEquals(replacementTime, overlay.forecastTime(rain))
    }

    @Test
    fun retriesSourceCleanupAfterLayerWasAlreadyRemoved() {
        val style = FakeStyle()
        val overlay = InamhiMapOverlay(style)
        overlay.apply(rain, firstTime)
        val old = style.additions.single()
        style.failNextSourceRemoval = true

        assertThrows(IllegalStateException::class.java) { overlay.apply(rain, replacementTime) }
        val replacement = style.additions.last()
        assertEquals(setOf(replacement.layer), style.layers)
        assertEquals(setOf(old.source, replacement.source), style.sources)

        overlay.apply(rain, replacementTime)

        assertEquals(2, style.additions.size)
        assertEquals(listOf(old.layer), style.layerRemovalAttempts)
        assertEquals(listOf(old.source, old.source), style.sourceRemovalAttempts)
        assertEquals(setOf(replacement.layer), style.layers)
        assertEquals(setOf(replacement.source), style.sources)
        assertEquals(replacementTime, overlay.forecastTime(rain))
    }

    @Test
    fun failedReplacementCleansPartialSourceAndPreservesActiveOverlay() {
        val style = FakeStyle()
        val overlay = InamhiMapOverlay(style)
        overlay.apply(rain, firstTime)
        val old = style.additions.single()
        style.failNextLayerAddition = true

        assertThrows(IllegalStateException::class.java) { overlay.apply(rain, replacementTime) }

        val failed = style.additions.last()
        assertEquals(firstTime, overlay.forecastTime(rain))
        assertEquals(setOf(old.layer), style.layers)
        assertEquals(setOf(old.source), style.sources)
        assertEquals(listOf(failed.source), style.sourceRemovalAttempts)

        overlay.apply(rain, replacementTime)
        val replacement = style.additions.last()
        assertEquals(setOf(replacement.layer), style.layers)
        assertEquals(setOf(replacement.source), style.sources)
        assertEquals(replacementTime, overlay.forecastTime(rain))
    }

    @Test
    fun clearAndExpiryOnlyRemoveTheSelectedWeatherLayer() {
        val style = FakeStyle()
        val overlay = InamhiMapOverlay(style)
        overlay.apply(rain, firstTime)
        val rainEntry = style.additions.last()
        overlay.apply(temperature, firstTime)
        val temperatureEntry = style.additions.last()

        overlay.discardExpired(rain, firstTime)
        assertEquals(firstTime, overlay.forecastTime(rain))
        assertEquals(setOf(rainEntry.layer, temperatureEntry.layer), style.layers)

        overlay.discardExpired(rain, firstTime.plusSeconds(1))
        assertNull(overlay.forecastTime(rain))
        assertEquals(firstTime, overlay.forecastTime(temperature))
        assertEquals(setOf(temperatureEntry.layer), style.layers)
        assertEquals(setOf(temperatureEntry.source), style.sources)

        overlay.apply(temperature, null)
        assertNull(overlay.forecastTime(temperature))
        assertEquals(emptySet<String>(), style.layers)
        assertEquals(emptySet<String>(), style.sources)
    }
}
