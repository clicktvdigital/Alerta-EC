package org.breezyweather.remoteviews.presenters.notification

import android.content.Context
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.InstallIn
import dagger.hilt.EntryPoint
import dagger.hilt.components.SingletonComponent
import org.breezyweather.background.location.DetailedLocationProvider
import breezyweather.domain.location.model.Location
import org.breezyweather.alertaec.AlertaEcNotificationText
import org.breezyweather.alertaec.AlertaEcUvGuidance
import org.breezyweather.common.extensions.formatMeasure
import org.breezyweather.domain.location.model.AlertaEcLocationLabel
import org.breezyweather.domain.settings.SettingsManager
import org.breezyweather.unit.formatting.UnitWidth
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/** Values used by the compact notification. Keep this payload deliberately short. */
@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface NotificationAddressEntryPoint {
    fun detailedLocationProvider(): DetailedLocationProvider
}

internal class NotificationForecastSummary(context: Context, location: Location) {
    // Lock-screen text uses administrative locality only, never street or house-number data.
    private val cachedAdministrativePlace = runCatching {
        EntryPointAccessors.fromApplication(
            context.applicationContext,
            NotificationAddressEntryPoint::class.java,
        ).detailedLocationProvider().getCached(location.latitude, location.longitude)
            ?.administrativeLine
    }.getOrNull()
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
    val place = normalizePlaceName(cachedAdministrativePlace)
        ?: normalizePlaceName(AlertaEcLocationLabel.primary(location))
        ?: listOf(location.admin1, location.country).firstOrNull { !it.isNullOrBlank()}
        ?: "Ubicación no disponible"
    // Keep the compact notification readable even for long reverse-geocoded names.
    val compactPlace = place.take(40)
    val phenomenon = NotificationWeatherText.nonBlank(current?.weatherText)
        ?: NotificationWeatherText.nonBlank(hour?.weatherText)
        ?: "Condiciones no disponibles"
    val temperatureText = temperature?.takeIf { it.inCelsius.isFinite() }?.formatMeasure(
        context, settings.getTemperatureUnit(context), unitWidth = UnitWidth.NARROW
    ) ?: "—"
    val interval = hour?.let { AlertaEcNotificationText.hourlyPeriod(it.date.time, now, location.timeZone) }
        ?: "Hora no disponible"
    private val wind = current?.wind ?: hour?.wind
    private val humidity = current?.relativeHumidity ?: hour?.relativeHumidity
    private val pressure = current?.pressure ?: hour?.pressure
    private val visibility = current?.visibility ?: hour?.visibility
    private val uvIndex = listOf(current?.uV?.index, hour?.uV?.index).firstOrNull { NotificationWeatherText.validUv(it) }
    val values = listOfNotNull(
        hour?.precipitationProbability?.total?.inPercent
            ?.takeIf { it.isFinite() && it in 0.0..100.0 }
            ?.let { String.format(Locale.ROOT, "Lluvia %.0f%%", it) },
        hour?.precipitation?.total?.inMillimeters
            ?.takeIf { it.isFinite() && it >= 0.0 }
            ?.let { String.format(Locale.ROOT, "%.1f mm", it) }
    ).joinToString(" · ")
    val compact = "$temperatureText · $phenomenon"
    val metrics = values.takeIf { it.isNotBlank() }
    private val actualTemperature = current?.temperature?.temperature ?: hour?.temperature?.temperature
    private val feelsLikeTemperature = current?.temperature?.feelsLikeTemperature
    private val temperatureLine = buildString {
        actualTemperature?.takeIf { it.inCelsius.isFinite() }?.let {
            append("Temperatura ")
            append(it.formatMeasure(context, settings.getTemperatureUnit(context), unitWidth = UnitWidth.NARROW))
        }
        feelsLikeTemperature?.takeIf { it.inCelsius.isFinite() }?.let {
            if (isNotEmpty()) append(" · ")
            append("Sensación ")
            append(it.formatMeasure(context, settings.getTemperatureUnit(context), unitWidth = UnitWidth.NARROW))
        }
    }.ifBlank { compact }
    val recommendation: String = when {
        phenomenon.contains("tormenta", ignoreCase = true) -> "Precaución: evita espacios abiertos durante la tormenta."
        hour?.precipitation?.total?.inMillimeters
            ?.takeIf { it.isFinite() && it >= 0.0 }
            ?.let { it >= 3.0 } == true ->
            "Lleva paraguas o impermeable y conduce con precaución."
        hour?.precipitationProbability?.total?.inPercent
            ?.takeIf { it.isFinite() && it in 0.0..100.0 }
            ?.let { it >= 60.0 } == true ->
            "Lleva paraguas por la probabilidad de lluvia."
        uvIndex != null && uvIndex >= 3.0 -> AlertaEcUvGuidance.recommendation(uvIndex)!!
        actualTemperature?.inCelsius?.let { it <= 13.0 } == true -> "Noche fresca: lleva una chompa o chaqueta ligera."
        else -> "Condiciones normales: mantente atento a la evolución del clima."
    }
    val details = buildList {
        // Keep the native expanded notification short enough for Android 11's
        // notification surface. The first lines are the information that must
        // remain visible when the system reduces the available height.
        add(place)
        add(temperatureLine)
        add("Condición: $phenomenon")
        hour?.precipitationProbability?.total?.inPercent
            ?.takeIf { it.isFinite() && it in 0.0..100.0 }
            ?.let { add(String.format(Locale.ROOT, "Probabilidad de lluvia: %.0f%%", it)) }
        hour?.precipitation?.total?.inMillimeters
            ?.takeIf { it.isFinite() && it >= 0.0 }
            ?.let { add(String.format(Locale.ROOT, "Precipitación prevista: %.1f mm", it)) }
        val windText = buildList {
            wind?.speed?.inKilometersPerHour?.takeIf { it.isFinite() && it >= 0 }
                ?.let { add(String.format(Locale.ROOT, "Viento %.1f km/h", it)) }
            wind?.gusts?.inKilometersPerHour?.takeIf { it.isFinite() && it >= 0 }
                ?.let { add(String.format(Locale.ROOT, "Ráfagas %.1f km/h", it)) }
        }.joinToString(" · ")
        windText.takeIf { it.isNotBlank() }?.let { add(it) }
        val atmosphereText = buildList {
            humidity?.inPercent?.takeIf { it.isFinite() }?.let { add("Humedad: ${it.roundToInt()}%") }
            uvIndex?.let { add(String.format(Locale.ROOT, "Índice UV: %.1f", it)) }
            pressure?.inHectopascals?.takeIf { it.isFinite() }?.let { add(String.format(Locale.ROOT, "Presión: %.0f hPa", it)) }
        }.joinToString(" · ")
        atmosphereText.takeIf { it.isNotBlank() }?.let { add(it) }
        current?.airQuality?.let { aq ->
            val label = aq.pM25?.inMicrogramsPerCubicMeter?.takeIf { it.isFinite() && it >= 0.0 }?.let { String.format(Locale.ROOT, "PM2.5 %.0f µg/m³", it) }
                ?: aq.pM10?.inMicrogramsPerCubicMeter?.takeIf { it.isFinite() && it >= 0.0 }?.let { String.format(Locale.ROOT, "PM10 %.0f µg/m³", it) }
            if (label != null) add("Calidad del aire: $label")
        }
        hour?.precipitation?.total?.inMillimeters?.takeIf { it.isFinite() && it >= 0 }
            ?.let { add(String.format(Locale.ROOT, "Lluvia horaria %.1f mm", it)) }
        add("Recomendación: $recommendation")
        add("Actualizado: $interval")
        val acquiredMillis = hour?.acquiredAt?.time?.takeIf { it in 1..now }
        if (acquiredMillis != null) {
            val fmt = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).apply {
                timeZone = location.timeZone
            }
            add("Recibido: ${fmt.format(Date(acquiredMillis))}")
        }
    }.take(MAX_DETAIL_LINES).joinToString("\n")

    companion object {
        private const val MAX_DETAIL_LINES = 10
        /** Raw strings keep regex escapes literal; "\b" or "\s" in a normal Kotlin string are invalid or wrong. */
        private val QUITO_DMQ_REGEX = Regex("""Distrito\s+Metropolitano\s+de\s+Quito""", RegexOption.IGNORE_CASE)
        private val REPEATED_QUITO_REGEX = Regex("""\bQuito(?:\s*,\s*Quito)+\b""", RegexOption.IGNORE_CASE)

        /**
         * "Distrito Metropolitano de Quito" -> "Quito", and any run of "Quito, Quito" collapses into one "Quito".
         */
        internal fun normalizePlaceName(raw: String?): String? {
            val cleaned = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
            return cleaned
                .replace(QUITO_DMQ_REGEX, "Quito")
                .replace(REPEATED_QUITO_REGEX, "Quito")
                .trim()
        }
    }
}
