package org.breezyweather.alertaec

import org.breezyweather.R
import breezyweather.domain.weather.model.Minutely
import breezyweather.domain.weather.reference.AlertSeverity

/**
 * Natural sound + vibration identity of each phenomenon. A notification channel freezes its sound and
 * vibration when it is first created, so every change of sound/pattern must bump [CHANNEL_VERSION].
 */
internal enum class AlertaEcSoundProfile(
    val key: String,
    val sound: Int,
    val vibration: LongArray,
    val highImportance: Boolean,
    /** Spanish name shown in Android's notification settings (one channel per phenomenon). */
    val label: String,
) {
    RAIN("rain", R.raw.alertaec_notice_rain, longArrayOf(0, 120, 90, 120, 90, 120), false, "Lluvia"),
    STORM("storm", R.raw.alertaec_notice_storm, longArrayOf(0, 600, 180, 220, 120, 220), false, "Tormenta y rayos"),
    HAIL("hail", R.raw.alertaec_tono_granizo, longArrayOf(0, 60, 40, 60, 40, 60, 40, 60, 40, 60), true, "Granizo"),
    WIND("wind", R.raw.alertaec_notice_wind, longArrayOf(0, 800, 300, 800), false, "Viento fuerte"),
    FOG("fog", R.raw.alertaec_tono_niebla, longArrayOf(0, 300, 300, 300), false, "Niebla y neblina"),
    SEISMIC("seismic", R.raw.alertaec_notice_seismic, longArrayOf(0, 100, 50, 100, 50, 100, 50, 700), true, "Sismo"),
    FLOOD_LANDSLIDE("flood_landslide", R.raw.alertaec_tono_inundacion_deslizamiento_grave, longArrayOf(0, 500, 200, 500), true, "Inundación"),
    VOLCANIC("volcanic", R.raw.alertaec_tono_actividad_volcanica, longArrayOf(0, 700, 250, 700), true, "Actividad volcánica"),
    CRITICAL("critical", R.raw.alertaec_tono_emergencia_critica, longArrayOf(0, 500, 200, 500, 200, 500), true, "Alerta crítica"),
    HEAVY_RAIN("heavy_rain", R.raw.alertaec_notice_heavy_rain, longArrayOf(0, 210, 110, 260), false, "Lluvia intensa"),
    CYCLONE("cyclone", R.raw.alertaec_notice_cyclone, longArrayOf(0, 240, 110, 285), false, "Ciclón tropical"),
    SNOW("snow", R.raw.alertaec_notice_snow, longArrayOf(0, 270, 110, 310), false, "Nieve"),
    TSUNAMI("tsunami", R.raw.alertaec_notice_tsunami, longArrayOf(0, 300, 110, 335), false, "Tsunami"),
    LANDSLIDE("landslide", R.raw.alertaec_notice_landslide, longArrayOf(0, 330, 110, 360), false, "Deslizamiento"),
    WILDFIRE("wildfire", R.raw.alertaec_notice_wildfire, longArrayOf(0, 360, 110, 385), false, "Incendio"),
    HEAT("heat", R.raw.alertaec_notice_heat, longArrayOf(0, 390, 110, 410), false, "Calor extremo"),
    COLD("cold", R.raw.alertaec_notice_cold, longArrayOf(0, 420, 110, 435), false, "Frío extremo"),
    ;

    val channelId: String get() = "alertaec_sound_${key}_$CHANNEL_VERSION"

    /** v6: a single channel per phenomenon; the app vibrates by itself when vibration is enabled. */
    val silentVibrationChannelId: String get() = channelId

    companion object {
        // v4: v3 rain channel could be created without its sound (system default tone), and phenomena
        // shared a single 180 ms vibration.
        // v5: the channel stores the tone by resource NAME (android.resource://pkg/raw/name). v4 stored the
        // numeric id, which shifts whenever raw resources change, leaving frozen channels on a wrong/missing tone.
        // v6: one channel per phenomenon with a Spanish name and high importance (v5 had a duplicate
        // "no vibration" twin of each channel, with the same name, and rain/storm/wind at default importance).
        const val CHANNEL_VERSION = "v7"

        fun forPhenomenon(phenomenon: AlertaEcPhenomenon): AlertaEcSoundProfile? = when (phenomenon) {
            AlertaEcPhenomenon.RAIN -> RAIN
            AlertaEcPhenomenon.HEAVY_RAIN -> HEAVY_RAIN
            AlertaEcPhenomenon.THUNDERSTORM -> STORM
            AlertaEcPhenomenon.TROPICAL_CYCLONE -> CYCLONE
            AlertaEcPhenomenon.HAIL -> HAIL
            AlertaEcPhenomenon.SNOW -> SNOW
            AlertaEcPhenomenon.STRONG_WIND -> WIND
            AlertaEcPhenomenon.FOG -> FOG
            AlertaEcPhenomenon.EARTHQUAKE -> SEISMIC
            AlertaEcPhenomenon.TSUNAMI -> TSUNAMI
            AlertaEcPhenomenon.FLOOD -> FLOOD_LANDSLIDE
            AlertaEcPhenomenon.LANDSLIDE -> LANDSLIDE
            AlertaEcPhenomenon.VOLCANIC_ACTIVITY -> VOLCANIC
            AlertaEcPhenomenon.WILDFIRE -> WILDFIRE
            AlertaEcPhenomenon.EXTREME_HEAT -> HEAT
            AlertaEcPhenomenon.EXTREME_COLD -> COLD
            else -> null
        }

        fun forChannel(channelId: String): AlertaEcSoundProfile? =
            entries.firstOrNull { it.channelId == channelId || it.silentVibrationChannelId == channelId }
    }
}

