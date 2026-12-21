package org.breezyweather.alertaec

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class AlertaEcRainRiskTest {
    @Test
    fun noDataIsUnknownRatherThanCalmAndSaysWhy() {
        val result = AlertaEcRainRisk.evaluate(AlertaEcRainRisk.Inputs())
        assertEquals(0, result.score)
        assertEquals(AlertaEcRainRisk.Level.UNKNOWN, result.level)
        assertTrue(result.reasons.any { it.contains("Sin datos suficientes") })
    }

    @Test
    fun zeroForecastIsValidEvidenceAndHasAnExplanation() {
        val result = AlertaEcRainRisk.evaluate(AlertaEcRainRisk.Inputs(forecastMm3h = 0.0))
        assertEquals(AlertaEcRainRisk.Level.CALM, result.level)
        assertEquals(0, result.score)
        assertTrue(result.reasons.any { it.contains("Pronóstico:") && it.contains("mm en 3 h") })
        assertFalse(result.reasons.any { it.contains("Sin datos suficientes") })
    }

    @Test
    fun reportsCountOnlyRainAndFlooding() {
        assertEquals(2, AlertaEcRainRisk.countRainReports(
            listOf("Lluvia intensa", "Inundación", "Rayos", "Deslizamiento", "Otro fenómeno", "Error de aplicación")
        ))
        assertEquals(0, AlertaEcRainRisk.countRainReports(listOf("Otro fenómeno", "Rayos")))
    }

    @Test
    fun allSourcesAtMaximumIsDangerCappedAt100() {
        val result = AlertaEcRainRisk.evaluate(
            AlertaEcRainRisk.Inputs(
                probabilityPercent = 100,
                forecastMm3h = 40.0,
                rainingWithinMinutes = 0,
                measuredLastTwoHoursMm = 25.0,
                inamhi3hMm = 30.0,
                communityReports = 6,
            )
        )
        assertEquals(100, result.score)
        assertEquals(AlertaEcRainRisk.Level.DANGER, result.level)
        assertEquals(6, result.reasons.size)
    }

    @Test
    fun levelsFollowTheirThresholds() {
        assertEquals(AlertaEcRainRisk.Level.CALM, AlertaEcRainRisk.levelFor(24))
        assertEquals(AlertaEcRainRisk.Level.WATCH, AlertaEcRainRisk.levelFor(25))
        assertEquals(AlertaEcRainRisk.Level.CAUTION, AlertaEcRainRisk.levelFor(50))
        assertEquals(AlertaEcRainRisk.Level.DANGER, AlertaEcRainRisk.levelFor(75))
    }

    @Test
    fun moderateProbabilityAloneIsWatch() {
        val result = AlertaEcRainRisk.evaluate(AlertaEcRainRisk.Inputs(probabilityPercent = 80))
        assertEquals(28, result.score)
        assertEquals(AlertaEcRainRisk.Level.WATCH, result.level)
    }

    @Test
    fun negativeMinuteForecastDoesNotIncreaseRisk() {
        val result = AlertaEcRainRisk.evaluate(AlertaEcRainRisk.Inputs(rainingWithinMinutes = -5))
        assertEquals(0, result.score)
        assertFalse(result.reasons.any { it.contains("minuto a minuto") || it.contains("Lluvia en") })
    }

    @Test
    fun minuteForecastBeyondItsOneHourWindowDoesNotIncreaseRisk() {
        val result = AlertaEcRainRisk.evaluate(AlertaEcRainRisk.Inputs(rainingWithinMinutes = 61))
        assertEquals(0, result.score)
    }

    @Test
    fun epmapsReasonDescribesItsActualTwoHourWindow() {
        val result = AlertaEcRainRisk.evaluate(AlertaEcRainRisk.Inputs(measuredLastTwoHoursMm = 0.0))
        assertTrue(result.reasons.any { it.contains("últimas 2 horas") })
        assertFalse(result.reasons.any { it.contains("última hora") })
    }
}
