package org.breezyweather.alertaec

import breezyweather.domain.weather.reference.WeatherCode
import java.util.Locale

/** Modelo puro de presentación: no convierte probabilidad futura en lluvia observada. */
object AlertaEcHomeCondition {
    data class Input(
        val weatherCode: WeatherCode? = null,
        val weatherText: String? = null,
        val cloudCoverPercent: Double? = null,
        val currentRainMmPerHour: Double? = null,
        val currentPrecipitationEvidenceAvailable: Boolean = false,
        val nextHourProbabilityPercent: Int? = null,
        val nextHourMm: Double? = null,
        val nextHourStart: String? = null,
        val risk: AlertaEcRainRisk.Result = AlertaEcRainRisk.evaluate(AlertaEcRainRisk.Inputs()),
    )

    data class Result(
        val title: String,
        val icon: String,
        val skyDescription: String,
        val precipitationNow: String,
        val nextHour: String,
        val risk: String,
        val recommendation: String,
    )

    fun classify(input: Input): Result {
        val rain = input.currentRainMmPerHour?.takeIf { it.isFinite() && it > 0.0 }
        val code = input.weatherCode
        val title = when {
            code == WeatherCode.THUNDER || code == WeatherCode.THUNDERSTORM -> "Tormenta eléctrica"
            code == WeatherCode.HAIL -> "Tormenta con granizo"
            code == WeatherCode.SNOW -> "Nieve"
            code == WeatherCode.FOG -> "Niebla"
            rain != null -> intensityTitle(rain)
            code == WeatherCode.RAIN && rain == null -> "Lluvia reportada por el proveedor"
            input.cloudCoverPercent != null -> cloudTitle(input.cloudCoverPercent)
            code == WeatherCode.CLEAR -> "Despejado"
            code == WeatherCode.PARTLY_CLOUDY -> "Parcialmente nuboso"
            code == WeatherCode.CLOUDY -> "Nublado"
            else -> input.weatherText?.takeIf { it.isNotBlank() } ?: "Condición no disponible"
        }
        val actualDescription = when {
            rain != null -> "El modelo estima precipitación en este momento: " +
                String.format(Locale.forLanguageTag("es-EC"), "%.1f mm/h (%s).", rain, intensityLabel(rain))
            input.currentPrecipitationEvidenceAvailable -> "El pronóstico minuto a minuto estima ausencia de precipitación ahora; no es una medición local."
            code == WeatherCode.RAIN -> "El proveedor informa lluvia, pero no hay una medición local actual que la confirme. La estación cercana puede tener condiciones distintas a tu sector."
            else -> "No hay una medición actual de precipitación disponible."
        }
        val next = when {
            input.nextHourMm != null && input.nextHourMm > 0.0 -> {
                val start = input.nextHourStart?.let { " desde las $it" }.orEmpty()
                "Próxima hora: se esperan ${formatMm(input.nextHourMm)} mm$start" +
                    (input.nextHourProbabilityPercent?.let { " ($it % de probabilidad)" } ?: ".")
            }
            input.nextHourProbabilityPercent != null ->
                "Próxima hora: probabilidad ${input.nextHourProbabilityPercent} %; no se confirma lluvia actual."
            input.nextHourMm == 0.0 -> "Próxima hora: el modelo estima 0 mm; probabilidad no disponible."
            else -> "Próxima hora: sin datos válidos de precipitación."
        }
        val recommendation = recommendation(title, rain, input.nextHourMm, input.nextHourProbabilityPercent)
        return Result(
            title = title,
            icon = iconFor(title),
            skyDescription = if (code == WeatherCode.RAIN && rain == null) {
                "Condición informada por el proveedor: lluvia. No significa que esté lloviendo en tu punto."
            } else {
                input.weatherText?.takeIf { it.isNotBlank() } ?: title
            },
            precipitationNow = actualDescription,
            nextHour = next,
            risk = if (input.risk.level == AlertaEcRainRisk.Level.UNKNOWN) "Riesgo meteorológico: sin datos suficientes." else "Riesgo meteorológico: ${input.risk.level.label}. Índice de precipitación próxima: ${input.risk.score}/100.",
            recommendation = recommendation,
        )
    }

    private fun cloudTitle(percent: Double): String = when {
        !percent.isFinite() -> "Condición no disponible"
        percent < 12.5 -> "Despejado"
        percent < 37.5 -> "Mayormente despejado"
        percent < 62.5 -> "Parcialmente nuboso"
        percent < 87.5 -> "Muy nublado"
        else -> "Nublado"
    }

    private fun intensityTitle(mm: Double): String = when {
        mm < 0.2 -> "Llovizna ligera"
        mm < 2.5 -> "Lluvia ligera"
        mm < 7.6 -> "Lluvia moderada"
        else -> "Lluvia fuerte"
    }

    private fun intensityLabel(mm: Double): String = intensityTitle(mm).lowercase(Locale.ROOT)

    private fun iconFor(title: String): String = when {
        title.contains("Tormenta") -> "⛈️"
        title.contains("granizo") -> "🌨️"
        title.contains("Nieve") -> "❄️"
        title.contains("Niebla") -> "🌫️"
        title.contains("Lluvia") || title.contains("Llovizna") -> "🌧️"
        title.contains("Despejado") -> "☀️"
        else -> "☁️"
    }

    private fun recommendation(title: String, rain: Double?, nextMm: Double?, probability: Int?): String = when {
        title.contains("Tormenta") -> "Evita espacios abiertos y aléjate de árboles y estructuras metálicas."
        title.contains("granizo") -> "Busca refugio bajo techo y protege a niños, personas vulnerables y vehículos."
        rain != null && rain >= 7.6 || nextMm != null && nextMm >= 7.6 ->
            "Se esperan lluvias intensas. Evita quebradas y calles susceptibles a inundaciones."
        rain != null || nextMm != null && nextMm > 0.0 || probability != null && probability >= 50 ->
            "Podrían presentarse lluvias ligeras. Lleva paraguas si vas a salir."
        title.contains("nuboso", ignoreCase = true) || title.contains("nublado", ignoreCase = true) ->
            if (nextMm == 0.0 && probability != null && probability < 20) "El pronóstico indica baja probabilidad de lluvia. Revisa las condiciones antes de salir." else "Consulta el pronóstico antes de salir; no hay evidencia suficiente para descartar lluvia."
        else -> "No hay un riesgo meteorológico confirmado con los datos disponibles."
    }

    private fun formatMm(value: Double): String = String.format(Locale.forLanguageTag("es-EC"), "%.1f", value)
}