internal object AlertaEcNotificationAppearance {
    const val PRECIPITATION = "weather_precipitation"
    const val PRECIPITATION_IMMINENT = "weather_precipitation_v3"
    const val SEVERE = "weather_severe"
    const val EXTREME = "weather_extreme"

    val SOUND_RAIN = AlertaEcSoundProfile.RAIN.channelId
    val SOUND_STORM = AlertaEcSoundProfile.STORM.channelId
    val SOUND_HAIL = AlertaEcSoundProfile.HAIL.channelId
    val SOUND_WIND = AlertaEcSoundProfile.WIND.channelId
    val SOUND_SEISMIC = AlertaEcSoundProfile.SEISMIC.channelId
    val SOUND_FLOOD_LANDSLIDE = AlertaEcSoundProfile.FLOOD_LANDSLIDE.channelId
    val SOUND_VOLCANIC = AlertaEcSoundProfile.VOLCANIC.channelId
    val SOUND_CRITICAL = AlertaEcSoundProfile.CRITICAL.channelId
    val SOUND_RAIN_NO_VIBRATION = AlertaEcSoundProfile.RAIN.silentVibrationChannelId
    val SOUND_CRITICAL_NO_VIBRATION = AlertaEcSoundProfile.CRITICAL.silentVibrationChannelId
    const val VIBRATION_FORECAST = "alertaec_vibration_forecast_v1"
    const val VIBRATION_SEVERE = "alertaec_vibration_severe_v1"
    const val VIBRATION_EXTREME = "alertaec_vibration_extreme_v1"
    // Stable visual-only channels for the both-preferences-disabled case.
    const val SILENT_SEVERE = "alertaec_silent_severe_v1"
    const val SILENT_EXTREME = "alertaec_silent_extreme_v1"

    /** Channels of previous versions; deleted so Android settings only list the current ones. */
    val OBSOLETE_SOUND_CHANNELS = listOf("rain", "storm", "flood_landslide", "volcanic", "critical").flatMap {
        listOf("alertaec_sound_${it}_v3", "alertaec_sound_${it}_no_vibration_v3")
    } + AlertaEcSoundProfile.entries.flatMap {
        listOf("alertaec_sound_${it.key}_v4", "alertaec_sound_${it.key}_no_vibration_v4")
    } + AlertaEcSoundProfile.entries.flatMap {
        listOf("alertaec_sound_${it.key}_v5", "alertaec_sound_${it.key}_no_vibration_v5")
    }

    // Only official provider severity authorizes an intrusive channel.
    fun officialChannel(severity: AlertSeverity): String = when (severity) {
        AlertSeverity.EXTREME -> EXTREME
        AlertSeverity.SEVERE -> SEVERE
        else -> "forecast"
    }

    /** Official alerts play the sound of their phenomenon; extreme ones always use the critical tone. */
    fun officialSoundChannel(phenomenon: AlertaEcPhenomenon, severity: AlertSeverity): String? = when (severity) {
        AlertSeverity.EXTREME -> SOUND_CRITICAL
        AlertSeverity.SEVERE, AlertSeverity.MODERATE -> AlertaEcSoundProfile.forPhenomenon(phenomenon)?.channelId
        else -> null
    }

    fun eventSoundChannel(phenomenon: AlertaEcPhenomenon, severity: AlertaEcSeverity): String? =
        if (severity == AlertaEcSeverity.EMERGENCY) SOUND_CRITICAL
        else AlertaEcSoundProfile.forPhenomenon(phenomenon)?.channelId

