package org.breezyweather.alertaec

/**
 * One notification per forecast episode, not per hour.
 *
 * Forecast events are built per hourly slot (`forecast-<place>-<PHENOMENON>-<hour>`). A rainy afternoon
 * therefore produced up to five different ids in the 5-hour window, a new id each time the next hour
 * entered the window, and another one each time the source re-classified the same hour (RAIN →
 * HEAVY_RAIN → THUNDERSTORM). Each new id passed the id deduplication and was notified, which is
 * the "same alert several times within an hour" the user saw.
 *
 * An episode groups a phenomenon family at one place. It stays open while each update keeps seeing
 * it; it closes when it has not been seen for [EPISODE_GAP_MILLIS]. Inside an open episode only a
 * higher severity is notified again. Pure Kotlin (no Android) so the JVM validation module can test it.
 */
object AlertaEcForecastEpisodePolicy {
    const val EPISODE_GAP_MILLIS = 3 * 60 * 60 * 1000L
    const val MAX_RECORDS = 32
    private const val PRECIPITATION_FAMILY = "PRECIPITATION"

    data class Record(
        val family: String,
        val severity: AlertaEcSeverity,
        val notifiedAtMillis: Long,
        val lastSeenAtMillis: Long,
    )

    fun family(phenomenon: AlertaEcPhenomenon): String = when (phenomenon) {
        AlertaEcPhenomenon.RAIN,
        AlertaEcPhenomenon.HEAVY_RAIN,
        AlertaEcPhenomenon.THUNDERSTORM,
        AlertaEcPhenomenon.HAIL,
        -> PRECIPITATION_FAMILY
        else -> phenomenon.name
    }

    /** A clock that went backwards counts as still open: it must never re-open an episode. */
    fun isOpen(record: Record, nowMillis: Long): Boolean =
        nowMillis - record.lastSeenAtMillis < EPISODE_GAP_MILLIS

    fun shouldNotify(record: Record?, severity: AlertaEcSeverity, nowMillis: Long): Boolean =
        record == null || !isOpen(record, nowMillis) || severity > record.severity

    /** Per family, the most severe item, and among those the earliest one. */
    fun <T> representatives(
        items: List<T>,
        phenomenon: (T) -> AlertaEcPhenomenon,
        severity: (T) -> AlertaEcSeverity,
        startMillis: (T) -> Long?,
    ): List<T> = items.groupBy { family(phenomenon(it)) }
        .values
        .map { group ->
            group.sortedWith(
                compareByDescending<T> { severity(it) }.thenBy { startMillis(it) ?: Long.MAX_VALUE }
            ).first()
        }

    /** Keeps open episodes open while the family is still forecast. Families never notified get no record. */
    fun touch(records: List<Record>, seenFamilies: Set<String>, nowMillis: Long): List<Record> =
        records.map { record ->
            if (record.family in seenFamilies && isOpen(record, nowMillis)) {
                record.copy(lastSeenAtMillis = maxOf(record.lastSeenAtMillis, nowMillis))
            } else {
                record
            }
        }

    fun markNotified(
        records: List<Record>,
        family: String,
        severity: AlertaEcSeverity,
        nowMillis: Long,
    ): List<Record> {
        val previous = records.firstOrNull { it.family == family }
        val keptSeverity = if (previous != null && isOpen(previous, nowMillis) && previous.severity > severity) {
            previous.severity
        } else {
            severity
        }
        val updated = Record(family, keptSeverity, nowMillis, maxOf(nowMillis, previous?.lastSeenAtMillis ?: 0L))
        return (records.filterNot { it.family == family } + updated).takeLast(MAX_RECORDS)
    }

    fun encode(records: List<Record>): String = records.joinToString("\n") {
        "${it.family}|${it.severity.name}|${it.notifiedAtMillis}|${it.lastSeenAtMillis}"
    }

    fun decode(value: String?): List<Record> = value.orEmpty().lineSequence().mapNotNull { line ->
        val parts = line.split('|')
        if (parts.size != 4) return@mapNotNull null
        val severity = AlertaEcSeverity.entries.firstOrNull { it.name == parts[1] } ?: return@mapNotNull null
        val notifiedAt = parts[2].toLongOrNull() ?: return@mapNotNull null
        val lastSeen = parts[3].toLongOrNull() ?: return@mapNotNull null
        Record(parts[0], severity, notifiedAt, lastSeen)
    }.toList()
}
