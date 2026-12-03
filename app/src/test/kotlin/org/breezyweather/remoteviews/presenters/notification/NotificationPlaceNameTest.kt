package org.breezyweather.remoteviews.presenters.notification

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class NotificationPlaceNameTest {

    @Test
    fun dmqIsAbbreviatedToQuito() {
        NotificationForecastSummary.normalizePlaceName("Distrito Metropolitano de Quito") shouldBe "Quito"
    }

    @Test
    fun duplicatedQuitoIsCollapsed() {
        NotificationForecastSummary.normalizePlaceName("Quito, Quito") shouldBe "Quito"
        NotificationForecastSummary.normalizePlaceName("Quito, Quito, Ecuador") shouldBe "Quito, Ecuador"
    }

    @Test
    fun blankInputReturnsNull() {
        NotificationForecastSummary.normalizePlaceName("  ") shouldBe null
        NotificationForecastSummary.normalizePlaceName(null) shouldBe null
    }
}
