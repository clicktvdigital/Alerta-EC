package org.breezyweather.ui.map

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class InamhiWmsTilesTest {
    @Test
    fun rejectsTransparentButAcceptsUniformRasterResponses() {
        assertFalse(InamhiWmsTiles.isMeteorologicalRaster(false, 10, 4))
        assertFalse(InamhiWmsTiles.isMeteorologicalRaster(true, 0, 4))
        assertTrue(InamhiWmsTiles.isMeteorologicalRaster(true, 256, 1))
    }

    @Test
    fun acceptsDecodedRasterWithSpatialColorVariation() {
        assertTrue(InamhiWmsTiles.isMeteorologicalRaster(true, 256, 2))
    }
}
