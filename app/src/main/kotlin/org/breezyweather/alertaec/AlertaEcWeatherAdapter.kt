package org.breezyweather.alertaec

import breezyweather.domain.location.model.Location
import org.breezyweather.domain.location.model.normalizeQuitoLocationName
import breezyweather.domain.weather.model.Alert
import breezyweather.domain.weather.model.Hourly
import breezyweather.domain.weather.model.Precipitation
import kotlin.math.roundToInt
import breezyweather.domain.weather.reference.AlertSeverity
import breezyweather.domain.weather.reference.WeatherCode

object AlertaEcWeatherAdapter {

    fun fromLocation(location: Location, nowMillis: Long = System.currentTimeMillis()): List<AlertaEcEvent> {
        val weather = location.weather ?: return emptyList()
        val events = mutableListOf<AlertaEcEvent>()

        weather.currentAlertList.forEach { alert ->
            events += fromOfficialAlert(alert, location)
        }

        // Minutely rain remains owned by Notifications.checkAndSendPrecipitation.
        // Keep this Alerta EC route inactive to prevent duplicate notifications.

        org.breezyweather.alertaec.observation.QuitoRainGauges.cachedNear(location.latitude, location.longitude, nowMillis)?.takeIf { it.lastHourMm >= 0.2 }?.let { g -> val heavy = g.lastHourMm >= 2.5; val ph = if (heavy) AlertaEcPhenomenon.HEAVY_RAIN else AlertaEcPhenomenon.RAIN; val sv = if (heavy) AlertaEcSeverity.WARNING else AlertaEcSeverity.ADVISORY; val mm = String.format(java.util.Locale.forLanguageTag("es-EC"), "%.1f", g.lastHourMm); val km = String.format(java.util.Locale.forLanguageTag("es-EC"), "%.1f", g.distanceKm); events += AlertaEcEvent(id = "epmaps-rain-${location.formattedId}-${ph.name}-${nowMillis / (6 * 60 * 60 * 1000L)}", phenomenon = ph, state = AlertaEcEventState.FORECAST, severity = sv, headline = if (heavy) "Lluvia fuerte registrada: $mm mm en ${org.breezyweather.alertaec.observation.QuitoRainGauges.WINDOW_HOURS} h (${g.station.name}, $km km)" else "Lluvia registrada: $mm mm en ${org.breezyweather.alertaec.observation.QuitoRainGauges.WINDOW_HOURS} h (${g.station.name}, $km km)", locationName = locationName(location), timeZoneId = location.timeZone.id, latitude = location.latitude, longitude = location.longitude, sourceName = "EPMAPS (${g.station.code})", startTimeMillis = nowMillis, precipitationAccumulationMm = g.lastHourMm) }

        // Use the eligibility clock; an hour starting exactly one hour ago is no longer eligible.
        weather.hourlyForecast
            .filter {
                it.date.time > nowMillis - 60 * 60 * 1000L &&
                    it.date.time - nowMillis < 5 * 60 * 60 * 1000L
            }
            .sortedBy { it.date.time }
            .take(5)
            .forEach { hour ->
                fromHourlyForecast(hour, location)?.let { events += it }
            }

        return events.distinctBy { it.id }
    }

    /** Event used only by the visible hourly card; UV-only data must not create a notification. */
    internal fun recommendationEventForDisplay(
        location: Location,
        nowMillis: Long = System.currentTimeMillis(),
    ): AlertaEcEvent? {
        val eligibleHours = location.weather?.hourlyForecast
            ?.filter { it.date.time > nowMillis - 60 * 60 * 1000L && it.date.time - nowMillis < 5 * 60 * 60 * 1000L }
            ?.sortedBy { it.date.time }
            ?: return null
        return eligibleHours.asSequence()
            .mapNotNull { hour ->
                fromHourlyForecast(hour, location) ?: uvDisplayEvent(hour, location)
            }
            .firstOrNull()
    }

    private fun uvDisplayEvent(hour: Hourly, location: Location): AlertaEcEvent? =
        hour.uV?.index
            ?.takeIf { it.isFinite() && it >= 0.0 }
            ?.let { uv ->
                AlertaEcEvent(
                    id = "display-uv-${location.formattedId}-${hour.date.time}",
                    phenomenon = AlertaEcPhenomenon.OTHER,
                    state = AlertaEcEventState.FORECAST,
                    severity = AlertaEcSeverity.INFORMATION,
                    headline = "Índice UV disponible",
                    locationName = locationName(location),
                    timeZoneId = location.timeZone.id,
                    startTimeMillis = hour.date.time,
                    uvIndex = uv,
                    sourceName = location.forecastSource,
                )
            }

