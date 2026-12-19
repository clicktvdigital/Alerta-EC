package org.breezyweather.ui.theme.weatherView

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals

class HomeAnimationPolicyTest {
    @Test
    fun unconfirmedPrecipitationAndLightningUseNeutralCloudBackground() {
        listOf(WeatherView.WEATHER_KIND_RAINY, WeatherView.WEATHER_KIND_SLEET,
            WeatherView.WEATHER_KIND_HAIL, WeatherView.WEATHER_KIND_SNOW,
            WeatherView.WEATHER_KIND_THUNDERSTORM, WeatherView.WEATHER_KIND_THUNDER).forEach {
            assertEquals(WeatherView.WEATHER_KIND_CLOUDY, WeatherViewController.homeAnimationKind(it))
        }
    }

    @Test
    fun clearAndFogBackgroundsRemainAvailable() {
        listOf(WeatherView.WEATHER_KIND_CLEAR, WeatherView.WEATHER_KIND_FOG).forEach {
            assertEquals(it, WeatherViewController.homeAnimationKind(it))
        }
    }
}
