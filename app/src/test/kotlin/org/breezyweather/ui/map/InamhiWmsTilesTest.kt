package org.breezyweather.ui.map

import java.io.ByteArrayInputStream
import kotlinx.coroutines.CancellationException
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class InamhiWmsTilesTest {
    @Test
    fun checksCancellationBetweenReads() {
        var checks = 0
        assertThrows(CancellationException::class.java) {
            InamhiWmsTiles.readBounded(ByteArrayInputStream(ByteArray(16_384))) {
                if (++checks == 2) throw CancellationException("WMS request invalidated")
            }
        }
    }

    @Test
    fun acceptsOnlyExpectedWmsTileDimensions() {
        assertTrue(InamhiWmsTiles.hasExpectedTileDimensions(256, 256))
        assertFalse(InamhiWmsTiles.hasExpectedTileDimensions(0, 0))
        assertFalse(InamhiWmsTiles.hasExpectedTileDimensions(512, 256))
        assertFalse(InamhiWmsTiles.hasExpectedTileDimensions(100_000, 100_000))
    }

    @Test
    fun rejectsUndecodedAndTransparentRasters() {
        assertFalse(InamhiWmsTiles.isMeteorologicalRaster(false, 10, 4))
        assertFalse(InamhiWmsTiles.isMeteorologicalRaster(true, 0, 4))
    }

    @Test
    fun rejectsUniformRasterBecauseItDoesNotProveSpatialWeatherData() {
        assertFalse(InamhiWmsTiles.isMeteorologicalRaster(true, 256, 1))
    }

    @Test
    fun acceptsDecodedRasterWithOpaqueSpatialColorVariation() {
        assertTrue(InamhiWmsTiles.isMeteorologicalRaster(true, 256, 2))
        assertTrue(InamhiWmsTiles.isMeteorologicalRaster(true, 256, 12))
    }
}
