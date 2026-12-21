package org.breezyweather.ui.main.adapters.main.holder

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.recyclerview.widget.RecyclerView
import breezyweather.domain.location.model.Location
import java.util.Date
import java.util.Locale
import java.text.SimpleDateFormat
import kotlin.math.roundToInt
import breezyweather.domain.weather.model.Minutely
import breezyweather.domain.weather.model.Precipitation
import org.breezyweather.alertaec.observation.InamhiPointForecast
import org.breezyweather.alertaec.observation.QuitoRainGauges
import org.breezyweather.ui.main.adapters.main.MainAdapter
import org.breezyweather.ui.map.MapActivity
import org.breezyweather.ui.support.TvCardActions
import org.breezyweather.ui.theme.ThemeManager
import org.breezyweather.ui.theme.compose.BreezyWeatherTheme
import org.breezyweather.ui.theme.resource.providers.ResourceProvider
import org.breezyweather.ui.common.widgets.NeonButton
import org.breezyweather.alertaec.community.AlertaEcCommunity
import org.breezyweather.alertaec.community.CommunityReportLocationPolicy
import org.breezyweather.alertaec.AlertaEcRainRisk
import org.breezyweather.alertaec.AlertaEcHomeCondition
import androidx.compose.runtime.setValue

/**
 * Light "rain right now" card at the top of the home (nowcasting): the next hour from the forecast
 * (MET Norway probability, Open-Meteo minute-by-minute), then EPMAPS measured rain and INAMHI WRF when they
 * answer. Opens the weather map and jumps to the support block; both buttons are D-pad focusable on Android TV.
 * Network reads run on IO inside the observation helpers, never on the main thread.
 */
