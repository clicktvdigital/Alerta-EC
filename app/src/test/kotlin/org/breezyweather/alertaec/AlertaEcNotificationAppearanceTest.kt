package org.breezyweather.alertaec

import breezyweather.domain.weather.reference.AlertSeverity
import io.kotest.matchers.shouldBe
import org.breezyweather.R
import org.junit.jupiter.api.Test

class AlertaEcNotificationAppearanceTest {
    @Test
    fun notificationSmallIconMatchesTheWeatherPhenomenon() {
        val expected = mapOf(
            AlertaEcPhenomenon.RAIN to R.drawable.ic_notification_rain,
            AlertaEcPhenomenon.HEAVY_RAIN to R.drawable.ic_notification_rain,
            AlertaEcPhenomenon.THUNDERSTORM to R.drawable.ic_notification_thunderstorm,
            AlertaEcPhenomenon.TROPICAL_CYCLONE to R.drawable.ic_notification_thunderstorm,
            AlertaEcPhenomenon.HAIL to R.drawable.ic_notification_weather,
            AlertaEcPhenomenon.SNOW to R.drawable.ic_notification_weather,
            AlertaEcPhenomenon.STRONG_WIND to R.drawable.ic_notification_wind,
            AlertaEcPhenomenon.FLOOD to R.drawable.ic_notification_flood,
            AlertaEcPhenomenon.LANDSLIDE to R.drawable.ic_notification_landslide,
            AlertaEcPhenomenon.EARTHQUAKE to R.drawable.ic_notification_earthquake,
            AlertaEcPhenomenon.VOLCANIC_ACTIVITY to R.drawable.ic_notification_volcano,
            AlertaEcPhenomenon.WILDFIRE to R.drawable.ic_notification_wildfire,
            AlertaEcPhenomenon.FOG to R.drawable.ic_notification_weather,
            AlertaEcPhenomenon.EXTREME_HEAT to R.drawable.ic_notification_weather,
            AlertaEcPhenomenon.EXTREME_COLD to R.drawable.ic_notification_weather,
            AlertaEcPhenomenon.TSUNAMI to R.drawable.ic_notification_tsunami,
            AlertaEcPhenomenon.OTHER to R.drawable.ic_notification_alertaec,
        )
        expected.size shouldBe AlertaEcPhenomenon.entries.size
        expected.forEach { (phenomenon, icon) ->
            AlertaEcNotificationAppearance.icon(phenomenon) shouldBe icon
        }
    }

    @Test
    fun onlyOfficialSevereAndExtremeAlertsUseIntrusiveChannels() {
        AlertaEcNotificationAppearance.officialChannel(AlertSeverity.SEVERE) shouldBe AlertaEcNotificationAppearance.SEVERE
        AlertaEcNotificationAppearance.officialChannel(AlertSeverity.EXTREME) shouldBe AlertaEcNotificationAppearance.EXTREME
        for (severity in listOf(AlertSeverity.UNKNOWN, AlertSeverity.MINOR, AlertSeverity.MODERATE)) {
            AlertaEcNotificationAppearance.officialChannel(severity) shouldBe "forecast"
        }
    }

    @Test
    fun soundsRequireSupportedPhenomenonAndSeverity() {
        AlertaEcNotificationAppearance.officialSoundChannel(AlertaEcPhenomenon.FLOOD, AlertSeverity.SEVERE) shouldBe AlertaEcNotificationAppearance.SOUND_FLOOD_LANDSLIDE
        AlertaEcNotificationAppearance.officialSoundChannel(AlertaEcPhenomenon.RAIN, AlertSeverity.EXTREME) shouldBe AlertaEcNotificationAppearance.SOUND_CRITICAL
        AlertaEcNotificationAppearance.officialSoundChannel(AlertaEcPhenomenon.RAIN, AlertSeverity.MODERATE) shouldBe AlertaEcNotificationAppearance.SOUND_RAIN
        AlertaEcNotificationAppearance.officialSoundChannel(AlertaEcPhenomenon.RAIN, AlertSeverity.MINOR) shouldBe null
        AlertaEcNotificationAppearance.officialSoundChannel(AlertaEcPhenomenon.OTHER, AlertSeverity.SEVERE) shouldBe null
        AlertaEcNotificationAppearance.eventSoundChannel(AlertaEcPhenomenon.RAIN, AlertaEcSeverity.INFORMATION) shouldBe AlertaEcNotificationAppearance.SOUND_RAIN
        AlertaEcNotificationAppearance.soundResource("unknown") shouldBe null
    }

