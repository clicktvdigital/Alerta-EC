package org.breezyweather.alertaec

import breezyweather.domain.weather.model.PrecipitationProbability
import breezyweather.domain.weather.wrappers.HourlyWrapper

/**
 * MET Norway (first forecast source for Ecuador) only publishes `probability_of_precipitation` for its
 * Nordic model: for Quito every hour arrives with an amount but without a probability. Open-Meteo does
 * publish an hourly probability for Ecuador, so the hours the main source leaves empty take it from there.
 * Values the main source does supply are never overwritten.
 */
internal object AlertaEcProbabilitySupplement {
    private const val HOUR_MILLIS = 3_600_000L

    private fun valid(probability: PrecipitationProbability?): Boolean =
        probability?.total?.inPercent?.let { it.isFinite() && it in 0.0..100.0 } == true

    fun needsProbability(hourly: List<HourlyWrapper>): Boolean =
        hourly.any { !valid(it.precipitationProbability) }

    fun fillHourlyProbability(
        main: List<HourlyWrapper>,
        supplement: List<HourlyWrapper>,
    ): List<HourlyWrapper> {
        if (main.isEmpty() || supplement.isEmpty()) return main
        val byHour = supplement.asSequence()
            .filter { valid(it.precipitationProbability) }
            .associate { it.date.time / HOUR_MILLIS to it.precipitationProbability!!.total!! }
        if (byHour.isEmpty()) return main
        var changed = false
        val filled = main.map { hour ->
            if (valid(hour.precipitationProbability)) return@map hour
            val total = byHour[hour.date.time / HOUR_MILLIS] ?: return@map hour
            changed = true
            hour.copy(
                precipitationProbability = hour.precipitationProbability?.copy(total = total)
                    ?: PrecipitationProbability(total = total)
            )
        }
        return if (changed) filled else main
    }
}
