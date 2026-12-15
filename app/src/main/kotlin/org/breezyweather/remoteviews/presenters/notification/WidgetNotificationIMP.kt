package org.breezyweather.remoteviews.presenters.notification

import android.content.Context
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.graphics.drawable.IconCompat
import breezyweather.domain.location.model.Location
import org.breezyweather.R
import org.breezyweather.alertaec.AlertaEcNotificationText
import org.breezyweather.common.extensions.currentLocale
import org.breezyweather.common.extensions.formatPercent
import org.breezyweather.common.extensions.formatMeasure
import org.breezyweather.common.extensions.getHour
import org.breezyweather.common.extensions.notificationBuilder
import org.breezyweather.common.extensions.notify
import org.breezyweather.common.options.NotificationStyle
import org.breezyweather.common.options.NotificationTextColor
import org.breezyweather.domain.location.model.isDaylight
import org.breezyweather.domain.settings.SettingsManager
import org.breezyweather.domain.weather.model.getIndex
import org.breezyweather.domain.weather.model.getName
import org.breezyweather.domain.weather.model.getShortDescription
import org.breezyweather.domain.weather.model.getTrendFeelsLikeTemperature
import org.breezyweather.domain.weather.model.getTrendTemperature
import org.breezyweather.domain.weather.model.getWeek
import org.breezyweather.domain.weather.model.isToday
import org.breezyweather.remoteviews.Notifications
import org.breezyweather.remoteviews.presenters.AbstractRemoteViewsPresenter
import org.breezyweather.ui.theme.resource.ResourceHelper
import org.breezyweather.ui.theme.resource.ResourcesProviderFactory
import org.breezyweather.ui.theme.resource.providers.ResourceProvider
import org.breezyweather.unit.formatting.format
import org.breezyweather.unit.formatting.UnitWidth
import org.breezyweather.unit.temperature.TemperatureUnit
import java.text.SimpleDateFormat
import java.util.Locale

object WidgetNotificationIMP : AbstractRemoteViewsPresenter() {

    fun buildNotificationAndSendIt(
        context: Context,
        locationList: List<Location>,
    ) {
        val location = locationList.getOrNull(0)
        val current = location?.weather?.current ?: return
        val provider = ResourcesProviderFactory.newInstance

        val settings = SettingsManager.getInstance(context)
        val temperatureUnit = settings.getTemperatureUnit(context)
        val dayTime = location.isDaylight
        val tempIcon = settings.isWidgetNotificationTemperatureIconEnabled
        val persistent = settings.isWidgetNotificationPersistent
        val isWidgetNotificationUsingFeelsLike = settings.isWidgetNotificationUsingFeelsLike
        val summary = NotificationForecastSummary(context, location)
        if (settings.widgetNotificationStyle === NotificationStyle.NATIVE) {
            NativeWidgetNotificationIMP.buildNotificationAndSendIt(
                context,
                location,
                dayTime,
                tempIcon,
                persistent
            )
            return
        } else if (settings.widgetNotificationStyle === NotificationStyle.CITIES) {
            MultiCityWidgetNotificationIMP.buildNotificationAndSendIt(
                context,
                locationList,
                dayTime,
                tempIcon,
                persistent
            )
            return
        }

        val temperature = if (tempIcon) {
            if (isWidgetNotificationUsingFeelsLike) {
                current.temperature?.feelsLikeTemperature ?: current.temperature?.temperature
            } else {
                current.temperature?.temperature
            }
        } else {
            null
        }

        val notification = context.notificationBuilder(Notifications.CHANNEL_WIDGET).apply {
            priority = NotificationCompat.PRIORITY_LOW
            setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            if (temperature != null) {
                setSmallIcon(
                    IconCompat.createWithBitmap(
                        ResourceHelper.createTempBitmap(context, temperature, temperatureUnit)
                    )
                )
            } else {
                setSmallIcon(
                    ResourceHelper.getDefaultMinimalXmlIconId(current.weatherCode, dayTime)
                )
            }
            setContent(
                buildBaseView(
                    context,
                    RemoteViews(context.packageName, R.layout.notification_base),
                    provider,
                    location,
                    temperatureUnit,
                    dayTime,
                    isWidgetNotificationUsingFeelsLike
                )
            )
            setContentIntent(getWeatherPendingIntent(context, location, Notifications.ID_WIDGET))
            // Let Android render the expanded state. A fixed-height RemoteViews
            // layout can be clipped differently by Android 11, TV launchers and
            // OEM notification surfaces, hiding the final recommendation.
            setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(buildExpandedText(context, location))
                    .setSummaryText(summary.place)
            )
            setOngoing(persistent)
            setOnlyAlertOnce(true)
        }.build()

