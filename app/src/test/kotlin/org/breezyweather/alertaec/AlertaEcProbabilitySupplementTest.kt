package org.breezyweather.alertaec

import breezyweather.domain.weather.model.PrecipitationProbability
import breezyweather.domain.weather.wrappers.HourlyWrapper
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import org.breezyweather.unit.ratio.Ratio.Companion.percent
import org.junit.jupiter.api.Test
import java.util.Date

class AlertaEcProbabilitySupplementTest {
    private val h0 = 1_800_000_000_000L / 3_600_000L * 3_600_000L
    private val hour = 3_600_000L

    private fun hourly(at: Long, probability: Double? = null, thunder: Double? = null) = HourlyWrapper(
        date = Date(at),
        precipitationProbability = if (probability == null && thunder == null) {
            null
        } else {
            PrecipitationProbability(total = probability?.percent, thunderstorm = thunder?.percent)
        },
    )

    @Test
    fun metNoHoursWithoutProbabilityTakeOpenMeteoValues() {
        val main = listOf(hourly(h0), hourly(h0 + hour, thunder = 10.0), hourly(h0 + 2 * hour))
        val openMeteo = listOf(hourly(h0, 75.0), hourly(h0 + hour, 40.0))
        val filled = AlertaEcProbabilitySupplement.fillHourlyProbability(main, openMeteo)
        filled[0].precipitationProbability?.total?.inPercent shouldBe 75.0
        filled[1].precipitationProbability?.total?.inPercent shouldBe 40.0
        // The main source's own thunder probability is preserved.
        filled[1].precipitationProbability?.thunderstorm?.inPercent shouldBe 10.0
        // No matching hour: stays empty rather than invented.
        filled[2].precipitationProbability shouldBe null
    }

    @Test
    fun mainSourceProbabilityIsNeverOverwritten() {
        val main = listOf(hourly(h0, 20.0))
        AlertaEcProbabilitySupplement.needsProbability(main) shouldBe false
        AlertaEcProbabilitySupplement.fillHourlyProbability(main, listOf(hourly(h0, 90.0))) shouldBeSameInstanceAs main
    }

    @Test
    fun nothingToFillReturnsTheSameList() {
        val main = listOf(hourly(h0))
        AlertaEcProbabilitySupplement.needsProbability(main) shouldBe true
        AlertaEcProbabilitySupplement.fillHourlyProbability(main, emptyList()) shouldBeSameInstanceAs main
        AlertaEcProbabilitySupplement.fillHourlyProbability(main, listOf(hourly(h0 + hour, 50.0))) shouldBeSameInstanceAs main
    }
}
