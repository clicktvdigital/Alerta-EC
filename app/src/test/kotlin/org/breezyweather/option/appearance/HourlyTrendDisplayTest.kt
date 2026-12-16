package org.breezyweather.option.appearance

import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import org.breezyweather.common.options.appearance.HourlyTrendDisplay
import org.junit.jupiter.api.Test

class HourlyTrendDisplayTest {

    @Test
    fun legacyPreferenceIsCompletedWithoutDuplicates() {
        val result = HourlyTrendDisplay.complete(
            listOf(HourlyTrendDisplay.TAG_AIR_QUALITY, HourlyTrendDisplay.TAG_TEMPERATURE)
        )
        result.shouldContainExactly(
            HourlyTrendDisplay.TAG_AIR_QUALITY,
            HourlyTrendDisplay.TAG_TEMPERATURE,
            *HourlyTrendDisplay.entries.filter {
                it != HourlyTrendDisplay.TAG_AIR_QUALITY && it != HourlyTrendDisplay.TAG_TEMPERATURE
            }.toTypedArray()
        )
    }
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

    @Test
    fun completeKeepsConfiguredOrderAndAppendsMissingVariables() {
        HourlyTrendDisplay.complete(
            listOf(HourlyTrendDisplay.TAG_WIND, HourlyTrendDisplay.TAG_PRECIPITATION)
        ).shouldContainExactly(
            HourlyTrendDisplay.TAG_WIND,
            HourlyTrendDisplay.TAG_PRECIPITATION,
            HourlyTrendDisplay.TAG_TEMPERATURE,
            HourlyTrendDisplay.TAG_AIR_QUALITY,
            HourlyTrendDisplay.TAG_UV_INDEX,
            HourlyTrendDisplay.TAG_FEELS_LIKE,
            HourlyTrendDisplay.TAG_HUMIDITY,
            HourlyTrendDisplay.TAG_PRESSURE,
            HourlyTrendDisplay.TAG_CLOUD_COVER,
            HourlyTrendDisplay.TAG_VISIBILITY,
        )
    }
}
