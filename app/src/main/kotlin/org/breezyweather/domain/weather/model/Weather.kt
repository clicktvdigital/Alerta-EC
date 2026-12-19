/*
 * This file is part of Breezy Weather.
 *
 * Breezy Weather is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by the
 * Free Software Foundation, version 3 of the License.
 *
 * Breezy Weather is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General Public
 * License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Breezy Weather. If not, see <https://www.gnu.org/licenses/>.
 */

package org.breezyweather.domain.weather.model

import android.content.Context
import breezyweather.domain.location.model.Location
import breezyweather.domain.weather.model.AirQuality
import breezyweather.domain.weather.model.Weather
import org.breezyweather.R
import org.breezyweather.common.extensions.formatMeasure
import org.breezyweather.common.extensions.is12Hour
import org.breezyweather.common.extensions.toCalendarWithTimeZone
import org.breezyweather.unit.formatting.UnitWidth
import org.breezyweather.unit.temperature.Temperature
import org.breezyweather.unit.temperature.TemperatureUnit
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.text.SimpleDateFormat

val Weather.validAirQuality: AirQuality?
    get() = if (current?.airQuality != null && current!!.airQuality!!.isIndexValid) {
        current!!.airQuality
    } else if (today?.airQuality != null && today!!.airQuality!!.isIndexValid) {
        today!!.airQuality
    } else {
        null
    }

val Weather.hasMinutelyPrecipitation: Boolean
    get() = minutelyForecast.any { (it.dbz ?: 0) > 0 }

fun Weather.getMinutelyTitle(context: Context): String {
    return if (hasMinutelyPrecipitation) {
        // 1 = soon, 2 = continue, 3 = end
        val case = if (minutelyForecast.first().dbz != null && minutelyForecast.first().dbz!! > 0) {
            if (minutelyForecast.last().dbz != null && minutelyForecast.last().dbz!! > 0) 2 else 3
        } else {
            1
        }

        when (case) {
            1 -> context.getString(R.string.notification_precipitation_starting)
            2 -> context.getString(R.string.notification_precipitation_continuing)
            3 -> context.getString(R.string.notification_precipitation_stopping)
            else -> context.getString(R.string.precipitation)
        }
    } else {
        context.getString(R.string.precipitation)
    }
}

fun Weather.getMinutelyDescription(context: Context, location: Location): String {
    val timeFormat = SimpleDateFormat("HH:mm", Locale.ROOT).apply { timeZone = location.timeZone }
    val base = if (hasMinutelyPrecipitation) {
        // 1 = soon, 2 = continue, 3 = end
        val case = if (minutelyForecast.first().dbz != null && minutelyForecast.first().dbz!! > 0) {
            if (minutelyForecast.last().dbz != null && minutelyForecast.last().dbz!! > 0) 2 else 3
        } else {
            1
        }

        context.getString(
            when (case) {
                1 -> R.string.notification_precipitation_starting_desc
                2 -> R.string.notification_precipitation_continuing_desc
                3 -> R.string.notification_precipitation_stopping_desc
                else -> R.string.notification_precipitation_continuing_desc
            },
            when (case) {
                1 -> minutelyForecast.first { (it.dbz ?: 0) > 0 }.date
                    .let(timeFormat::format)
                else -> minutelyForecast.last { (it.dbz ?: 0) > 0 }.endingDate
                    .let(timeFormat::format)
            }
        )
    } else {
        context.getString(R.string.precipitation_none)
    }

    val now = System.currentTimeMillis()
    val activeNow = minutelyForecast.any {
        it.date.time <= now && now < it.endingDate.time && (it.dbz ?: 0) > 0
    }
    val nextRain = minutelyForecast.firstOrNull {
        it.date.time > now && (it.dbz ?: 0) > 0
    }
    val activeHourly = nextHourlyForecast.firstOrNull {
        it.date.time <= now && it.date.time + 60 * 60 * 1000L > now
    }
    val hourly = activeHourly ?: nextHourlyForecast.firstOrNull { hour ->
        hour.date.time > now &&
            ((hour.precipitationProbability?.rain ?: hour.precipitationProbability?.total)
                ?.inPercent?.let { it > 0.0 } == true ||
                hour.precipitation?.total?.inMillimeters?.let { it > 0.0 } == true)
    }
    val probability = hourly?.precipitationProbability?.rain
        ?: hourly?.precipitationProbability?.total
    val probabilityText = probability?.inPercent?.takeIf { it.isFinite() && it in 0.0..100.0 }
        ?.let { String.format(Locale.getDefault(), "%.0f", it) }

    val stateText = when {
        activeNow -> context.getString(R.string.notification_precipitation_active_now,
            hourly?.date?.let(timeFormat::format) ?: timeFormat.format(Date(now))
        )
        nextRain != null -> context.getString(
            R.string.notification_precipitation_upcoming_at,
            hourly?.date?.let(timeFormat::format) ?: nextRain.date.let(timeFormat::format)
        )
        else -> null
    }
    val probabilityLabel = probabilityText?.let {
        context.getString(R.string.notification_precipitation_probability, it)
    }
    return listOfNotNull(base, stateText, probabilityLabel).joinToString(" ")
}