class RainNowViewHolder(
    private val composeView: ComposeView,
) : AbstractMainViewHolder(composeView) {

    init {
        composeView.tag = TvCardActions.TAG_MAP
        composeView.descendantFocusability = android.view.ViewGroup.FOCUS_AFTER_DESCENDANTS
    }

    override fun openFromRemote(): Boolean {
        composeView.isFocusableInTouchMode = true
        composeView.post {
            composeView.focusSearch(android.view.View.FOCUS_DOWN)?.requestFocus()
        }
        return true
    }

    override fun collapseFromRemote() {
        composeView.clearFocus()
    }

    override fun onBindView(
        context: Context,
        location: Location,
        provider: ResourceProvider,
        listAnimationEnabled: Boolean,
        itemAnimationEnabled: Boolean,
    ) {
        super.onBindView(context, location, provider, listAnimationEnabled, itemAnimationEnabled)
        val forecastLine = rainSummary(location)
        composeView.setContent {
            BreezyWeatherTheme(!ThemeManager.isLightTheme(context, location)) {
                RainNowCard(context, location, forecastLine)
            }
        }
    }

    private fun rainSummary(location: Location): String {
        val weather = location.weather ?: return "Datos insuficientes para determinar la lluvia actual y el pronóstico de la próxima hora."
        val now = Date()
        val inHour = Date(now.time + 60 * 60 * 1000L)
        val nowMillis = now.time
        val inHourMillis = inHour.time
        val minutes: List<Minutely> = weather.minutelyForecast.sortedBy { minutely: Minutely ->
            minutely.date.time
        }
        val active: Minutely? = minutes.firstOrNull { minutely: Minutely ->
            minutely.date.time <= nowMillis &&
                nowMillis < minutely.endingDate.time &&
                minutely.precipitationIntensity?.inMillimeters?.let { it > 0.0 } == true
        }
        val future: List<Minutely> = minutes.filter { minutely: Minutely ->
            minutely.date.time >= nowMillis && minutely.date.time < inHourMillis
        }
        val firstFutureIndex = future.indexOfFirst { minutely: Minutely ->
            minutely.precipitationIntensity?.inMillimeters?.let { it > 0.0 } == true
        }
        val nextRain: List<Minutely> = if (firstFutureIndex >= 0) {
            val candidates = future.drop(firstFutureIndex)
            val contiguous = ArrayList<Minutely>(candidates.size)
            var index = 0
            while (index < candidates.size &&
                (index == 0 || candidates[index - 1].endingDate.time == candidates[index].date.time)
            ) {
                contiguous += candidates[index]
                index++
            }
            contiguous
        } else emptyList()
        // El bloque horario actual no se reutiliza como "próxima hora": son
        // ventanas distintas y mezclarlo producía lluvia prevista cuando la
        // observación/minuto actual indicaba cielo seco.
        val nextHour = weather.hourlyForecast.firstOrNull { it.date >= now }
        val probability = nextHour?.precipitationProbability?.total?.inPercent
            ?.takeIf { it.isFinite() && it in 0.0..100.0 }?.roundToInt()
        val format = SimpleDateFormat("HH:mm", Locale.ROOT).apply { timeZone = location.timeZone }
        val activeText = active?.let {
            val intensity = it.precipitationIntensity?.inMillimeters ?: 0.0
            "Lluvia activa ahora\n${String.format(Locale.getDefault(), "%.1f mm/h", intensity)} · nivel ${rainLevel(intensity)} · hasta ${format.format(it.endingDate)}"
        } ?: "No está lloviendo en este momento."
        val hourlyAmount = nextHour?.precipitation?.total?.inMillimeters
            ?.takeIf { it.isFinite() && it > 0.0 }
        val nextText = if (nextRain.isNotEmpty() || hourlyAmount != null) {
            val totalMm = nextRain.takeIf { it.isNotEmpty() }?.sumOf {
                (it.precipitationIntensity?.inMillimeters ?: 0.0) * it.minuteInterval / 60.0
            } ?: hourlyAmount!!
            val start = format.format(nextRain.firstOrNull()?.date ?: nextHour!!.date)
            val end = format.format(nextRain.lastOrNull()?.endingDate ?: Date(nextHour!!.date.time + 60 * 60 * 1000L))
            val probabilityText = probability?.let { "$it %" } ?: "sin dato"
            "Lluvia en la próxima hora\nProbabilidad $probabilityText · inicio estimado $start · fin $end\nAcumulación esperada: ${String.format(Locale.getDefault(), "%.1f mm", totalMm)}"
        } else {
            "Lluvia en la próxima hora\nProbabilidad ${probability?.let { "$it %" } ?: "sin dato"} · no se espera lluvia medible"
        }
        val microclimate = if (
            location.latitude in -0.1320..-0.1080 && location.longitude in -78.5320..-78.5060
        ) {
            "\n\nMicroclima de Atucucho (Quito, ~2900+ msnm): el relieve puede hacer variar la lluvia frente al promedio de la ciudad."
        } else ""
        return activeText + "\n\n" + nextText + microclimate
    }

    private fun rainLevel(mmPerHour: Double): String = when {
        mmPerHour >= Precipitation.PRECIPITATION_HOURLY_MEDIUM -> "torrencial"
        mmPerHour >= Precipitation.PRECIPITATION_HOURLY_LIGHT -> "moderada"
        else -> "ligera"
    }

    /** Forecast part of the risk index: next 3 h probability (max) and amount (sum), first wet minute. */
    private fun forecastInputs(location: Location): AlertaEcRainRisk.Inputs {
        val weather = location.weather ?: return AlertaEcRainRisk.Inputs()
        val now = Date()
        val in3h = Date(now.time + 3 * 60 * 60 * 1000L)
        val hours = weather.hourlyForecast.filter { it.date >= now && it.date < in3h }
        val probability = hours.mapNotNull {
            it.precipitationProbability?.total?.inPercent?.takeIf { p -> p.isFinite() && p in 0.0..100.0 }
        }.maxOrNull()?.roundToInt()
        val amount = hours.mapNotNull {
            it.precipitation?.total?.inMillimeters?.takeIf { mm -> mm.isFinite() && mm >= 0.0 }
        }.takeIf { it.isNotEmpty() }?.sum()
        val firstWet = weather.minutelyForecast
            .filter { it.endingDate > now && it.date < Date(now.time + 60 * 60 * 1000L) }
            .filter { it.precipitationIntensity?.inMillimeters?.let { mm -> mm.isFinite() && mm > 0.0 } == true }
            .minByOrNull { it.date }
        return AlertaEcRainRisk.Inputs(
            probabilityPercent = probability,
            forecastMm3h = amount,
            rainingWithinMinutes = firstWet?.let { ((it.date.time - now.time) / 60_000L).toInt().coerceAtLeast(0) },
        )
    }

    private fun homeConditionInput(
        location: Location,
        risk: AlertaEcRainRisk.Result,
    ): AlertaEcHomeCondition.Input {
        val weather = location.weather ?: return AlertaEcHomeCondition.Input(risk = risk)
        val now = System.currentTimeMillis()
        val active = weather.minutelyForecast.firstOrNull {
            it.date.time <= now && now < it.endingDate.time &&
                it.precipitationIntensity?.inMillimeters?.let { value -> value.isFinite() && value >= 0.0 } == true
        }
        val next = weather.hourlyForecast.firstOrNull { it.date.time >= now }
        val nextMm = next?.precipitation?.total?.inMillimeters
            ?.takeIf { it.isFinite() && it >= 0.0 }
        val nextProbability = next?.precipitationProbability?.total?.inPercent
            ?.takeIf { it.isFinite() && it in 0.0..100.0 }?.roundToInt()
        val format = SimpleDateFormat("HH:mm", Locale.ROOT).apply { timeZone = location.timeZone }
        return AlertaEcHomeCondition.Input(
            weatherCode = weather.current?.weatherCode,
            weatherText = weather.current?.weatherText,
            cloudCoverPercent = weather.current?.cloudCover?.inPercent,
            currentRainMmPerHour = active?.precipitationIntensity?.inMillimeters,
            currentPrecipitationEvidenceAvailable = active != null,
            nextHourProbabilityPercent = nextProbability,
            nextHourMm = nextMm,
            nextHourStart = next?.date?.let(format::format),
            risk = risk,
        )
    }

    private data class EcuadorData(
        val lines: List<String> = emptyList(),
        val measuredMm: Double? = null,
        val inamhiMm: Double? = null,
        val reports: Int = 0,
    )

    @Composable
    private fun RainNowCard(context: Context, location: Location, forecastLine: String) {
        val baseInputs = androidx.compose.runtime.remember(location) { forecastInputs(location) }
        // Reset remembered producer state immediately when changing location, including out of coverage.
        val ecuador by key(location.formattedId, location.latitude, location.longitude) {
            produceState(initialValue = EcuadorData()) {
                if (!InamhiPointForecast.covers(location.latitude, location.longitude)) return@produceState
                val es = Locale.forLanguageTag("es-EC")
                val gauges = try {
                    QuitoRainGauges.nearby(location.latitude, location.longitude, limit = 3)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    emptyList()
                }
                val nearestFresh = gauges.firstOrNull {
                    it.connected && it.precipitationMm?.let { mm -> mm.isFinite() && mm >= 0.0 } == true
                }
                val inamhi = try {
                    InamhiPointForecast.at(location.latitude, location.longitude)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    null
                }
                // National sample is filtered locally; no automatic community query transmits our coordinates.
                val reports = if (AlertaEcCommunity.isConfigured) {
                    val sample = (AlertaEcCommunity.recentReports(null, null, hours = 3)
                        as? AlertaEcCommunity.Result.Ok)?.value.orEmpty()
                    AlertaEcRainRisk.countRainReports(sample.filter {
                        CommunityReportLocationPolicy.isNearby(location.latitude, location.longitude, it.latitude, it.longitude)
                    }.map { it.category })
                } else 0
                ensureActive()
                value = EcuadorData(
                    lines = listOfNotNull(
                        if (gauges.isEmpty()) {
                            "Estaciones cercanas: no hay mediciones disponibles para este punto."
                        } else {
                            "Estaciones cercanas (la estación no representa automáticamente tu domicilio):\n" +
                                gauges.joinToString("\n") { gauge ->
                                    val distance = String.format(es, "%.1f km", gauge.distanceKm)
                                    val validMm = gauge.precipitationMm?.takeIf { it.isFinite() && it >= 0.0 }
                                    val value = validMm?.let { String.format(es, "%.1f mm / 2 h", it) } ?: "sin dato"
                                    val time = gauge.retrievedAtMillis?.let {
                                        SimpleDateFormat("HH:mm", es).apply { timeZone = location.timeZone }.format(Date(it))
                                    } ?: "sin hora"
                                    val status = if (gauge.connected && validMm != null) "conectada" else "sin medición"
                                    "• EPMAPS ${gauge.station.code} ${gauge.station.name}: $value · $distance · consulta $time · $status · pluviómetro"
                                }
                        },
                        inamhi?.precipitation3hMm?.let { String.format(es, "INAMHI WRF: %.1f mm en 3 h", it) },
                        if (reports > 0) "Reportes cercanos de lluvia/inundación: $reports (muestra nacional limitada)" else null,
                    ),
                    measuredMm = nearestFresh?.precipitationMm,
                    inamhiMm = inamhi?.precipitation3hMm,
                    reports = reports,
                )
            }
        }
        val ecuadorLines = ecuador.lines
        val risk = AlertaEcRainRisk.evaluate(
            baseInputs.copy(
                measuredLastTwoHoursMm = ecuador.measuredMm,
                inamhi3hMm = ecuador.inamhiMm,
                communityReports = ecuador.reports,
            )
        )
        val condition = AlertaEcHomeCondition.classify(homeConditionInput(location, risk))
        var showWhy by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
        ElevatedCard(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "${condition.icon} ${condition.title}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = condition.risk,
                    style = MaterialTheme.typography.titleMedium,
                    color = when (risk.level) {
                        AlertaEcRainRisk.Level.CALM -> androidx.compose.ui.graphics.Color(0xFF43A047)
                        AlertaEcRainRisk.Level.WATCH -> androidx.compose.ui.graphics.Color(0xFFFFC107)
                        AlertaEcRainRisk.Level.CAUTION -> androidx.compose.ui.graphics.Color(0xFFFF8F00)
                        AlertaEcRainRisk.Level.DANGER -> androidx.compose.ui.graphics.Color(0xFFE53935)
                        AlertaEcRainRisk.Level.UNKNOWN -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
                Text(
                    text = condition.skyDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = condition.precipitationNow,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = condition.nextHour,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = condition.recommendation,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                androidx.compose.material3.TextButton(onClick = { showWhy = !showWhy }) {
                    Text(if (showWhy) "Ocultar el porqué ▲" else "¿Por qué este nivel? ▼")
                }
                if (showWhy) {
                    risk.reasons.forEach {
                        Text("• $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                    val forecastUpdatedAt = location.weather?.base?.forecastUpdateTime
                    val updateText = forecastUpdatedAt?.let {
                        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).apply {
                            timeZone = location.timeZone
                        }.format(it)
                    } ?: "sin fecha de actualización"
                    Text(
                        "Fuente del pronóstico: ${location.forecastSource}; " +
                            "actualizado: $updateText; " +
                            "coordenadas: ${String.format(Locale.US, "%.5f, %.5f", location.latitude, location.longitude)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        AlertaEcRainRisk.Level.entries.joinToString("\n") { "${it.emoji} ${it.label}: ${it.advice}" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "Guía orientativa de ALERTA EC; no reemplaza los avisos de la SNGR ni del INAMHI.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                ecuadorLines.forEach {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                // Phone: one button per line, full width and centred, so no word is cut.
                // Android TV / tablets: side by side. Both keep the neon focus and no purple fill.
                androidx.compose.foundation.layout.BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val openMap: @Composable () -> Unit = {
                        Text(
                            "🗺️ Abrir mapa",
                            maxLines = 1,
                            softWrap = false,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                    }
                    val support: @Composable () -> Unit = {
                        Text(
                            "🤝 Colaborar",
                            maxLines = 1,
                            softWrap = false,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                    }
                    val mapAction = { context.startActivity(Intent(context, MapActivity::class.java)) }
                    if (maxWidth < 420.dp) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            NeonButton(onClick = mapAction, modifier = Modifier.fillMaxWidth()) { openMap() }
                            NeonButton(onClick = { showSupportBlock() }, modifier = Modifier.fillMaxWidth()) { support() }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            NeonButton(onClick = mapAction, modifier = Modifier.weight(1f)) { openMap() }
                            NeonButton(onClick = { showSupportBlock() }, modifier = Modifier.weight(1f)) { support() }
                        }
                    }
                }
            }
        }
    }

    /** Scrolls the home list to the support block and gives it focus (Android TV remote). */
    private fun showSupportBlock() {
        val list = itemView.parent as? RecyclerView ?: return
        val position = (list.adapter as? MainAdapter)?.supportPosition()?.takeIf { it >= 0 } ?: return
        list.scrollToPosition(position)
        list.postOnAnimation { list.findViewHolderForAdapterPosition(position)?.itemView?.requestFocus() }
    }
}