    fun eventChannel(severity: AlertaEcSeverity): String = when (severity) {
        AlertaEcSeverity.EMERGENCY -> EXTREME
        AlertaEcSeverity.WATCH, AlertaEcSeverity.WARNING -> SEVERE
        else -> "forecast"
    }

    fun soundResource(channel: String): Int? = AlertaEcSoundProfile.forChannel(channel)?.sound

    /** Vibration of the phenomenon; also applied on the builder for Android < 8. */
    fun vibrationPattern(phenomenon: AlertaEcPhenomenon, severity: AlertaEcSeverity): LongArray =
        (if (severity == AlertaEcSeverity.EMERGENCY) AlertaEcSoundProfile.CRITICAL else AlertaEcSoundProfile.forPhenomenon(phenomenon))
            ?.vibration ?: longArrayOf(0, 180)

    /** Use a recognizable monochrome status-bar glyph for each supported phenomenon. */
    fun icon(phenomenon: AlertaEcPhenomenon): Int = when (phenomenon) {
        AlertaEcPhenomenon.RAIN,
        AlertaEcPhenomenon.HEAVY_RAIN -> R.drawable.ic_notification_rain
        AlertaEcPhenomenon.THUNDERSTORM,
        AlertaEcPhenomenon.TROPICAL_CYCLONE -> R.drawable.ic_notification_thunderstorm
        AlertaEcPhenomenon.HAIL,
        AlertaEcPhenomenon.SNOW -> R.drawable.ic_notification_weather
        AlertaEcPhenomenon.STRONG_WIND -> R.drawable.ic_notification_wind
        AlertaEcPhenomenon.FLOOD -> R.drawable.ic_notification_flood
        AlertaEcPhenomenon.LANDSLIDE -> R.drawable.ic_notification_landslide
        AlertaEcPhenomenon.EARTHQUAKE -> R.drawable.ic_notification_earthquake
        AlertaEcPhenomenon.VOLCANIC_ACTIVITY -> R.drawable.ic_notification_volcano
        AlertaEcPhenomenon.WILDFIRE -> R.drawable.ic_notification_wildfire
        AlertaEcPhenomenon.FOG,
        AlertaEcPhenomenon.EXTREME_HEAT,
        AlertaEcPhenomenon.EXTREME_COLD -> R.drawable.ic_notification_weather
        AlertaEcPhenomenon.TSUNAMI -> R.drawable.ic_notification_tsunami
        AlertaEcPhenomenon.OTHER -> R.drawable.ic_notification_alertaec
    }
}


internal enum class AlertaEcRainEpisodeState {
    NO_DATA, NO_RAIN, PROBABLE, IMMINENT, ACTIVE, PAUSE, RESUMED, FINISHED
}

internal data class AlertaEcRainDecision(
    val state: AlertaEcRainEpisodeState,
    val validUntilMillis: Long? = null,
    val windowMinutes: Int? = null,
    val transitionKey: String? = null,
) {
    val canNotifyPreventively: Boolean
        get() = state == AlertaEcRainEpisodeState.IMMINENT ||
            state == AlertaEcRainEpisodeState.RESUMED ||
            state == AlertaEcRainEpisodeState.ACTIVE
}

/** Pure interpretation of a minutely forecast; it never claims an observed ground event. */
internal object AlertaEcRainEpisodeEvaluator {
    private const val MAX_FIRST_SAMPLE_AGE_MILLIS = 30 * 60 * 1000L

