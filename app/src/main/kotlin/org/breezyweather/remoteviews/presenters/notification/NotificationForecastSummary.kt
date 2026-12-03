package org.breezyweather.remoteviews.presenters.notification

import android.content.Context
import breezyweather.domain.location.model.Location
import org.breezyweather.alertaec.AlertaEcNotificationText
import org.breezyweather.common.extensions.formatMeasure
import org.breezyweather.domain.settings.SettingsManager
import org.breezyweather.unit.formatting.UnitWidth
import java.text.DateFormat
import java.util.Date
import kotlin.math.roundToInt

/** Values used by the compact notification. Keep this payload deliberately short. */
internal class NotificationForecastSummary(context: Context, location: Location) {
    private val now = System.currentTimeMillis()
    private val current = location.weather?.current
    private val hour = location.weather?.hourlyForecast?.firstOrNull {
        it.date.time > now - 3_600_000L && it.date.time < now + 86_400_000L
    }
    private val settings = SettingsManager.getInstance(context)
    private val temperature = if (settings.isWidgetNotificationUsingFeelsLike) {
        current?.temperature?.feelsLikeTemperature ?: current?.temperature?.temperature
            ?: hour?.temperature?.feelsLikeTemperature ?: hour?.temperature?.temperature
    } else {
        current?.temperature?.temperature ?: hour?.temperature?.temperature
    }

    internal fun normalizePlaceName(raw: String?): String? {
        val cleaned = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        return cleaned
            .replace(Regex("\bDistrito Metropolitano de Quito\b", RegexOption.IGNORE_CASE), "Quito")
            .replace(Regex("(?:,\s*Quito){2,}", RegexOption.IGNORE_CASE), ", Quito")
            .trim()
    }

    val place = normalizePlaceName(location.geographicName)
        ?: listOf(location.admin1, location.country).firstOrNull { !it.isNullOrBlank() }
        ?: "Ubicación no disponible"
    val phenomenon = NotificationWeatherText.nonBlank(current?.weatherText)
        ?: NotificationWeatherText.nonBlank(hour?.weatherText)
        ?: "Condiciones no disponibles"
    val temperatureText = temperature?.takeIf { it.inCelsius.isFinite() }?.formatMeasure(
        context, settings.getTemperatureUnit(context), unitWidth = UnitWidth.NARROW
    ) ?: "—"
    val interval = hour?.let { AlertaEcNotificationText.hourlyPeriod(it.date.time, now, location.timeZone) }
        ?: "Hora no disponible"
    /** Real-time wind, humidity, pressure and visibility come from the current observation; the hour only fills gaps. */
    private val wind = current?.wind ?: hour?.wind
    private val humidity = current?.relativeHumidity ?: hour?.relativeHumidity
    private val pressure = current?.pressure ?: hour?.pressure
    private val visibility = current?.visibility ?: hour?.visibility
    private val uvIndex = listOf(current?.uV?.index, hour?.uV?.index).firstOrNull { NotificationWeatherText.validUv(it) }
    private val airQualityLabel: String? = current?.airQuality?.let { aq ->
        val candidates = listOfNotNull(
            aq.pM25?.inMicrogramsPerCubicMeter?.takeIf { it.isFinite() && it >= 0.0 }?.let { "PM2.5 ${it.roundToInt()} µg/m³" },
            aq.pM10?.inMicrogramsPerCubicMeter?.takeIf { it.isFinite() && it >= 0.0 }?.let { "PM10 ${it.roundToInt()} µg/m³" },
            aq.o3?.inMicrogramsPerCubicMeter?.takeIf { it.isFinite() && it >= 0.0 }?.let { "O₃ ${it.roundToInt()} µg/m³" },
            aq.nO2?.inMicrogramsPerCubicMeter?.takeIf { it.isFinite() && it >= 0.0 }?.let { "NO₂ ${it.roundToInt()} µg/m³" }
        )
        candidates.firstOrNull()
    }
    val values = listOfNotNull(
        AlertaEcNotificationText.probabilityPercent(hour?.precipitationProbability?.total?.inPercent),
        AlertaEcNotificationText.accumulationMm(hour?.precipitation?.total?.inMillimeters)
    ).joinToString(" · ")
    val compact = "$temperatureText · $phenomenon"
    /** Secondary data is retained for the expanded notification only. */
    val metrics = values.takeIf { it.isNotBlank() }
    val details = buildList {
        add("$phenomenon · $place")
        add("$interval · $compact")
        if (settings.isWidgetNotificationUsingFeelsLike) add("Temperatura mostrada: sensación térmica si está disponible.")
        wind?.speed?.inKilometersPerHour?.takeIf { it.isFinite() && it >= 0 }
            ?.let { add(String.format("Viento: %.1f km/h", it)) }
        wind?.gusts?.inKilometersPerHour?.takeIf { it.isFinite() && it >= 0 }
            ?.let { add(String.format("Ráfagas: %.1f km/h", it)) }
        wind?.degree?.takeIf { it.isFinite() && it in 0.0..360.0 }?.let { add("Dirección del viento: ${it.roundToInt()}°") }
        humidity?.inPercent?.takeIf { it.isFinite() }?.let { add("Humedad: ${it.roundToInt()}%") }
        uvIndex?.let { add(String.format("UV: %.1f", it)) }
        current?.airQuality?.let { aq ->
            val label = aq.pM25?.inMicrogramsPerCubicMeter?.takeIf { it.isFinite() && it >= 0.0 }?.let { String.format(java.util.Locale.ROOT, "PM2.5 %.0f µg/m³", it) }
                ?: aq.pM10?.inMicrogramsPerCubicMeter?.takeIf { it.isFinite() && it >= 0.0 }?.let { String.format(java.util.Locale.ROOT, "PM10 %.0f µg/m³", it) }
            if (label != null) add("Aire: $label")
        }
        hour?.precipitation?.total?.inMillimeters?.takeIf { it.isFinite() && it >= 0 }
            ?.let { add(String.format("Lluvia del bloque horario: %.1f mm", it)) }
        pressure?.inHectopascals?.takeIf { it.isFinite() }?.let { add(String.format("Presión: %.0f hPa", it)) }
        visibility?.inKilometers?.takeIf { it.isFinite() && it >= 0 }?.let { add(String.format("Visibilidad: %.1f km", it)) }
        add("Fuente: ${location.forecastSource}")
        val acquiredMillis = hour?.acquiredAt?.time?.takeIf { it in 1..now }
        if (acquiredMillis != null) {
            val fmt = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).apply {
                timeZone = location.timeZone
            }
            add("Recibido: ${fmt.format(Date(acquiredMillis))}")
        }
    }.joinToString("\n")
}
