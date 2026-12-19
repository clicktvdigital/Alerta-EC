package org.breezyweather.alertaec.accessibility

import io.kotest.matchers.shouldBe
import org.breezyweather.alertaec.AlertaEcEvent
import org.breezyweather.alertaec.AlertaEcEventState
import org.breezyweather.alertaec.AlertaEcPhenomenon
import org.breezyweather.alertaec.AlertaEcSeverity
import java.time.Instant
import org.junit.jupiter.api.Test

class AlertVoicePolicyTest {
    private val now = 1_800_000_000_000L

    @Test
    fun `new accepted active warning is allowed`() {
        AlertVoicePolicy.mayReadAutomatically(event(), now, state()) shouldBe true
    }

    @Test
    fun `informational and advisory alerts are not read automatically`() {
        AlertVoicePolicy.mayReadAutomatically(event(AlertaEcSeverity.INFORMATION), now, state()) shouldBe false
        AlertVoicePolicy.mayReadAutomatically(event(AlertaEcSeverity.ADVISORY), now, state()) shouldBe false
    }

    @Test
    fun `repeated queued or unaccepted alerts are rejected`() {
        AlertVoicePolicy.mayReadAutomatically(event(), now, state(isNewEvent = false)) shouldBe false
        AlertVoicePolicy.mayReadAutomatically(event(), now, state(hasBacklog = true)) shouldBe false
        AlertVoicePolicy.mayReadAutomatically(event(), now, state(notificationAccepted = false)) shouldBe false
    }

    @Test
    fun `expired missing and not-yet-started events are rejected`() {
        AlertVoicePolicy.mayReadAutomatically(event(endTimeMillis = now), now, state()) shouldBe false
        AlertVoicePolicy.mayReadAutomatically(event(endTimeMillis = null), now, state()) shouldBe false
        AlertVoicePolicy.mayReadAutomatically(event(startTimeMillis = now + 1_000), now, state()) shouldBe false
    }

    @Test
    fun `foreground dnd and volume gates are required`() {
        listOf(state(activityResumed = false), state(activityHasFocus = false), state(dndAllowsAlerts = false), state(notificationVolume = 0)).forEach {
            AlertVoicePolicy.mayReadAutomatically(event(), now, it) shouldBe false
        }
    }



    @Test
    fun `accepted event gate requires watch and a currently active interval`() {
        val acceptedNow = Instant.ofEpochMilli(now)
        AlertVoicePolicy.isEligibleForAutomaticVoice(acceptedEvent(), acceptedNow) shouldBe true
        AlertVoicePolicy.isEligibleForAutomaticVoice(acceptedEvent(AlertaEcSeverity.ADVISORY), acceptedNow) shouldBe false
        AlertVoicePolicy.isEligibleForAutomaticVoice(acceptedEvent(end = acceptedNow), acceptedNow) shouldBe false
        AlertVoicePolicy.isEligibleForAutomaticVoice(acceptedEvent(start = Instant.EPOCH), acceptedNow) shouldBe false
    }

    private fun acceptedEvent(
        severity: AlertaEcSeverity = AlertaEcSeverity.WARNING,
        start: Instant = Instant.ofEpochMilli(now - 1_000),
        end: Instant = Instant.ofEpochMilli(now + 60_000),
    ) = AcceptedAlertEvent(
        producerEventId = "v1-0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
        origin = AcceptedAlertEvent.Origin.FORECAST,
        phenomenon = AlertaEcPhenomenon.THUNDERSTORM,
        severity = severity,
        start = start,
        end = end,
        acceptanceEvidence = AcceptedAlertEvent.AcceptanceEvidence.NOTIFICATION_ACCEPTED_WITHOUT_BACKLOG,
    )