    fun evaluate(samples: List<Minutely>, nowMillis: Long): AlertaEcRainDecision {
        if (samples.isEmpty()) return AlertaEcRainDecision(AlertaEcRainEpisodeState.NO_DATA)
        val cleaned = samples.map { sample ->
            val intensity = sample.precipitationIntensity?.inMillimeters
            if (sample.date.time <= 0L || sample.minuteInterval <= 0 ||
                (intensity != null && (!intensity.isFinite() || intensity < 0.0))
            ) return AlertaEcRainDecision(AlertaEcRainEpisodeState.NO_DATA)
            sample
        }
        if (cleaned.zipWithNext().any { (a, b) ->
                b.date.time <= a.date.time || b.date.time - a.date.time != a.minuteInterval * 60_000L
            }
        ) return AlertaEcRainDecision(AlertaEcRainEpisodeState.NO_DATA)

        val first = cleaned.first().date.time
        if (first > nowMillis + MAX_FIRST_SAMPLE_AGE_MILLIS ||
            nowMillis - first > MAX_FIRST_SAMPLE_AGE_MILLIS
        ) return AlertaEcRainDecision(AlertaEcRainEpisodeState.NO_DATA)

        val wet = cleaned.map { (it.precipitationIntensity?.inMillimeters ?: 0.0) > 0.0 }
        val currentIndex = cleaned.indexOfFirst { sample ->
            sample.date.time <= nowMillis && nowMillis < sample.endingDate.time
        }
        if (currentIndex < 0) {
            val ended = cleaned.last().endingDate.time <= nowMillis
            if (ended && wet.any { it }) {
                // The last sample boundary is the real episode end; keep this key
                // stable across repeated evaluations and leave terminal validity null.
                val finishedAt = cleaned.last().endingDate.time
                return AlertaEcRainDecision(
                    state = AlertaEcRainEpisodeState.FINISHED,
                    transitionKey = "${AlertaEcRainEpisodeState.FINISHED}:$finishedAt",
                )
            }
            return AlertaEcRainDecision(AlertaEcRainEpisodeState.NO_DATA)
        }

        val currentWet = wet[currentIndex]
        val previousWet = currentIndex > 0 && wet[currentIndex - 1]
        val previousDry = currentIndex > 0 && !wet[currentIndex - 1]
        val futureWetIndex = (currentIndex + 1 until cleaned.size).firstOrNull { wet[it] }
        val futureWet = futureWetIndex != null
        val priorWetBeforeDry = currentIndex >= 2 && wet.take(currentIndex - 1).any { it }
        val nextDry = currentIndex + 1 < cleaned.size && !wet[currentIndex + 1]
        val state = when {
            currentWet && previousDry && priorWetBeforeDry -> AlertaEcRainEpisodeState.RESUMED
            currentWet && nextDry -> AlertaEcRainEpisodeState.PAUSE
            currentWet -> AlertaEcRainEpisodeState.ACTIVE
            !currentWet && previousWet && futureWet -> AlertaEcRainEpisodeState.PAUSE
            !currentWet && previousWet && !futureWet -> AlertaEcRainEpisodeState.FINISHED
            futureWet -> {
                val start = cleaned[futureWetIndex!!].date.time
                if (start - nowMillis <= cleaned[futureWetIndex].minuteInterval * 60_000L) {
                    AlertaEcRainEpisodeState.IMMINENT
                } else {
                    AlertaEcRainEpisodeState.PROBABLE
                }
            }
            else -> AlertaEcRainEpisodeState.NO_RAIN
        }
        val transitionTime = when {
            state == AlertaEcRainEpisodeState.PAUSE || state == AlertaEcRainEpisodeState.FINISHED -> cleaned[currentIndex].date.time
            futureWetIndex != null -> cleaned[futureWetIndex].date.time
            else -> cleaned[currentIndex].date.time
        }
        return AlertaEcRainDecision(
            state = state,
            validUntilMillis = cleaned[currentIndex].endingDate.time,
            windowMinutes = if (futureWetIndex != null) {
                ((cleaned[futureWetIndex].date.time - nowMillis) / 60_000L).toInt().coerceAtLeast(0)
            } else 0,
            transitionKey = "$state:$transitionTime"
        )
    }

    fun transitionKeyAfter(previousState: AlertaEcRainEpisodeState?, decision: AlertaEcRainDecision): String? {
        if (decision.transitionKey == null) return null
        return if (previousState == AlertaEcRainEpisodeState.PAUSE && decision.canNotifyPreventively) {
            "${AlertaEcRainEpisodeState.RESUMED}:$decision.transitionKey"
        } else decision.transitionKey
    }

    fun stableEpisodeKey(
        previousState: AlertaEcRainEpisodeState?,
        previousEpisodeKey: String?,
        decision: AlertaEcRainDecision,
    ): String? {
        if (decision.transitionKey == null) return previousEpisodeKey
        return if (previousEpisodeKey != null && previousState != null &&
            previousState != AlertaEcRainEpisodeState.FINISHED &&
            previousState != AlertaEcRainEpisodeState.NO_DATA &&
            previousState != AlertaEcRainEpisodeState.NO_RAIN
        ) previousEpisodeKey else "EPISODE:${decision.transitionKey}"
    }

    fun stableNotificationTransitionKey(
        previousState: AlertaEcRainEpisodeState?,
        episodeKey: String?,
        previousTransitionKey: String?,
        decision: AlertaEcRainDecision,
    ): String? {
        if (!decision.canNotifyPreventively || episodeKey == null) return null
        if (previousState == AlertaEcRainEpisodeState.PAUSE) return "RESUMED:$episodeKey"
        return if (previousTransitionKey?.endsWith(episodeKey) == true) previousTransitionKey else episodeKey
    }
}
