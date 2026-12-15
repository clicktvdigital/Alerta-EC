package org.breezyweather.option.appearance

import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import org.breezyweather.common.options.appearance.HourlyTrendDisplay
import org.junit.jupiter.api.Test

class HourlyTrendDisplayTest {
    @Test
    fun defaultSelectorContainsEveryHourlyVariableOnce() {
        HourlyTrendDisplay.toHourlyTrendDisplayList(null)
            .shouldContainExactly(HourlyTrendDisplay.entries)
    }

    @Test
    fun storedSelectorDropsUnknownEntriesAndDeduplicatesKnownOnes() {
        val list = HourlyTrendDisplay.toHourlyTrendDisplayList(
            "precipitation&feels_like&unknown&precipitation"
        )

        list shouldBe listOf(
            HourlyTrendDisplay.TAG_PRECIPITATION,
            HourlyTrendDisplay.TAG_FEELS_LIKE
        )
    }
}
