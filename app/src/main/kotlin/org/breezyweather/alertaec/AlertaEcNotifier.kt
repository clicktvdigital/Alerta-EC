package org.breezyweather.alertaec

import android.app.PendingIntent
import android.content.Context
import androidx.core.app.NotificationCompat
import breezyweather.domain.location.model.Location
import org.breezyweather.R
import org.breezyweather.common.extensions.notificationBuilder
import org.breezyweather.common.extensions.notify
import org.breezyweather.common.utils.helpers.IntentHelper
import org.breezyweather.domain.settings.SettingsManager
import org.breezyweather.common.extensions.formatMeasure
import org.breezyweather.unit.formatting.UnitWidth
import org.breezyweather.unit.temperature.Temperature.Companion.celsius
import org.breezyweather.unit.temperature.TemperatureUnit
import kotlin.math.roundToInt

object AlertaEcNotifier {

    private const val ID_BASE = 5000
    private const val ID_RANGE = 1000

    internal fun checkAndNotify(context: Context, location: Location, nowMillis: Long = System.currentTimeMillis(), fromQueueWorker: Boolean = false): NotificationPostResult? {
        // OFFICIAL_EVENT ya se envía desde remoteviews.Notifications.
        val eligible = AlertaEcWeatherAdapter.fromLocation(location, nowMillis)
            .filter { AlertaEcNotificationPolicy.shouldNotify(it, nowMillis) }
        // Hourly events carry the hour in their id: without this, every hour of one rain episode (and every
        // re-classification of the same hour) was a "new" event and was notified again.
        val events = AlertaEcForecastEpisodeStore.notifiable(context, location.formattedId, eligible, nowMillis)

        AlertaEcNotificationQueueStore.saveLocation(context, location.formattedId)
        val newEvents = AlertaEcEventDeduplicator.filterNewEvents(context, events)
        val priority = AlertaEcNotificationQueuePolicy.priority(newEvents)
        if (SettingsManager.getInstance(context).isAlertPushEnabled) {
            priority.forEach { event ->
                if (AlertaEcEventClaims.tryClaim(event.id)) {
                    var phase = NotificationPostPhase.NOT_INVOKED
                    var resultResolved = false
                    try {
                        val result = postInformationalNotification(
                            canNotifyEvent = { canNotifyEvent(context, location, event) },
                            poster = { onNotifyInvoked ->
                                sendNotification(context, location, event, nowMillis, onNotifyInvoked)
                            },
                            onPostReturned = {
                                try {
                                    AlertaEcEventDeduplicator.markNotified(context, event)
                                    AlertaEcForecastEpisodeStore.markNotified(context, location.formattedId, event, nowMillis)
                                    NotificationBookkeepingResult.COMPLETED
                                } catch (_: RuntimeException) {
                                    NotificationBookkeepingResult.FAILED
                                }
                            },
                            onPhaseChanged = { phase = it },
                        )
                        AlertaEcEventClaims.resolve(event.id, result)
                        resultResolved = true
                    } finally {
                        if (!resultResolved) {
                            if (phase == NotificationPostPhase.NOT_INVOKED) {
                                AlertaEcEventClaims.release(event.id)
                            } else {
                                AlertaEcEventClaims.retainUncertain(event.id)
                            }
                        }
                    }
                }
            }
        }

        val informational = AlertaEcNotificationQueuePolicy.informational(newEvents, nowMillis)
        AlertaEcNotificationQueueStore.enqueue(context, informational.map { it.id })
        AlertaEcNotificationQueueStore.nextValid(context, events, nowMillis)
        if (!SettingsManager.getInstance(context).isAlertPushEnabled) {
            return AlertaEcNotificationQueueStore.pending(context).takeIf { it.isNotEmpty() }
                ?.let { NotificationPostResult.BLOCKED }
        }
        if (!AlertaEcNotificationQueuePolicy.canShowNext(
                AlertaEcNotificationQueueStore.lastShownAt(context), nowMillis
            )
        ) return null

        val result = AlertaEcNotificationQueueStore.nextValid(context, events, nowMillis)?.let { event ->
            if (!AlertaEcEventClaims.tryClaim(event.id)) return@let null
            var phase = NotificationPostPhase.NOT_INVOKED
            var resultResolved = false
            try {
                postInformationalNotification(
                    canNotifyEvent = { canNotifyEvent(context, location, event) },
                    poster = { onNotifyInvoked ->
                        sendNotification(context, location, event, nowMillis, onNotifyInvoked)
                    },
                    onPostReturned = {
                        bookkeepInformationalNotification(
                            {
                                AlertaEcEventDeduplicator.markNotified(context, event)
                                AlertaEcForecastEpisodeStore.markNotified(context, location.formattedId, event, nowMillis)
                            },
                            { AlertaEcNotificationQueueStore.remove(context, event.id) },
                            { AlertaEcNotificationQueueStore.markShown(context, nowMillis) },
                        )
                    },
                    onPhaseChanged = { phase = it },
                ).also {
                    AlertaEcEventClaims.resolve(event.id, it)
                    resultResolved = true
                }
            } finally {
                if (!resultResolved) {
                    if (phase == NotificationPostPhase.NOT_INVOKED) {
                        AlertaEcEventClaims.release(event.id)
                    } else {
                        AlertaEcEventClaims.retainUncertain(event.id)
                    }
                }
            }
        }
        if (!fromQueueWorker) {
            AlertaEcNotificationQueueScheduler.scheduleContinuation(
                context, result, appendToChain = false, nowMillis = nowMillis
            )
        }
        return result
    }