        context.notify(Notifications.ID_WIDGET, notification)
    }

    private fun buildExpandedText(context: Context, location: Location): String {
        val summary = NotificationForecastSummary(context, location)
        val current = location.weather?.current
        val weatherText = current?.weatherText?.trim().orEmpty()
        val temperature = summary.temperatureText
        val recommendation = when {
            weatherText.contains("tormenta", ignoreCase = true) ->
                "Recomendación: lleva impermeable y conduce con precaución."
            weatherText.contains("lluv", ignoreCase = true) ||
                weatherText.contains("chubasco", ignoreCase = true) ->
                "Recomendación: lleva paraguas y abrigo ligero."
            else -> "Recomendación: mantente atento a la evolución del clima."
        }
        return buildList {
            add("${summary.place}: $temperature · ${summary.phenomenon}")
            summary.metrics?.let { add(it) }
            // Reserve the final line for the recommendation so it cannot be
            // pushed below the useful portion of the native expanded card.
            addAll(summary.details.lineSequence().drop(2).take(5).toList())
            add(recommendation)
        }.filter { it.isNotBlank() }.joinToString("\n")
    }

    private fun buildBaseView(
        context: Context,
        views: RemoteViews,
        provider: ResourceProvider,
        location: Location,
        temperatureUnit: TemperatureUnit,
        dayTime: Boolean,
        isWidgetNotificationUsingFeelsLike: Boolean,
    ): RemoteViews {
        val current = location.weather?.current ?: return views
        val summary = NotificationForecastSummary(context, location)

        views.apply {
            current.weatherCode?.let { weatherCode ->
                setImageViewUri(
                    R.id.notification_base_icon,
                    ResourceHelper.getWidgetNotificationIconUri(
                        provider,
                        weatherCode,
                        dayTime,
                        false,
                        NotificationTextColor.GREY
                    )
                )
            }
            setTextViewText(R.id.notification_base_realtimeTemp, summary.temperatureText)
            setTextViewText(R.id.notification_base_aqiAndWind, summary.phenomenon)
            setTextViewText(R.id.notification_base_weather, summary.compactPlace)
            setViewVisibility(R.id.notification_base_time, android.view.View.GONE)
            setContentDescription(R.id.notification_base, "${summary.phenomenon} · ${summary.place} · ${summary.compact}")
        }

        return views
    }

    private fun buildBigView(
        context: Context,
        viewsP: RemoteViews,
        daily: Boolean,
        provider: ResourceProvider,
        location: Location,
        temperatureUnit: TemperatureUnit,
        dayTime: Boolean,
        isWidgetNotificationUsingFeelsLike: Boolean,
    ): RemoteViews {
        val weather = location.weather ?: return viewsP
        val summary = NotificationForecastSummary(context, location)

        val views = buildBaseView(
            context,
            viewsP,
            provider,
            location,
            temperatureUnit,
            dayTime,
            isWidgetNotificationUsingFeelsLike
        )
        weather.current?.temperature?.feelsLikeTemperature?.let { feelsLike ->
            views.setTextViewText(
                R.id.notification_big_feels_like,
                context.getString(R.string.alertaec_notification_feels_like) + ": " + feelsLike.formatMeasure(
                    context,
                    temperatureUnit,
                    valueWidth = UnitWidth.NARROW,
                    unitWidth = UnitWidth.NARROW
                )
            )
            views.setViewVisibility(R.id.notification_big_feels_like, android.view.View.VISIBLE)
        } ?: views.setViewVisibility(R.id.notification_big_feels_like, android.view.View.GONE)

        views.setTextViewText(
            R.id.notification_big_location,
            NotificationForecastSummary.normalizePlaceName(summary.place) ?: summary.place
        )

        val metaParts = buildList<String> {
            weather.base.currentUpdateTime?.takeIf { it.time in 1..System.currentTimeMillis() }?.let { ts ->
                val hm = SimpleDateFormat("HH:mm", Locale.getDefault()).apply {
                    timeZone = location.timeZone
                }.format(ts)
                add("Act. $hm")
            }
            weather.current?.relativeHumidity?.let {
                add(context.getString(R.string.humidity) + ": " + it.formatPercent(context, UnitWidth.NARROW))
            }
        }
        val rainParts = weather.nextHourlyForecast.firstOrNull()?.let { hourly ->
            buildList<String> {
                hourly.precipitationProbability?.total?.let {
                    add(context.getString(R.string.alertaec_notification_forecast_rain) + ": " + it.formatPercent(context, UnitWidth.NARROW))
                }
                hourly.precipitation?.total?.inMillimeters?.takeIf { it.isFinite() && it > 0.0 }?.let { mm ->
                    add("Acum. " + AlertaEcNotificationText.accumulationMm(mm))
                }
            }
        }.orEmpty()

        val tempC = weather.current?.temperature?.feelsLikeTemperature?.inCelsius
            ?: weather.current?.temperature?.temperature?.inCelsius
        val windKmh = weather.current?.wind?.speed?.inKilometersPerHour
        val uvVal = weather.current?.uV?.index
        val condTextLower = (weather.current?.weatherText ?: "").lowercase()
        val hasRainOrStorm = condTextLower.contains("lluvia") || condTextLower.contains("tormenta") ||
            condTextLower.contains("chubasco") || condTextLower.contains("llovizna") ||
            ((weather.nextHourlyForecast.firstOrNull()?.precipitation?.total?.inMillimeters ?: 0.0) > 0.2)

        val adviceLine = when {
            condTextLower.contains("tormenta") || ((weather.nextHourlyForecast.firstOrNull()?.precipitation?.total?.inMillimeters ?: 0.0) >= 3.0) ->
                "Lleva paraguas o impermeable y chompa; conduce con precaución (vía mojada)."
            hasRainOrStorm ->
                "Lleva paraguas y abrigo ligero; precaución al conducir."
            (tempC != null && tempC <= 13.0) || (windKmh != null && windKmh >= 25.0) ->
                "Usa chompa o abrigo; ambiente fresco/ventoso."
            uvVal != null && uvVal >= 6.0 ->
                "Usa protector solar, gorra o gafas por radiación UV."
            else ->
                "Lleva chompa ligera por si refresca y mantente atento al clima."
        }

        // One item per line, read top to bottom. Lines are never cut with "...": the layouts have no ellipsize.
        val combinedText = (metaParts + rainParts).joinToString("\n")

        if (combinedText.isNotBlank()) {
            views.setTextViewText(R.id.notification_big_conditions, combinedText)
            views.setViewVisibility(R.id.notification_big_conditions, android.view.View.VISIBLE)
        } else {
            views.setViewVisibility(R.id.notification_big_conditions, android.view.View.GONE)
        }

        // Practical recommendation goes last, at the bottom of the expanded card.
        views.setTextViewText(R.id.notification_big_advice, adviceLine)
        views.setViewVisibility(R.id.notification_big_advice, android.view.View.VISIBLE)

        val windUvParts = mutableListOf<String>()
        NotificationWeatherText.nonBlank(
            weather.current?.wind?.getShortDescription(context)?.let { NotificationWeatherText.wholeNumbers(it) }
        )?.let {
            windUvParts.add(context.getString(R.string.wind) + ": " + it)
        }
        weather.current?.uV?.takeIf { NotificationWeatherText.validUv(it.index) }
            ?.getShortDescription(context)?.let {
            windUvParts.add("UV: " + it)
        }
        if (windUvParts.isNotEmpty()) {
            views.setTextViewText(R.id.notification_big_wind_uv, windUvParts.joinToString("\n"))
            views.setViewVisibility(R.id.notification_big_wind_uv, android.view.View.VISIBLE)
        } else {
            views.setViewVisibility(R.id.notification_big_wind_uv, android.view.View.GONE)
        }

        val airQuality = weather.current?.airQuality
        val airQualityIndex = airQuality?.getIndex()
        val airQualityName = airQuality?.getName(context)
        if (airQuality?.isIndexValid == true && airQualityIndex != null) {
            val airQualityParts = mutableListOf<String>()
            airQualityName?.let { airQualityParts.add(context.getString(R.string.air_quality) + ": " + it) }
            airQualityIndex?.let { airQualityParts.add("AQI " + it.format(decimals = 0, context.currentLocale)) }
            views.setTextViewText(
                R.id.notification_big_air_quality,
                airQualityParts.joinToString("\n")
            )
            views.setViewVisibility(R.id.notification_big_air_quality, android.view.View.VISIBLE)
        } else {
            views.setViewVisibility(R.id.notification_big_air_quality, android.view.View.GONE)
        }

        views.setViewVisibility(
            R.id.notification_big_hourly,
            if (weather.nextHourlyForecast.isEmpty()) android.view.View.GONE else android.view.View.VISIBLE
        )

        val viewIds = arrayOf(
            Triple(R.id.notification_big_week_1, R.id.notification_big_temp_1, R.id.notification_big_icon_1),
            Triple(R.id.notification_big_week_2, R.id.notification_big_temp_2, R.id.notification_big_icon_2),
            Triple(R.id.notification_big_week_3, R.id.notification_big_temp_3, R.id.notification_big_icon_3),
            Triple(R.id.notification_big_week_4, R.id.notification_big_temp_4, R.id.notification_big_icon_4),
            Triple(R.id.notification_big_week_5, R.id.notification_big_temp_5, R.id.notification_big_icon_5)
        )

        if (daily) {
            val weekIconDaytime = isWeekIconDaytime(SettingsManager.getInstance(context).widgetWeekIconMode, dayTime)
            viewIds.forEachIndexed { i, viewId ->
                weather.dailyForecastStartingToday.getOrNull(i)?.let { daily ->
                    val weatherCode = if (weekIconDaytime) daily.day?.weatherCode else daily.night?.weatherCode
                    views.apply {
                        setTextViewText(
                            viewId.first,
                            if (daily.isToday(location)) {
                                context.getString(R.string.daily_today_short)
                            } else {
                                daily.getWeek(location, context)
                            }
                        )
                        setTextViewText(
                            viewId.second,
                            if (isWidgetNotificationUsingFeelsLike) {
                                daily.getTrendFeelsLikeTemperature(context, temperatureUnit)
                                    ?: daily.getTrendTemperature(context, temperatureUnit)
                            } else {
                                daily.getTrendTemperature(context, temperatureUnit)
                            }
                        )
                        if (weatherCode != null) {
                            setImageViewUri(
                                viewId.third,
                                ResourceHelper.getWidgetNotificationIconUri(
                                    provider,
                                    weatherCode,
                                    weekIconDaytime,
                                    false,
                                    NotificationTextColor.GREY
                                )
                            )
                        }
                    }
                }
            }
        } else {
            viewIds.forEachIndexed { i, viewId ->
                weather.nextHourlyForecast.getOrNull(i)?.let { hourly ->
                    val temperature = if (isWidgetNotificationUsingFeelsLike) {
                        hourly.temperature?.feelsLikeTemperature ?: hourly.temperature?.temperature
                    } else {
                        hourly.temperature?.temperature
                    }
                    views.apply {
                        setTextViewText(viewId.first, hourly.date.getHour(location, context))
                        temperature?.let {
                            setTextViewText(
                                viewId.second,
                                it.formatMeasure(
                                    context,
                                    temperatureUnit,
                                    valueWidth = UnitWidth.NARROW,
                                    unitWidth = UnitWidth.NARROW
                                )
                            )
                        }
                        hourly.weatherCode?.let { weatherCode ->
                            setImageViewUri(
                                viewId.third,
                                ResourceHelper.getWidgetNotificationIconUri(
                                    provider,
                                    weatherCode,
                                    hourly.isDaylight,
                                    false,
                                    NotificationTextColor.GREY
                                )
                            )
                        }
                    }
                }
            }
        }
        return views
    }

    fun cancelNotification(context: Context) {
        NotificationManagerCompat.from(context).cancel(Notifications.ID_WIDGET)
    }

    fun isEnabled(context: Context): Boolean {
        return SettingsManager.getInstance(context).isWidgetNotificationEnabled
    }
}