fun Weather.getTemperatureRangeSummary(
    context: Context,
    location: Location,
    temperatureUnit: TemperatureUnit,
): Pair<String, String>? {
    if (today == null) return null

    val cal = Date().toCalendarWithTimeZone(location.timeZone)
    val currentHour = cal[Calendar.HOUR_OF_DAY]

    val isDayFirst: Boolean
    val temperatures = mutableListOf<Temperature?>()

    val halfDayTemperatureRange = mutableListOf<String>()
    val halfDayTemperatureRangeVoice = mutableListOf<String>()

    // Early morning
    if (currentHour < 6) {
        val yesterday = dailyForecast.getOrElse(todayIndex!!.minus(1)) { null }
        isDayFirst = false
        temperatures.add(yesterday?.night?.temperature?.temperature)
        temperatures.add(today!!.day?.temperature?.temperature)
    } else if (currentHour < 18) {
        isDayFirst = true
        temperatures.add(today!!.day?.temperature?.temperature)
        temperatures.add(today!!.night?.temperature?.temperature)
    } else {
        isDayFirst = false
        temperatures.add(today!!.night?.temperature?.temperature)
        temperatures.add(tomorrow?.day?.temperature?.temperature)
    }

    // Day/night values describe different periods depending on local time.
    fun periodLabel(index: Int): String {
        if (location.countryCode == "EC" && context.resources.configuration.locales[0].language == "es") {
            return when {
                currentHour < 6 && index == 0 -> "Mínima de anoche"
                currentHour >= 18 && index == 1 -> "Máxima prevista mañana"
                (index == 0) == isDayFirst -> "Máxima prevista hoy"
                else -> "Mínima prevista esta noche"
            }
        }
        return context.getString(if ((index == 0) == isDayFirst) R.string.daytime_short else R.string.nighttime_short)
    }

    temperatures.getOrElse(0) { null }?.takeIf { it.toDouble(temperatureUnit).isFinite() }?.let {
        halfDayTemperatureRange.add(
            periodLabel(0) +
                context.getString(R.string.colon_separator) +
                it.formatMeasure(context, temperatureUnit, valueWidth = UnitWidth.NARROW, unitWidth = UnitWidth.NARROW)
        )
        halfDayTemperatureRangeVoice.add(
            periodLabel(0) +
                context.getString(R.string.colon_separator) +
                it.formatMeasure(context, temperatureUnit, valueWidth = UnitWidth.NARROW, unitWidth = UnitWidth.LONG)
        )
    }

    temperatures.getOrElse(1) { null }?.takeIf { it.toDouble(temperatureUnit).isFinite() }?.let {
        halfDayTemperatureRange.add(
            periodLabel(1) +
                context.getString(R.string.colon_separator) +
                it.formatMeasure(context, temperatureUnit, valueWidth = UnitWidth.NARROW, unitWidth = UnitWidth.NARROW)
        )
        halfDayTemperatureRangeVoice.add(
            periodLabel(1) +
                context.getString(R.string.colon_separator) +
                it.formatMeasure(context, temperatureUnit, valueWidth = UnitWidth.NARROW, unitWidth = UnitWidth.LONG)
        )
    }

    return if (halfDayTemperatureRange.isNotEmpty()) {
        Pair(
            halfDayTemperatureRange.joinToString(context.getString(R.string.dot_separator)),
            halfDayTemperatureRangeVoice.joinToString(context.getString(R.string.dot_separator))
        )
    } else {
        null
    }
}
