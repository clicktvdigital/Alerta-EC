package org.breezyweather.ui.map

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class InamhiLegendTest {
    @Test
    fun legendModelKeepsOfficialEntries() {
        val legend = InamhiLegend.Legend(
            title = "Precipitación 3 h",
            unit = "mm",
            entries = listOf(
                InamhiLegend.Entry("5", 0xFFFFFF73.toInt()),
                InamhiLegend.Entry("40", 0xFF216E9E.toInt()),
            ),
        )

        assertEquals("Precipitación 3 h", legend.title)
        assertEquals("mm", legend.unit)
        assertEquals(listOf("5", "40"), legend.entries.map { it.value })
        assertEquals(0xFF216E9E.toInt(), legend.entries.last().color)
    }

    @Test
    fun unitsPerLayer() {
        assertEquals("mm", InamhiLegend.unit(InamhiLayers.PRECIPITATION_3H))
        assertEquals("°C", InamhiLegend.unit(InamhiLayers.TEMPERATURE_3H))
        assertEquals("km/h", InamhiLegend.unit(InamhiLayers.WIND_3H))
        assertEquals("%", InamhiLegend.unit(InamhiLayers.HUMIDITY_1H))
    }
}