    private fun fromOfficialAlert(alert: Alert, location: Location) = AlertaEcEvent(
        id = "official-${alert.alertId}",
        phenomenon = phenomenonFromText("${alert.headline.orEmpty()} ${alert.description.orEmpty()}"),
        state = AlertaEcEventState.OFFICIAL_EVENT,
        severity = severityFromAlert(alert.severity),
        headline = alert.headline ?: "Alerta oficial",
        locationName = locationName(location),
        timeZoneId = location.timeZone.id,
        latitude = location.latitude,
        longitude = location.longitude,
        sourceName = alert.source ?: location.alertSource,
        description = alert.description,
        startTimeMillis = alert.startDate?.time,
        endTimeMillis = alert.endDate?.time,
        details = alert.instruction?.let { mapOf("instruction" to it) } ?: emptyMap()
    )

    private fun fromHourlyForecast(hour: Hourly, location: Location): AlertaEcEvent? {
        val precipitationMm = hour.precipitation?.total?.inMillimeters?.takeIf { it.isFinite() && it >= 0 }
        val probability = hour.precipitationProbability?.total?.inPercent?.takeIf { it.isFinite() && it in 0.0..100.0 }?.roundToInt()
        val windKmh = hour.wind?.speed?.inKilometersPerHour?.takeIf { it.isFinite() && it >= 0 }
        val gustKmh = hour.wind?.gusts?.inKilometersPerHour?.takeIf { it.isFinite() && it >= 0 }
        val visKm = hour.visibility?.inKilometers?.takeIf { it.isFinite() && it >= 0.0 }
        val codePhenomenon = hour.weatherCode?.let(::phenomenonFromWeatherCode) ?: if (visKm != null && visKm <= 1.0) AlertaEcPhenomenon.FOG else null

        val phenomenon = when {
            codePhenomenon == AlertaEcPhenomenon.THUNDERSTORM -> codePhenomenon
            codePhenomenon == AlertaEcPhenomenon.HAIL -> codePhenomenon
            precipitationMm != null && precipitationMm >= Precipitation.PRECIPITATION_HOURLY_HEAVY ->
                AlertaEcPhenomenon.HEAVY_RAIN
            codePhenomenon != null -> codePhenomenon
            precipitationMm != null && precipitationMm >= 0.2 ->
                AlertaEcPhenomenon.RAIN
            else -> return null
        }

        val severity = when {
            phenomenon == AlertaEcPhenomenon.HAIL -> AlertaEcSeverity.WARNING
            precipitationMm != null && precipitationMm >= Precipitation.PRECIPITATION_HOURLY_RAINSTORM ->
                AlertaEcSeverity.WARNING
            phenomenon == AlertaEcPhenomenon.THUNDERSTORM -> AlertaEcSeverity.WATCH
            precipitationMm != null && precipitationMm >= Precipitation.PRECIPITATION_HOURLY_HEAVY ->
                AlertaEcSeverity.WATCH
            else -> AlertaEcSeverity.ADVISORY
        }

        val timing = AlertaEcNotificationText.hourlyPeriod(hour.date.time, System.currentTimeMillis(), location.timeZone)
        val headline = when (phenomenon) {
            AlertaEcPhenomenon.HEAVY_RAIN, AlertaEcPhenomenon.RAIN -> {
                val title = if (hour.date.time <= System.currentTimeMillis()) "Lluvia activa en curso" else "Lluvia próxima"
                "$title: ${probability?.let { "$it%" } ?: "probabilidad no disponible"}; $timing"
            }
            else -> hour.weatherText ?: phenomenon.spokenName
        }

        return AlertaEcEvent(
            id = "forecast-${location.formattedId}-${phenomenon.name}-${hour.date.time}",
            phenomenon = phenomenon,
            state = AlertaEcEventState.FORECAST,
            severity = severity,
            headline = headline,
            locationName = locationName(location),
            timeZoneId = location.timeZone.id,
            latitude = location.latitude,
            longitude = location.longitude,
            sourceName = location.forecastSource,
            startTimeMillis = hour.date.time,
            updatedAtMillis = hour.acquiredAt?.time,
            precipitationAccumulationMm = precipitationMm,
            precipitationProbabilityPercent = probability,
            temperatureCelsius = hour.temperature?.temperature?.inCelsius,
            feelsLikeCelsius = hour.temperature?.feelsLikeTemperature?.inCelsius,
            uvIndex = hour.uV?.index?.takeIf { it.isFinite() && it >= 0.0 },
            windSpeedKmh = windKmh,
            windGustKmh = gustKmh,
            windDirectionDegrees = hour.wind?.degree?.takeIf { it.isFinite() && it in 0.0..360.0 }?.roundToInt(),
            humidityPercent = hour.relativeHumidity?.inPercent?.takeIf { it.isFinite() && it in 0.0..100.0 }?.roundToInt(),
            pressureHpa = hour.pressure?.inHectopascals,
            visibilityKm = visKm
        )
    }