    @Test
    fun eachPhenomenonHasItsOwnSoundAndVibration() {
        AlertaEcNotificationAppearance.eventSoundChannel(AlertaEcPhenomenon.HAIL, AlertaEcSeverity.WARNING) shouldBe AlertaEcNotificationAppearance.SOUND_HAIL
        AlertaEcNotificationAppearance.eventSoundChannel(AlertaEcPhenomenon.STRONG_WIND, AlertaEcSeverity.WATCH) shouldBe AlertaEcNotificationAppearance.SOUND_WIND
        AlertaEcNotificationAppearance.eventSoundChannel(AlertaEcPhenomenon.THUNDERSTORM, AlertaEcSeverity.WARNING) shouldBe AlertaEcNotificationAppearance.SOUND_STORM
        AlertaEcNotificationAppearance.eventSoundChannel(AlertaEcPhenomenon.HAIL, AlertaEcSeverity.EMERGENCY) shouldBe AlertaEcNotificationAppearance.SOUND_CRITICAL
        AlertaEcNotificationAppearance.soundResource(AlertaEcNotificationAppearance.SOUND_HAIL) shouldBe R.raw.alertaec_tono_granizo
        AlertaEcNotificationAppearance.soundResource(AlertaEcSoundProfile.RAIN.silentVibrationChannelId) shouldBe R.raw.alertaec_notice_rain
        val supported = AlertaEcPhenomenon.entries.filter { it != AlertaEcPhenomenon.OTHER }
        val profiles = supported.map { requireNotNull(AlertaEcSoundProfile.forPhenomenon(it)) }
        profiles.map { it.sound }.distinct().size shouldBe supported.size
        profiles.map { it.channelId }.distinct().size shouldBe supported.size
        val patterns = AlertaEcSoundProfile.entries.map { it.vibration.toList() }
        patterns.distinct().size shouldBe patterns.size
        AlertaEcSoundProfile.entries.all { it.channelId.endsWith("_v7") } shouldBe true
        // v6: one channel per phenomenon, no duplicate "no vibration" twin, distinct Spanish names.
        AlertaEcSoundProfile.entries.all { it.silentVibrationChannelId == it.channelId } shouldBe true
        AlertaEcSoundProfile.entries.map { it.label }.distinct().size shouldBe AlertaEcSoundProfile.entries.size
        AlertaEcNotificationAppearance.eventSoundChannel(AlertaEcPhenomenon.FOG, AlertaEcSeverity.WATCH) shouldBe
            AlertaEcSoundProfile.FOG.channelId
        AlertaEcNotificationAppearance.soundResource(AlertaEcSoundProfile.FOG.channelId) shouldBe R.raw.alertaec_tono_niebla
        AlertaEcNotificationAppearance.OBSOLETE_SOUND_CHANNELS.none { id ->
            AlertaEcSoundProfile.entries.any { it.channelId == id || it.silentVibrationChannelId == id }
        } shouldBe true
    }

    @Test
    fun soundOffDoesNotSilenceEnabledVibration() {
        org.breezyweather.remoteviews.Notifications.shouldSetSilent(false, true) shouldBe false
        org.breezyweather.remoteviews.Notifications.shouldSetSilent(false, false) shouldBe true
        org.breezyweather.remoteviews.Notifications.shouldSetSilent(true, true, quietUpdate = true) shouldBe true
    }

