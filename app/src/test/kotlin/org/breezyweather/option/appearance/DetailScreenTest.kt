package org.breezyweather.option.appearance

import breezyweather.domain.location.model.Location
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import org.breezyweather.R
import org.breezyweather.common.options.appearance.DetailScreen
import org.junit.jupiter.api.Test

class DetailScreenTest {
    @Test
    fun nullWeatherDoesNotExposeDataDependentCharts() {
        val entries = DetailScreen.toDetailScreenList(Location())

        entries shouldContain DetailScreen.TAG_CONDITIONS
        entries shouldContain DetailScreen.TAG_PRECIPITATION
        entries shouldContain DetailScreen.TAG_SUN_MOON
        entries shouldNotContain DetailScreen.TAG_FEELS_LIKE
        entries shouldNotContain DetailScreen.TAG_WIND
        entries shouldNotContain DetailScreen.TAG_AIR_QUALITY
    }

    @Test
    fun feelsLikeHasItsOwnLabelAndCanBeSerialized() {
        DetailScreen.TAG_FEELS_LIKE.nameId shouldBe R.string.temperature_feels_like
        DetailScreen.toValue(listOf(DetailScreen.TAG_FEELS_LIKE)) shouldBe "feels_like"
    }
}
