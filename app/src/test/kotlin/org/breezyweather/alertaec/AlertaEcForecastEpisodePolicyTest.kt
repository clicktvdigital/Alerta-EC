package org.breezyweather.alertaec

import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class AlertaEcForecastEpisodePolicyTest {
    private val now = 1_800_000_000_000L
    private val hour = 3_600_000L

    private data class Item(val id: String, val phenomenon: AlertaEcPhenomenon, val severity: AlertaEcSeverity, val start: Long)

    private fun reps(items: List<Item>) = AlertaEcForecastEpisodePolicy.representatives(
        items,
        phenomenon = { it.phenomenon },
        severity = { it.severity },
        startMillis = { it.start },
    )

    @Test
    fun fiveRainyHoursAreOneRepresentative() {
        val items = (0 until 5).map {
            Item("h$it", AlertaEcPhenomenon.RAIN, AlertaEcSeverity.ADVISORY, now + it * hour)
        }
        reps(items).map { it.id } shouldContainExactly listOf("h0")
    }

    @Test
    fun rainHeavyRainAndThunderShareOneFamilyAndTheMostSevereWins() {
        val items = listOf(
            Item("rain", AlertaEcPhenomenon.RAIN, AlertaEcSeverity.ADVISORY, now),
            Item("storm", AlertaEcPhenomenon.THUNDERSTORM, AlertaEcSeverity.ADVISORY, now + hour),
            Item("heavy", AlertaEcPhenomenon.HEAVY_RAIN, AlertaEcSeverity.WATCH, now + 2 * hour),
            Item("fog", AlertaEcPhenomenon.FOG, AlertaEcSeverity.ADVISORY, now),
        )
        reps(items).map { it.id } shouldContainExactly listOf("heavy", "fog")
    }

    @Test
    fun anOpenEpisodeIsNotNotifiedAgainUnlessSeverityRises() {
        val records = AlertaEcForecastEpisodePolicy.markNotified(emptyList(), "PRECIPITATION", AlertaEcSeverity.ADVISORY, now)
        val record = records.single()
        AlertaEcForecastEpisodePolicy.shouldNotify(record, AlertaEcSeverity.ADVISORY, now + 5 * 60_000L) shouldBe false
        AlertaEcForecastEpisodePolicy.shouldNotify(record, AlertaEcSeverity.WATCH, now + 5 * 60_000L) shouldBe true
        AlertaEcForecastEpisodePolicy.shouldNotify(null, AlertaEcSeverity.ADVISORY, now) shouldBe true
    }

    @Test
    fun updatesEveryFiveMinutesKeepTheEpisodeOpenForHours() {
        var records = AlertaEcForecastEpisodePolicy.markNotified(emptyList(), "PRECIPITATION", AlertaEcSeverity.ADVISORY, now)
        var t = now
        repeat(12 * 6) { // six hours of 5-minute updates that still see rain
            t += 5 * 60_000L
            AlertaEcForecastEpisodePolicy.shouldNotify(records.single(), AlertaEcSeverity.ADVISORY, t) shouldBe false
            records = AlertaEcForecastEpisodePolicy.touch(records, setOf("PRECIPITATION"), t)
        }
    }

    @Test
    fun theEpisodeClosesAfterTheGapWithoutRain() {
        val records = AlertaEcForecastEpisodePolicy.markNotified(emptyList(), "PRECIPITATION", AlertaEcSeverity.ADVISORY, now)
        val later = now + AlertaEcForecastEpisodePolicy.EPISODE_GAP_MILLIS
        // Not seen meanwhile: touching after the gap must not revive it.
        val touched = AlertaEcForecastEpisodePolicy.touch(records, setOf("PRECIPITATION"), later)
        AlertaEcForecastEpisodePolicy.shouldNotify(touched.single(), AlertaEcSeverity.ADVISORY, later) shouldBe true
    }

    @Test
    fun aClockGoingBackwardsDoesNotReopen() {
        val record = AlertaEcForecastEpisodePolicy.markNotified(emptyList(), "PRECIPITATION", AlertaEcSeverity.ADVISORY, now).single()
        AlertaEcForecastEpisodePolicy.shouldNotify(record, AlertaEcSeverity.ADVISORY, now - hour) shouldBe false
    }

    @Test
    fun escalationIsKeptWhileOpen() {
        var records = AlertaEcForecastEpisodePolicy.markNotified(emptyList(), "PRECIPITATION", AlertaEcSeverity.WATCH, now)
        records = AlertaEcForecastEpisodePolicy.markNotified(records, "PRECIPITATION", AlertaEcSeverity.ADVISORY, now + hour)
        records.single().severity shouldBe AlertaEcSeverity.WATCH
    }

    @Test
    fun encodeDecodeRoundTripAndSkipsGarbage() {
        val records = listOf(
            AlertaEcForecastEpisodePolicy.Record("PRECIPITATION", AlertaEcSeverity.WATCH, now, now + 1),
            AlertaEcForecastEpisodePolicy.Record("FOG", AlertaEcSeverity.ADVISORY, now, now),
        )
        val encoded = AlertaEcForecastEpisodePolicy.encode(records)
        AlertaEcForecastEpisodePolicy.decode(encoded) shouldBe records
        AlertaEcForecastEpisodePolicy.decode("$encoded\nbroken|line\nX|NOPE|1|2") shouldBe records
        AlertaEcForecastEpisodePolicy.decode(null) shouldBe emptyList()
    }
}
