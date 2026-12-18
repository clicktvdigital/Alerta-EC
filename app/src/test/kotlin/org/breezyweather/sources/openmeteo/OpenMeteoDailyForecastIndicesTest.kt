package org.breezyweather.sources.openmeteo

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class OpenMeteoDailyForecastIndicesTest {
    @Test
    fun preservesAllSixteenRequestedForecastDays() {
        assertEquals(16, openMeteoDailyForecastIndices(16).count())
        assertEquals(15, openMeteoDailyForecastIndices(15).count())
    }

    @Test
    fun handlesEmptyAndSingleDayResponses() {
        assertEquals(0, openMeteoDailyForecastIndices(0).count())
        assertEquals(1, openMeteoDailyForecastIndices(1).count())
        assertEquals(0, openMeteoDailyForecastIndices(-1).count())
    }
}