    private fun severityFromAlert(severity: AlertSeverity) = when (severity) {
        AlertSeverity.EXTREME -> AlertaEcSeverity.EMERGENCY
        AlertSeverity.SEVERE -> AlertaEcSeverity.WARNING
        AlertSeverity.MODERATE -> AlertaEcSeverity.WATCH
        AlertSeverity.MINOR -> AlertaEcSeverity.ADVISORY
        AlertSeverity.UNKNOWN -> AlertaEcSeverity.INFORMATION
    }

    private fun phenomenonFromWeatherCode(code: WeatherCode): AlertaEcPhenomenon? = when (code) {
        WeatherCode.RAIN -> AlertaEcPhenomenon.RAIN
        WeatherCode.SNOW -> AlertaEcPhenomenon.SNOW
        WeatherCode.WIND -> AlertaEcPhenomenon.STRONG_WIND
        WeatherCode.FOG -> AlertaEcPhenomenon.FOG
        WeatherCode.HAIL -> AlertaEcPhenomenon.HAIL
        WeatherCode.THUNDER, WeatherCode.THUNDERSTORM -> AlertaEcPhenomenon.THUNDERSTORM
        else -> null
    }

    internal fun phenomenonFromText(text: String): AlertaEcPhenomenon {
        val value = text.lowercase(java.util.Locale.ROOT)
        return when {
            "tsunami" in value -> AlertaEcPhenomenon.TSUNAMI
            "sismo" in value || "terremoto" in value -> AlertaEcPhenomenon.EARTHQUAKE
            "volc" in value || "ceniza" in value -> AlertaEcPhenomenon.VOLCANIC_ACTIVITY
            "desliz" in value -> AlertaEcPhenomenon.LANDSLIDE
            "inund" in value -> AlertaEcPhenomenon.FLOOD
            "granizo" in value -> AlertaEcPhenomenon.HAIL
            "tormenta eléctrica" in value || "tormenta electrica" in value ||
                "trueno" in value || "thunder" in value -> AlertaEcPhenomenon.THUNDERSTORM
            "viento fuerte" in value || "strong wind" in value || "high wind" in value -> AlertaEcPhenomenon.STRONG_WIND
            "niebla" in value -> AlertaEcPhenomenon.FOG
            "incendio" in value -> AlertaEcPhenomenon.WILDFIRE
            "lluvia" in value || "rain" in value -> AlertaEcPhenomenon.RAIN
            else -> AlertaEcPhenomenon.OTHER
        }
    }

    private fun locationName(location: Location): String =
        normalizeQuitoLocationName(withoutRepeatedParts(
            location.geographicName.takeIf { it.isNotBlank() }
                ?: location.admin1?.takeIf { it.isNotBlank() }
                ?: location.country
        ))

    /**
     * «Atucucho, Unión La Paz, Cochapamba, Cochapamba» → «Atucucho, Unión La Paz, Cochapamba»: the parish could come
     * both as locality and as parish, and the TV launcher showed it twice in the alert (2026-11-20).
     */
    internal fun withoutRepeatedParts(name: String): String =
        name.split(',').map { it.trim() }
            .filter { it.isNotEmpty() && !it.equals("Cochapamba", ignoreCase = true) }
            .distinctBy { it.lowercase() }
            .joinToString(", ")
}
