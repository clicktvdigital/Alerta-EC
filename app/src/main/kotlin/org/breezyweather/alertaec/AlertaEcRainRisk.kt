package org.breezyweather.alertaec

import java.util.Locale
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * ALERTA EC rain risk index (0-100) for the next hours at one place, combining every source the app
 * has, and always explaining why. A guide for the user, not an official warning.
 *
 * Weights: forecast probability 35, forecast amount (3 h) 30, EPMAPS gauge accumulation (2 h) 20,
 * INAMHI WRF 3 h 10, community reports nearby up to 15 (capped at 100 overall).
 */
object AlertaEcRainRisk {
    enum class Level(val emoji: String, val label: String, val advice: String) {
        CALM("🟢", "Bajo", "Sin señales confirmadas de lluvia fuerte."),
        WATCH("🟡", "Atento", "Puede llover; mantente pendiente del cielo y de la app."),
        CAUTION("🟠", "Precaución", "Lluvia intensa posible: evita quebradas y zonas bajas."),
        DANGER("🔴", "Peligro", "Lluvia fuerte probable o en curso: no cruces calles inundadas y sigue avisos oficiales."),
        UNKNOWN("⚪", "Sin datos", "No hay información suficiente para asignar un nivel de riesgo."),
    }

    data class Inputs(
        val probabilityPercent: Int? = null,
        val forecastMm3h: Double? = null,
        val rainingWithinMinutes: Int? = null,
        val measuredLastTwoHoursMm: Double? = null,
        val inamhi3hMm: Double? = null,
        val communityReports: Int = 0,
    )

    data class Result(val score: Int, val level: Level, val reasons: List<String>)

    fun levelFor(score: Int): Level = when {
        score >= 75 -> Level.DANGER
        score >= 50 -> Level.CAUTION
        score >= 25 -> Level.WATCH
        else -> Level.CALM
    }

    fun countRainReports(categories: Iterable<String>): Int =
        categories.count { it == "Lluvia intensa" || it == "Inundación" }

    fun evaluate(inputs: Inputs): Result {
        val es = Locale.forLanguageTag("es-EC")
        val reasons = mutableListOf<String>()
        val hasEvidence = inputs.probabilityPercent in 0..100 ||
            inputs.forecastMm3h?.let { it.isFinite() && it >= 0.0 } == true ||
            inputs.rainingWithinMinutes in 0..60 ||
            inputs.measuredLastTwoHoursMm?.let { it.isFinite() && it >= 0.0 } == true ||
            inputs.inamhi3hMm?.let { it.isFinite() && it >= 0.0 } == true ||
            inputs.communityReports > 0
        var score = 0.0
        inputs.probabilityPercent?.takeIf { it in 0..100 }?.let {
            score += it * 0.35
            reasons += "Probabilidad de lluvia: $it %"
        }
        inputs.forecastMm3h?.takeIf { it.isFinite() && it >= 0.0 }?.let {
            score += min(it / 20.0, 1.0) * 30.0
            reasons += String.format(es, "Pronóstico: %.1f mm en 3 h", it)
        }
        inputs.rainingWithinMinutes?.takeIf { it in 0..60 }?.let {
            score += if (it <= 5) 10.0 else 5.0
            reasons += if (it <= 5) "Pronóstico minuto a minuto: precipitación estimada ahora o en minutos"
            else "Pronóstico minuto a minuto: lluvia en ~$it min"
        }
        inputs.measuredLastTwoHoursMm?.takeIf { it.isFinite() && it >= 0.0 }?.let {
            score += min(it / 10.0, 1.0) * 20.0
            reasons += if (it > 0.0) String.format(es, "Pluviómetro EPMAPS: %.1f mm en las últimas 2 horas", it)
            else "Pluviómetro EPMAPS: sin lluvia medida en las últimas 2 horas"
        }
        inputs.inamhi3hMm?.takeIf { it.isFinite() && it >= 0.0 }?.let {
            score += min(it / 20.0, 1.0) * 10.0
            reasons += String.format(es, "INAMHI WRF: %.1f mm en 3 h", it)
        }
        if (inputs.communityReports > 0) {
            score += min(inputs.communityReports * 5.0, 15.0)
            reasons += "Reportes de la comunidad cerca: ${inputs.communityReports}"
        }
        val total = score.roundToInt().coerceIn(0, 100)
        if (reasons.isEmpty()) reasons += "Sin datos suficientes todavía"
        return Result(total, if (hasEvidence) levelFor(total) else Level.UNKNOWN, reasons)
    }
}