    private fun canNotifyEvent(context: Context, location: Location, event: AlertaEcEvent): Boolean {
        // Revalidación de solo lectura después del claim y antes del preflight.
        if (!AlertaEcEventDeduplicator.isStillUnnotified(
                event.id,
                AlertaEcEventDeduplicator.notifiedEventIds(context),
            )
        ) return false
        if (!AlertaEcForecastEpisodeStore.isStillNotifiable(
                context, location.formattedId, event, System.currentTimeMillis()
            )
        ) return false
        // Revalida justo antes de publicar: si el evento caducó, el claim se libera
        // y no se llama a notify.
        if (!AlertaEcNotificationPolicy.shouldNotify(event, System.currentTimeMillis())) return false
        val settings = SettingsManager.getInstance(context)
        val requested = org.breezyweather.remoteviews.Notifications.selectChannel(
            settings.isAlertSoundEnabled,
            settings.isAlertVibrationEnabled,
            AlertaEcNotificationAppearance.eventSoundChannel(event.phenomenon, event.severity),
            AlertaEcNotificationAppearance.eventChannel(event.severity)
        )
        val channel = org.breezyweather.remoteviews.Notifications.weatherChannel(context, requested)
        return org.breezyweather.remoteviews.Notifications.canPostToChannel(context, channel, AlertaEcNotificationAppearance.eventChannel(event.severity))
    }


