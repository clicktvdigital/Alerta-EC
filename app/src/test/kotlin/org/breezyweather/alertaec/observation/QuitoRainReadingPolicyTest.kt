package org.breezyweather.alertaec.observation

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class QuitoRainReadingPolicyTest {
    @Test
    fun zeroAndPositiveAccumulationsAreValid() {
        assertEquals(0.0, requireNotNull(QuitoRainReadingPolicy.parseAccumulation("""{"estacion":["P03"],"valor":["0.00"]}""")), 0.0)
        assertEquals(2.5, requireNotNull(QuitoRainReadingPolicy.parseAccumulation("""{"valor":[2.5]}""")), 0.0)
    }

    @Test
    fun malformedMissingAmbiguousOrNegativeResponsesAreNotDryWeather() {
        listOf(
            """{"valor":["0bad"]}""",
            """{"valor":["-1"]}""",
            """{"valor":["NaN"]}""",
            """{"valor":["Infinity"]}""",
            """{"valor":[null]}""",
            """{"valor":[true]}""",
            """{"valor":[]}""",
            """{"valor":[0,5]}""",
            """{"value":[0]}""",
            """{"valor":[0""",
            "<html>Sin datos</html>",
        ).forEach { assertNull(QuitoRainReadingPolicy.parseAccumulation(it), it) }
    }

    @Test
    fun cachedValuesExpireAndFutureTimestampsAreRejected() {
        val now = 1_000_000L
        assertTrue(QuitoRainReadingPolicy.isUsable(now, 0.0, now))
        assertTrue(QuitoRainReadingPolicy.isUsable(now - 599_999L, 1.2, now))
        assertFalse(QuitoRainReadingPolicy.isUsable(now - 600_000L, 0.0, now))
        assertFalse(QuitoRainReadingPolicy.isUsable(now + 1L, 0.0, now))
        assertFalse(QuitoRainReadingPolicy.isUsable(0L, 0.0, now))
        assertFalse(QuitoRainReadingPolicy.isUsable(now, -1.0, now))
        assertFalse(QuitoRainReadingPolicy.isUsable(now, Double.NaN, now))
        assertFalse(QuitoRainReadingPolicy.isUsable(now, Double.POSITIVE_INFINITY, now))
    }
}
