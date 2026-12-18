package org.breezyweather.alertaec

import breezyweather.domain.weather.reference.WeatherCode
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class AlertaEcHomeConditionTest {

    @Test
    fun providerRainWithoutCurrentMeasurementIsNotPresentedAsObservedRain() {
        val result = AlertaEcHomeCondition.classify(
            AlertaEcHomeCondition.Input(
                weatherCode = WeatherCode.RAIN,
                weatherText = "Lluvia",
                currentPrecipitationEvidenceAvailable = false,
            )
        )

        assertTrue(result.title.contains("reportada", ignoreCase = true))
        assertTrue(result.skyDescription.contains("no significa", ignoreCase = true))
        assertTrue(result.precipitationNow.contains("no hay una medición local actual", ignoreCase = true))
    }

    @Test
    fun forecastRainDoesNotChangeTheCurrentObservationText() {
        val result = AlertaEcHomeCondition.classify(
            AlertaEcHomeCondition.Input(
                weatherCode = WeatherCode.CLOUDY,
                currentPrecipitationEvidenceAvailable = true,
                nextHourProbabilityPercent = 80,
                nextHourMm = 1.2,
                nextHourStart = "13:00",
            )
        )

        assertTrue(result.precipitationNow.contains("No se registra precipitación"))
        assertTrue(result.nextHour.contains("1,2 mm"))
        assertTrue(result.nextHour.contains("80 %"))
    }
}