    @Test
    fun selectedEmergencyChannelIsIndependentFromForecast() {
        org.breezyweather.remoteviews.Notifications.selectChannel(true, true, AlertaEcNotificationAppearance.SOUND_CRITICAL, "forecast") shouldBe AlertaEcNotificationAppearance.SOUND_CRITICAL
        org.breezyweather.remoteviews.Notifications.selectChannel(false, true, null, "forecast") shouldBe AlertaEcNotificationAppearance.VIBRATION_FORECAST
        org.breezyweather.remoteviews.Notifications.selectChannel(false, false, null, "forecast") shouldBe "forecast"
        org.breezyweather.remoteviews.Notifications.selectChannel(true, false, AlertaEcNotificationAppearance.SOUND_RAIN, "forecast") shouldBe AlertaEcNotificationAppearance.SOUND_RAIN_NO_VIBRATION
        org.breezyweather.remoteviews.Notifications.selectChannel(true, true, null, "forecast") shouldBe AlertaEcNotificationAppearance.VIBRATION_FORECAST

        org.breezyweather.remoteviews.Notifications.shouldPostToChannel(true, true, 0, false) shouldBe false
        org.breezyweather.remoteviews.Notifications.shouldPostToChannel(true, true, 4, false) shouldBe true
        org.breezyweather.remoteviews.Notifications.shouldPostToChannel(true, true, 4, true) shouldBe false
        org.breezyweather.remoteviews.Notifications.shouldPostToChannel(false, true, 4, false) shouldBe false
    }


    @Test
    fun allPreferenceCombinationsPreserveTheRequestedAlertBehavior() {
        val sound = AlertaEcNotificationAppearance.SOUND_CRITICAL
        val fallback = AlertaEcNotificationAppearance.EXTREME

        org.breezyweather.remoteviews.Notifications.selectChannel(true, true, sound, fallback) shouldBe sound
        org.breezyweather.remoteviews.Notifications.selectChannel(true, false, sound, fallback) shouldBe AlertaEcNotificationAppearance.SOUND_CRITICAL_NO_VIBRATION
        org.breezyweather.remoteviews.Notifications.selectChannel(false, true, sound, fallback) shouldBe AlertaEcNotificationAppearance.VIBRATION_EXTREME
        org.breezyweather.remoteviews.Notifications.selectChannel(false, false, sound, fallback) shouldBe AlertaEcNotificationAppearance.SILENT_EXTREME
    }

    @Test
    fun silentEmergencyStillHonorsTheLogicalExtremeChannelBlock() {
        val selected = org.breezyweather.remoteviews.Notifications.selectChannel(
            soundEnabled = false,
            vibrationEnabled = false,
            soundChannel = AlertaEcNotificationAppearance.SOUND_CRITICAL,
            fallbackChannel = AlertaEcNotificationAppearance.EXTREME,
        )

        selected shouldBe AlertaEcNotificationAppearance.SILENT_EXTREME
        org.breezyweather.remoteviews.Notifications.logicalCategory(selected) shouldBe AlertaEcNotificationAppearance.EXTREME
        org.breezyweather.remoteviews.Notifications.shouldPostToChannel(true, true, 4, channelBlocked = true) shouldBe false
    }

    @Test
    fun genericStormDoesNotInventLightning() {
        AlertaEcWeatherAdapter.phenomenonFromText("Tormenta tropical") shouldBe AlertaEcPhenomenon.OTHER
        AlertaEcWeatherAdapter.phenomenonFromText("Tormenta eléctrica con lluvia") shouldBe AlertaEcPhenomenon.THUNDERSTORM
        AlertaEcWeatherAdapter.phenomenonFromText("Strong wind warning") shouldBe AlertaEcPhenomenon.STRONG_WIND
        AlertaEcWeatherAdapter.phenomenonFromText("Rain advisory") shouldBe AlertaEcPhenomenon.RAIN
    }
}