    private fun event(severity: AlertaEcSeverity = AlertaEcSeverity.WARNING, startTimeMillis: Long = now - 1_000, endTimeMillis: Long? = now + 60_000) = AlertaEcEvent(
        id = "voice-event", phenomenon = AlertaEcPhenomenon.THUNDERSTORM, state = AlertaEcEventState.FORECAST,
        severity = severity, headline = "Tormenta", startTimeMillis = startTimeMillis, endTimeMillis = endTimeMillis
    )

    private fun state(isNewEvent: Boolean = true, notificationAccepted: Boolean = true, hasBacklog: Boolean = false,
        activityResumed: Boolean = true, activityHasFocus: Boolean = true, pushEnabled: Boolean = true,
        soundEnabled: Boolean = true, voiceEnabled: Boolean = true, dndAllowsAlerts: Boolean = true,
        notificationVolume: Int = 5, deviceUnlocked: Boolean = true, audioModeNormal: Boolean = true,
        musicInactive: Boolean = true, audioFocusAvailable: Boolean = true, readingInProgress: Boolean = false) =
        AlertVoicePolicy.AutomaticReadState(isNewEvent, notificationAccepted, hasBacklog, activityResumed, activityHasFocus,
            pushEnabled, soundEnabled, voiceEnabled, dndAllowsAlerts, notificationVolume, deviceUnlocked,
            audioModeNormal, musicInactive, audioFocusAvailable, readingInProgress)

    @Test
    fun `concise speech says only whole degrees and the recommendation`() {
        AlertVoicePolicy.conciseSpeech(AlertaEcPhenomenon.RAIN, 14, 14.4) shouldBe
            "14 grados. Lleva chompa. Lleva paraguas o impermeable. Si conduces, hazlo con precaución."
        AlertVoicePolicy.conciseSpeech(AlertaEcPhenomenon.EXTREME_HEAT, 30, 30.2) shouldBe
            "30 grados. Usa ropa ligera y toma agua. Busca un lugar fresco y ventilado."
        AlertVoicePolicy.conciseSpeech(AlertaEcPhenomenon.EXTREME_HEAT, 30, 30.2,
            nowMillis = Instant.parse("2026-12-18T17:00:00Z").toEpochMilli(),
            timeZone = java.util.TimeZone.getTimeZone("America/Guayaquil")) shouldBe
            "30 grados. Usa ropa ligera y toma agua. Busca sombra."
        AlertVoicePolicy.conciseSpeech(AlertaEcPhenomenon.OTHER, null, null) shouldBe ""
        AlertVoicePolicy.conciseSpeech(AlertaEcPhenomenon.FOG, 1, 1.0).startsWith("1 grado.") shouldBe true
    }
    @org.junit.jupiter.api.Test
    fun uvSpeechUsesLocalDaytime() {
        val zone = java.util.TimeZone.getTimeZone("America/Guayaquil")
        fun speech(at: String) = AlertVoicePolicy.conciseSpeech(
            phenomenon = org.breezyweather.alertaec.AlertaEcPhenomenon.OTHER,
            degrees = 22, celsius = 22.0, uvIndex = 8.0,
            nowMillis = java.time.Instant.parse(at).toEpochMilli(), timeZone = zone
        )
        org.junit.jupiter.api.Assertions.assertTrue(speech("2026-12-18T17:00:00Z").contains("Índice UV"))
        org.junit.jupiter.api.Assertions.assertFalse(speech("2026-12-19T00:00:00Z").contains("Índice UV"))
    }
    @org.junit.jupiter.api.Test
    fun mildNightSuggestsLightJacketInsteadOfDaytimeClothing() {
        val speech = AlertVoicePolicy.conciseSpeech(
            phenomenon = org.breezyweather.alertaec.AlertaEcPhenomenon.OTHER,
            degrees = 19, celsius = 19.0,
            nowMillis = java.time.Instant.parse("2026-12-19T00:00:00Z").toEpochMilli(),
            timeZone = java.util.TimeZone.getTimeZone("America/Guayaquil"),
        )
        org.junit.jupiter.api.Assertions.assertTrue(speech.contains("chompa ligera"))
    }
}
