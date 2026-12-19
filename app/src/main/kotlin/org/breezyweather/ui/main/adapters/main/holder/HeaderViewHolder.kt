/*
 * This file is part of Breezy Weather.
 *
 * Breezy Weather is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by the
 * Free Software Foundation, version 3 of the License.
 *
 * Breezy Weather is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General Public
 * License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Breezy Weather. If not, see <https://www.gnu.org/licenses/>.
 */

package org.breezyweather.ui.main.adapters.main.holder

import android.animation.Animator
import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.interpolator.view.animation.FastOutSlowInInterpolator
import breezyweather.domain.location.model.Location
import org.breezyweather.BreezyWeather
import org.breezyweather.R
import org.breezyweather.common.extensions.currentLocale
import org.breezyweather.common.extensions.formatMeasure
import org.breezyweather.domain.settings.SettingsManager
import org.breezyweather.domain.weather.model.getTemperatureRangeSummary
import org.breezyweather.ui.common.widgets.NumberAnimTextView
import org.breezyweather.ui.main.widgets.TextRelativeClock
import org.breezyweather.ui.theme.resource.providers.ResourceProvider
import org.breezyweather.unit.formatting.UnitWidth
import org.breezyweather.unit.formatting.format
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

class HeaderViewHolder(parent: ViewGroup) : AbstractMainViewHolder(
    LayoutInflater.from(parent.context).inflate(R.layout.container_main_header, parent, false)
) {
    private val timezoneText: TextView = itemView.findViewById(R.id.container_main_header_timezone)
    private val refreshTimeText: TextRelativeClock = itemView.findViewById(R.id.refreshTimeText)
    private val mTemperatureContainer: RelativeLayout = itemView.findViewById(R.id.container_main_header_temperature)
    private val mTemperatureLabel: TextView = itemView.findViewById<TextView>(R.id.container_main_header_temperature_label).apply {
        visibility = View.GONE
    }
    private val mTemperature: NumberAnimTextView = itemView.findViewById(R.id.container_main_header_temperature_value)
    private val mTemperatureUnitView: TextView = itemView.findViewById(R.id.container_main_header_temperature_unit)
    private val mWeatherText: TextView = itemView.findViewById(R.id.container_main_header_weather_condition_description)
    private val mFeelsLike: TextView = itemView.findViewById(R.id.container_main_header_feels_like)
    private val mTemperatureRange: TextView = itemView.findViewById(R.id.container_main_header_temperature_range)
    private var mTemperatureFrom = 0
    private var mTemperatureTo = 0

    @SuppressLint("SetTextI18n")
    override fun onBindView(
        context: Context,
        location: Location,
        provider: ResourceProvider,
        listAnimationEnabled: Boolean,
        itemAnimationEnabled: Boolean,
    ) {
        super.onBindView(context, location, provider, listAnimationEnabled, itemAnimationEnabled)

        if (BreezyWeather.instance.debugMode) {
            timezoneText.visibility = View.VISIBLE
            timezoneText.text = arrayOf(if (location.countryCode == "EC") "Ecuador" else location.countryCode, when (location.timeZone.id) { "America/Guayaquil" -> "Hora continental (Quito) · UTC−5"; "Pacific/Galapagos" -> "Hora de Galápagos · UTC−6"; else -> location.timeZone.id }).joinToString(
                context.getString(R.string.dot_separator)
            )
        }

        location.weather?.base?.refreshTime?.let {
            refreshTimeText.visibility = View.VISIBLE
            refreshTimeText.setDate(it)
        } ?: run {
            refreshTimeText.visibility = View.GONE
        }

        ecuadorSourcesJob?.cancel()
        mWeatherText.visibility = View.GONE
        mTemperatureContainer.visibility = View.GONE
        mTemperatureLabel.visibility = View.GONE
        mFeelsLike.visibility = View.GONE
        val temperatureUnit = SettingsManager.getInstance(context).getTemperatureUnit(context)
        location.weather?.current?.let { current ->
            val weatherDescription = org.breezyweather.alertaec.AlertaEcWeatherPresentation.currentConditionText(
                location.countryCode,
                current.weatherText,
            )
            if (!weatherDescription.isNullOrEmpty()) {
                mWeatherText.visibility = View.VISIBLE
                mWeatherText.text = weatherDescription
                // This provider condition is not a local rain-gauge observation.
                appendEcuadorSources(location, weatherDescription)
            } else {
                mWeatherText.visibility = View.GONE
            }
            current.temperature?.temperature?.takeIf { it.toDouble(temperatureUnit).isFinite() }?.let {
                mTemperatureContainer.visibility = View.VISIBLE
                mTemperatureLabel.visibility = View.VISIBLE
                mTemperatureContainer.contentDescription = it.formatMeasure(
                    context,
                    temperatureUnit,
                    unitWidth = UnitWidth.LONG
                )
                mTemperatureFrom = mTemperatureTo
                mTemperatureTo = it.toDouble(temperatureUnit).roundToInt()
                mTemperature.isAnimEnabled = itemAnimationEnabled
                mTemperature.duration = (abs(mTemperatureTo - mTemperatureFrom) * 20.0)
                    .coerceAtLeast(1000.0) // at least 1 second
                    .coerceAtMost(2000.0) // no longer than 2 seconds
                    .milliseconds
                mTemperatureUnitView.text = temperatureUnit.getNominativeUnit(context)
            } ?: run {
                mTemperatureContainer.visibility = View.GONE
                mTemperatureLabel.visibility = View.GONE
            }
            current.temperature?.feelsLikeTemperature?.takeIf { it.toDouble(temperatureUnit).isFinite() }?.let { feelsLike ->
                if (location.countryCode == "EC" || current.temperature?.temperature?.toDouble(temperatureUnit)?.takeIf { it.isFinite() }?.roundToInt() !=
                    feelsLike.toDouble(temperatureUnit).roundToInt()
                ) {
                    mFeelsLike.visibility = View.VISIBLE
                    mFeelsLike.text = context.getString(
                        R.string.temperature_feels_like_with_unit,
                        feelsLike.formatMeasure(
                            context,
                            temperatureUnit,
                            valueWidth = UnitWidth.NARROW,
                            unitWidth = UnitWidth.NARROW
                        )
                    )
                    mFeelsLike.contentDescription = context.getString(R.string.temperature_feels_like) +
                        context.getString(R.string.colon_separator) +
                        feelsLike.formatMeasure(
                            context,
                            temperatureUnit,
                            unitWidth = UnitWidth.LONG
                        )
                } else {
                    mFeelsLike.visibility = View.GONE
                }
            } ?: run {
                mFeelsLike.visibility = View.GONE
            }
        }

        location.weather?.getTemperatureRangeSummary(context, location, temperatureUnit)?.let {
            mTemperatureRange.visibility = View.VISIBLE
            mTemperatureRange.text = it.first
            mTemperatureRange.contentDescription = it.second
        } ?: run {
            mTemperatureRange.visibility = View.GONE
        }
    }

    override fun getEnterAnimator(pendingAnimatorList: List<Animator>): Animator {
        val a: Animator = ObjectAnimator.ofFloat(itemView, "alpha", 0f, 1f)
        a.duration = 300
        a.startDelay = 100
        a.interpolator = FastOutSlowInInterpolator()
        return a
    }

    @SuppressLint("DefaultLocale")
    override fun onEnterScreen() {
        super.onEnterScreen()
        mTemperature.setNumberString(
            mTemperatureFrom.format(decimals = 0, locale = context.currentLocale),
            mTemperatureTo.format(decimals = 0, locale = context.currentLocale)
        )
    }

    private var ecuadorSourcesJob: kotlinx.coroutines.Job? = null

    /**
     * Ecuador source chain under the forecast text (MET Norway main forecast, Open-Meteo completing it):
     * EPMAPS rain measured by the nearest Quito rain gauge, then INAMHI's WRF model at this point.
     * Each part appears only when that source answered; nothing is shown outside their coverage.
     */
    private fun appendEcuadorSources(location: Location, forecastText: String) {
        ecuadorSourcesJob?.cancel()
        val latitude = location.latitude
        val longitude = location.longitude
        if (!org.breezyweather.alertaec.observation.InamhiPointForecast.covers(latitude, longitude)) return
        ecuadorSourcesJob = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
            val es = java.util.Locale.forLanguageTag("es-EC")
            val gauge = async {
                runCatching {
                    org.breezyweather.alertaec.observation.QuitoRainGauges.lastTwoHours(latitude, longitude)
                }.getOrNull()
            }
            val inamhi = async {
                runCatching {
                    org.breezyweather.alertaec.observation.InamhiPointForecast.at(latitude, longitude)
                }.getOrNull()
            }
            val parts = buildList {
                gauge.await()?.let { r ->
                    val where = r.station.code + " · " + r.station.name + " · a " + String.format(es, "%.1f km", r.distanceKm)
                    val measuredAt = java.text.SimpleDateFormat("HH:mm", es).apply { timeZone = location.timeZone }
                        .format(java.util.Date(r.retrievedAtMillis))
                    add(
                        if (r.accumulatedTwoHoursMm > 0.0) {
                            "EPMAPS: " + String.format(es, "%.1f", r.accumulatedTwoHoursMm) + " mm medidos en 2 h · $where · consulta $measuredAt. La estación es cercana; no representa automáticamente toda tu zona."
                        } else {
                            "EPMAPS: 0.0 mm medidos en 2 h · $where · consulta $measuredAt. Esto describe la estación, no garantiza que no llueva en tu sector."
                        }
                    )
                }
                inamhi.await()?.let { v ->
                    val values = listOfNotNull(
                        v.precipitation3hMm?.let { String.format(es, "%.1f mm en 3 h", it) },
                        v.temperatureC?.let { String.format(es, "%.0f °C", it) },
                    )
                    if (values.isNotEmpty()) add("INAMHI WRF: " + values.joinToString(" · "))
                }
            }
            if (parts.isNotEmpty() && mWeatherText.text.startsWith(forecastText)) {
                val detail = "\n" + parts.joinToString("\n")
                mWeatherText.text = android.text.SpannableStringBuilder(forecastText).apply {
                    val start = length
                    append(detail)
                    setSpan(android.text.style.RelativeSizeSpan(0.55f), start, length, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
            }
        }
    }

    override fun onRecycleView() {
        ecuadorSourcesJob?.cancel()
        ecuadorSourcesJob = null
        super.onRecycleView()
    }
}