    private fun sendNotification(
        context: Context,
        location: Location,
        event: AlertaEcEvent,
        nowMillis: Long,
        onNotifyInvoked: () -> Unit,
    ) {
        val notificationId = if (
            event.severity == AlertaEcSeverity.INFORMATION ||
            event.severity == AlertaEcSeverity.ADVISORY
        ) {
            ID_BASE
        } else {
            ID_BASE + 1 + ((event.id.hashCode() and Int.MAX_VALUE) % (ID_RANGE - 1))
        }
        val stateLabel = AlertaEcNotificationPolicy.stateLabel(event.state)
        val settings = SettingsManager.getInstance(context)
        val temperatureUnit = settings.getTemperatureUnit(context)

        val interval = event.startTimeMillis?.let {
            if (event.state == AlertaEcEventState.FORECAST) {
                AlertaEcNotificationText.hourlyPeriod(it, nowMillis, location.timeZone)
            } else {
                AlertaEcNotificationText.interval(it, nowMillis, location.timeZone)
            }
        } ?: "Hora no disponible"
        val temperatureText = event.temperatureCelsius?.takeIf { it.isFinite() }?.let {
            "Temp. ${it.celsius.formatMeasure(context, temperatureUnit, unitWidth = UnitWidth.NARROW)}"
        } ?: "Temp. —"
        val compact = listOfNotNull(
            temperatureText,
            AlertaEcNotificationText.probabilityPercent(event.precipitationProbabilityPercent?.toDouble()),
            AlertaEcNotificationText.accumulationMm(event.precipitationAccumulationMm)
        ).joinToString(" · ")
        val locationLabel = event.locationName?.takeIf { it.isNotBlank() } ?: "Ubicación no disponible"
        val details = buildList {
            add(locationLabel)
            add("$stateLabel · ${event.headline}")
            add("$interval · $compact")
            event.feelsLikeCelsius?.takeIf { it.isFinite() }?.let {
                add("Sensación térmica: ${it.celsius.formatMeasure(context, temperatureUnit, unitWidth = UnitWidth.NARROW)}")
            }
            event.windSpeedKmh?.let { add(String.format("viento %.0f km/h", it)) }
            event.windSpeedKmh?.let { add(String.format("%.1f m/s", it / 3.6)) }
            event.windGustKmh?.let { add(String.format("ráfagas %.0f km/h", it)) }
            event.windDirectionDegrees?.let { add("viento desde ${windDirection(it)} ($it°)") }
            event.humidityPercent?.let { add("humedad $it%") }
            event.pressureHpa?.let { add(String.format("presión %.0f hPa", it)) }
            event.visibilityKm?.let { add(String.format("visibilidad %.1f km", it)) }
            event.sourceName?.let { add("Fuente: $it") }
            event.updatedAtMillis?.let {
                val updatedTime = java.text.DateFormat.getDateTimeInstance(
                    java.text.DateFormat.SHORT,
                    java.text.DateFormat.SHORT
                ).apply {
                    timeZone = location.timeZone
                }.format(java.util.Date(it))
                add(context.getString(R.string.alertaec_hourly_acquired_at, updatedTime))
            }
        }.joinToString("\n")

        // Keep the collapsed title stable and short; the location is the first expanded line.
        val title = "ALERTA EC"
        val advice = AlertaEcRecommendations.forEvent(event)
        val content = listOfNotNull(
            details.ifBlank { event.description ?: event.phenomenon.spokenName },
            advice.takeIf { event.state != AlertaEcEventState.OFFICIAL_EVENT }?.let { "Consejo preventivo: $it" }
        ).joinToString("\n")

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            IntentHelper.buildMainActivityIntent(location),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        // One sound/voice per update cycle (emergencies always sound); the rest are posted silently.
        val audible = AlertaEcAudibleGate.claim(context, priority = event.severity == AlertaEcSeverity.EMERGENCY)
        val requestedChannel = org.breezyweather.remoteviews.Notifications.selectChannel(
            settings.isAlertSoundEnabled,
            settings.isAlertVibrationEnabled,
            AlertaEcNotificationAppearance.eventSoundChannel(event.phenomenon, event.severity),
            AlertaEcNotificationAppearance.eventChannel(event.severity)
        )
        val notification = context.notificationBuilder(
            org.breezyweather.remoteviews.Notifications.weatherChannel(context, requestedChannel)
        ).apply {
            setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            setSmallIcon(AlertaEcNotificationAppearance.icon(event.phenomenon))
            setContentTitle(title)
            setSubText(interval)
            setContentText(compact)
            setStyle(NotificationCompat.BigTextStyle().bigText(content))
            setAutoCancel(true)
            setOnlyAlertOnce(true)
            if (!audible) setSilent(true)
            // Android < 8 ignores channels: apply the phenomenon sound and vibration on the builder.
            if (settings.isAlertVibrationEnabled) {
                setVibrate(AlertaEcNotificationAppearance.vibrationPattern(event.phenomenon, event.severity))
            }
            if (settings.isAlertSoundEnabled) {
                AlertaEcNotificationAppearance.eventSoundChannel(event.phenomenon, event.severity)
                    ?.let(AlertaEcNotificationAppearance::soundResource)
                    ?.let { setSound(org.breezyweather.remoteviews.Notifications.alertaEcSoundUri(context, it)) }
            }
            if (event.severity == AlertaEcSeverity.INFORMATION || event.severity == AlertaEcSeverity.ADVISORY) {
                setTimeoutAfter(30_000L)
                val dismissIntent = android.content.Intent(
                    context,
                    org.breezyweather.background.receiver.NotificationReceiver::class.java
                ).apply {
                    action = org.breezyweather.background.receiver.NotificationReceiver.ACTION_ALERTA_EC_DISMISSED
                }
                setDeleteIntent(
                    PendingIntent.getBroadcast(
                        context,
                        notificationId,
                        dismissIntent,
                        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                    )
                )
            }
            setContentIntent(pendingIntent)
            addAction(
                android.R.drawable.ic_menu_view,
                context.getString(R.string.alertaec_view_details),
                pendingIntent
            )
        }.build()

        onNotifyInvoked()
        context.notify(notificationId, notification)
        if (!audible) return
        if (settings.isAlertSoundEnabled) {
            AlertaEcAudibleGate.vibrate(
                context,
                AlertaEcNotificationAppearance.vibrationPattern(event.phenomenon, event.severity)
            )
        }
        org.breezyweather.alertaec.accessibility.AlertVoice.speakFromBackground(
            context,
            org.breezyweather.alertaec.accessibility.AlertVoicePolicy.conciseSpeech(
                phenomenon = event.phenomenon,
                degrees = spokenDegrees(event.temperatureCelsius, temperatureUnit),
                celsius = event.feelsLikeCelsius?.takeIf { it.isFinite() } ?: event.temperatureCelsius,
                uvIndex = event.uvIndex,
                locationName = locationLabel,
                rainStartMillis = event.startTimeMillis.takeIf { event.phenomenon in setOf(AlertaEcPhenomenon.RAIN, AlertaEcPhenomenon.HEAVY_RAIN, AlertaEcPhenomenon.THUNDERSTORM) },
                nowMillis = nowMillis,
                timeZone = location.timeZone,
            ),
            dedupeKey = "event_${event.id}"
        )
    }

    /** Whole-number temperature in the user's unit, for speech. */
    internal fun spokenDegrees(celsius: Double?, unit: TemperatureUnit): Int? =
        celsius?.takeIf { it.isFinite() }?.celsius?.toDouble(unit)?.takeIf { it.isFinite() }?.roundToInt()

    private fun windDirection(degrees: Int): String = when ((((degrees % 360 + 360) % 360 + 22.5) / 45).toInt() % 8) {
        0 -> "N"
        1 -> "NE"
        2 -> "E"
        3 -> "SE"
        4 -> "S"
        5 -> "SO"
        6 -> "O"
        else -> "NO"
    }
}
