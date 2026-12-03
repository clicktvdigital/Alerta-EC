package org.breezyweather.alertaec

import android.content.Context
import org.breezyweather.domain.settings.ConfigStore

/** Persists [AlertaEcForecastEpisodePolicy] records per place, across worker runs and process deaths. */
internal object AlertaEcForecastEpisodeStore {
    private const val NAME = "ALERTA_EC_FORECAST_EPISODES"

    private fun key(locationId: String) = "episodes_$locationId"

    @Synchronized
    fun records(context: Context, locationId: String): List<AlertaEcForecastEpisodePolicy.Record> =
        AlertaEcForecastEpisodePolicy.decode(ConfigStore(context, NAME).getString(key(locationId), null))

    private fun save(context: Context, locationId: String, records: List<AlertaEcForecastEpisodePolicy.Record>) {
        ConfigStore(context, NAME).edit()
            .putString(key(locationId), AlertaEcForecastEpisodePolicy.encode(records))
            .apply()
    }

    /**
     * Keeps one representative per family and drops those whose episode was already notified.
     * Then marks every family seen in this update, so a continuing episode stays open.
     */
    @Synchronized
    fun notifiable(
        context: Context,
        locationId: String,
        events: List<AlertaEcEvent>,
        nowMillis: Long,
    ): List<AlertaEcEvent> {
        val records = records(context, locationId)
        val result = AlertaEcForecastEpisodePolicy.representatives(
            events,
            phenomenon = { it.phenomenon },
            severity = { it.severity },
            startMillis = { it.startTimeMillis },
        ).filter { event ->
            val family = AlertaEcForecastEpisodePolicy.family(event.phenomenon)
            AlertaEcForecastEpisodePolicy.shouldNotify(
                records.firstOrNull { it.family == family },
                event.severity,
                nowMillis
            )
        }
        val seen = events.mapTo(mutableSetOf()) { AlertaEcForecastEpisodePolicy.family(it.phenomenon) }
        val touched = AlertaEcForecastEpisodePolicy.touch(records, seen, nowMillis)
        if (touched != records) save(context, locationId, touched)
        return result
    }

    /** Revalidation right before posting (the queue worker can run between two updates). */
    @Synchronized
    fun isStillNotifiable(context: Context, locationId: String, event: AlertaEcEvent, nowMillis: Long): Boolean {
        val family = AlertaEcForecastEpisodePolicy.family(event.phenomenon)
        return AlertaEcForecastEpisodePolicy.shouldNotify(
            records(context, locationId).firstOrNull { it.family == family },
            event.severity,
            nowMillis
        )
    }

    @Synchronized
    fun markNotified(context: Context, locationId: String, event: AlertaEcEvent, nowMillis: Long) {
        save(
            context,
            locationId,
            AlertaEcForecastEpisodePolicy.markNotified(
                records(context, locationId),
                AlertaEcForecastEpisodePolicy.family(event.phenomenon),
                event.severity,
                nowMillis
            )
        )
    }
}
