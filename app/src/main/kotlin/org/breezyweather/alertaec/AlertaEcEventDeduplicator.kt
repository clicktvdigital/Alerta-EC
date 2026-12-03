package org.breezyweather.alertaec

import android.content.Context
import org.breezyweather.domain.settings.ConfigStore

object AlertaEcEventDeduplicator {

    private const val PREFERENCES = "ALERTA_EC_EVENT_DEDUPLICATION"

    /** Legacy storage: a StringSet has no order, so trimming it evicted arbitrary (even recent) ids. */
    private const val KEY_NOTIFIED_EVENT_IDS = "NOTIFIED_EVENT_IDS"

    /** Oldest first, one id per line: trimming keeps the most recent ones. */
    private const val KEY_NOTIFIED_EVENT_IDS_ORDERED = "NOTIFIED_EVENT_IDS_ORDERED"
    private const val MAX_REMEMBERED_EVENTS = 200

    @Synchronized
    private fun rememberedInOrder(config: ConfigStore): List<String> {
        val ordered = config.getString(KEY_NOTIFIED_EVENT_IDS_ORDERED, null)
        if (ordered != null) return ordered.split('\n').filter { it.isNotBlank() }
        return config.getStringSet(KEY_NOTIFIED_EVENT_IDS, emptySet())
            ?.filterNotNull()
            ?.filter { it.isNotBlank() }
            ?.sorted()
            ?: emptyList()
    }

    fun filterNewEvents(context: Context, events: List<AlertaEcEvent>): List<AlertaEcEvent> {
        if (events.isEmpty()) return emptyList()
        return AlertaEcNotificationPolicy.filterNewEvents(events, notifiedEventIds(context))
    }

    internal fun notifiedEventIds(context: Context): Set<String> =
        rememberedInOrder(ConfigStore(context, PREFERENCES)).toSet()

    internal fun isStillUnnotified(eventId: String, notifiedEventIds: Set<String>): Boolean =
        eventId !in notifiedEventIds

    @Synchronized
    fun markNotified(context: Context, event: AlertaEcEvent) {
        val config = ConfigStore(context, PREFERENCES)
        val remembered = rememberedInOrder(config).filterNot { it == event.id } + event.id
        config.edit()
            .putString(KEY_NOTIFIED_EVENT_IDS_ORDERED, remembered.takeLast(MAX_REMEMBERED_EVENTS).joinToString("\n"))
            .remove(KEY_NOTIFIED_EVENT_IDS)
            .apply()
    }

    fun clear(context: Context) {
        ConfigStore(context, PREFERENCES).edit()
            .remove(KEY_NOTIFIED_EVENT_IDS)
            .remove(KEY_NOTIFIED_EVENT_IDS_ORDERED)
            .apply()
    }
}
