package org.breezyweather.ui.main.adapters.main

import breezyweather.domain.weather.model.Alert
import java.util.Date
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class HomeAlertPolicyTest {
    private val now = Date(100_000)
    private val active = Alert("active", Date(90_000), Date(110_000), color = 0)
    private val future = Alert("future", Date(110_000), Date(120_000), color = 0)
    private val openEnded = Alert("open", color = 0)
    private val expired = Alert("expired", endDate = Date(99_000), color = 0)
    private val atEnd = Alert("end", endDate = now, color = 0)

    @Test
    fun showsUpcomingAndCurrentButNotExpiredAlerts() {
        val warnings = listOf(active, future, openEnded, expired, atEnd)
        assertEquals(listOf(active, future, openEnded), HomeAlertPolicy.visible(warnings, now))
        assertEquals(listOf(active, openEnded), HomeAlertPolicy.active(warnings, now))
    }

    @Test
    fun futureOnlyAlertProducesADismissalKeyScopedToLocation() {
        assertEquals(listOf("quito|future"), HomeAlertPolicy.keys("quito", listOf(future, expired), now))
        assertEquals(emptyList<Alert>(), HomeAlertPolicy.active(listOf(future), now))
    }

    @Test
    fun startsAtExactTimeAndRemovesAtExactExpiry() {
        val warning = Alert("boundary", startDate = now, endDate = Date(100_001), color = 0)
        assertEquals(listOf(warning), HomeAlertPolicy.active(listOf(warning), now))
        assertEquals(emptyList<Alert>(), HomeAlertPolicy.visible(listOf(warning), Date(100_001)))
    }
}
