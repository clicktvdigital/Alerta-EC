package org.breezyweather.ui.main.adapters.main

import breezyweather.domain.weather.model.Alert
import java.util.Date

/** Home shows non-expired warnings even before their start time. */
internal object HomeAlertPolicy {
    fun visible(alerts: List<Alert>, now: Date): List<Alert> =
        alerts.filter { it.endDate?.after(now) != false }

    fun active(alerts: List<Alert>, now: Date): List<Alert> =
        visible(alerts, now).filter { it.startDate?.after(now) != true }

    fun keys(locationId: String, alerts: List<Alert>, now: Date): List<String> =
        visible(alerts, now).map { "$locationId|${it.alertId}" }
}
