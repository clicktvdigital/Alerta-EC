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

package org.breezyweather.sources.android

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.Looper
import android.os.SystemClock
import androidx.core.location.LocationListenerCompat
import androidx.core.location.LocationManagerCompat
import androidx.core.location.LocationRequestCompat
import io.reactivex.rxjava3.core.Observable
import kotlinx.coroutines.rx3.rxObservable
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import org.breezyweather.common.exceptions.LocationAccessOffException
import org.breezyweather.common.exceptions.LocationException
import org.breezyweather.common.extensions.hasPermission
import org.breezyweather.common.source.LocationPositionWrapper
import org.breezyweather.common.source.LocationSource
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.seconds

@SuppressLint("MissingPermission")
class AndroidLocationService @Inject constructor() : LocationSource {

    override val id = "native"
    override val name = "Android"

    override fun requestLocation(context: Context): Observable<LocationPositionWrapper> = rxObservable {
        if (!hasPermissions(context)) throw LocationException()
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        if (!LocationManagerCompat.isLocationEnabled(manager)) throw LocationAccessOffException()
        val fine = context.hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)
        val providers = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(LocationManager.FUSED_PROVIDER)
            if (fine) add(LocationManager.GPS_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
        }.filter { it in manager.allProviders && manager.isProviderEnabled(it) }
        if (providers.isEmpty()) throw LocationException()

        // Android TV has no GPS and does not move: a last known fix (Wi-Fi/IP based) up to TV_MAX_AGE old is used
        // right away, so "current location" refreshes immediately instead of waiting for a new fix that never comes.
        val television = context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
        if (television) {
            providers.mapNotNull { runCatching { manager.getLastKnownLocation(it) }.getOrNull() }
                .filter { ageMillis(it) in 0..TV_MAX_AGE_MILLIS }
                .maxWithOrNull(LOCATION_COMPARATOR)
                ?.let { known ->
                    send(known.toWrapper())
                    return@rxObservable
                }
        }

        var callbackBest: Location? = null
        val measured = withTimeoutOrNull(if (television) TV_TIMEOUT_MILLIS else TIMEOUT_MILLIS) {
            suspendCancellableCoroutine<Location?> { continuation ->
                val requestedProviders = providers.toMutableSet()
                val respondedProviders = mutableSetOf<String>()
                val listener = object : LocationListenerCompat {
                    override fun onLocationChanged(location: Location) {
                        if (!isRecent(location) || !continuation.isActive) return
                        synchronized(requestedProviders) {
                            if (!continuation.isActive) return
                            if (isBetterLocation(location, callbackBest)) callbackBest = location
                            location.provider?.let(respondedProviders::add)
                            // Only a good GNSS fix ends the wait early. A Wi-Fi/cell (NETWORK) fix is kept as a fallback
                            // and never stops the GPS from answering: that is what made "current" locations 5+ km wide.
                            if (respondedProviders.containsAll(requestedProviders) || location.isGoodGnssFix()) {
                                manager.removeUpdates(this)
                                continuation.resume(callbackBest)
                            }
                        }
                    }
                }
                continuation.invokeOnCancellation { manager.removeUpdates(listener) }
                val request = LocationRequestCompat.Builder(1000)
                    .setQuality(
                        if (fine) LocationRequestCompat.QUALITY_HIGH_ACCURACY
                        else LocationRequestCompat.QUALITY_BALANCED_POWER_ACCURACY
                    )
                    .build()
                providers.forEach { provider ->
                    try {
                        LocationManagerCompat.requestLocationUpdates(
                            manager, provider, request, listener, Looper.getMainLooper()
                        )
                    } catch (_: Exception) {
                        synchronized(requestedProviders) {
                            requestedProviders.remove(provider)
                        }
                    }
                }
                synchronized(requestedProviders) {
                    if (continuation.isActive) {
                        if (requestedProviders.isEmpty()) {
                            continuation.resume(null)
                        } else if (respondedProviders.containsAll(requestedProviders)) {
                            manager.removeUpdates(listener)
                            continuation.resume(callbackBest)
                        }
                    }
                }
            }
        }
        val fallbackCandidates = providers.mapNotNull { manager.getLastKnownLocation(it) } +
            listOfNotNull(callbackBest)
        val selected = measured ?: fallbackCandidates
            .filter { isRecent(it) }
            .maxWithOrNull(SELECTION_COMPARATOR)
            ?: throw LocationException()

        send(selected.toWrapper())
    }

    private fun Location.toWrapper() = LocationPositionWrapper(
        latitude = latitude,
        longitude = longitude,
        altitude = if (hasAltitude()) altitude else null,
        accuracy = if (hasAccuracy()) accuracy else null,
        timestampMillis = time,
        provider = provider
    )

    private fun ageMillis(location: Location): Long =
        if (location.elapsedRealtimeNanos > 0L) {
            (SystemClock.elapsedRealtimeNanos() - location.elapsedRealtimeNanos) / 1_000_000L
        } else {
            System.currentTimeMillis() - location.time
        }

    override val permissions: Array<String>
        get() = arrayOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION
        )

    companion object {
        private val TIMEOUT_MILLIS = 15.seconds.inWholeMilliseconds
        private val TV_TIMEOUT_MILLIS = 6.seconds.inWholeMilliseconds
        private const val TV_MAX_AGE_MILLIS = 24L * 60 * 60 * 1000

        private val LOCATION_COMPARATOR = Comparator<Location> { first, second ->
            val firstElapsed = first.elapsedRealtimeNanos
            val secondElapsed = second.elapsedRealtimeNanos
            if (firstElapsed > 0L && secondElapsed > 0L && firstElapsed != secondElapsed) {
                firstElapsed.compareTo(secondElapsed)
            } else if (first.time != second.time) {
                first.time.compareTo(second.time)
            } else {
                val firstAccuracy = if (first.hasAccuracy()) first.accuracy else Float.MAX_VALUE
                val secondAccuracy = if (second.hasAccuracy()) second.accuracy else Float.MAX_VALUE
                secondAccuracy.compareTo(firstAccuracy)
            }
        }

        /** Real GNSS (GPS/FUSED) beats NETWORK; within the same kind, the newer fix wins. */
        private val SELECTION_COMPARATOR = Comparator<Location> { first, second ->
            val firstGnss = first.isGnss()
            val secondGnss = second.isGnss()
            if (firstGnss != secondGnss) {
                if (firstGnss) 1 else -1
            } else {
                LOCATION_COMPARATOR.compare(first, second)
            }
        }

        private const val GOOD_GNSS_ACCURACY_M = 50f

        private fun Location.isGnss(): Boolean =
            provider == LocationManager.GPS_PROVIDER || provider == LocationManager.FUSED_PROVIDER

        private fun Location.isGoodGnssFix(): Boolean =
            isGnss() && (!hasAccuracy() || accuracy <= GOOD_GNSS_ACCURACY_M)

        private fun isBetterLocation(candidate: Location, current: Location?): Boolean =
            current == null || SELECTION_COMPARATOR.compare(candidate, current) > 0

        private fun isRecent(location: Location): Boolean {
            val nowNanos = SystemClock.elapsedRealtimeNanos()
            val ageNanos = nowNanos - location.elapsedRealtimeNanos
            val monotonicRecent = location.elapsedRealtimeNanos > 0L &&
                ageNanos in 0..1_800_000_000_000L
            val wallAge = System.currentTimeMillis() - location.time
            val wallRecent = location.time > 0L && wallAge in 0..1_800_000L
            return (monotonicRecent || wallRecent) &&
                location.latitude.isFinite() && location.latitude in -90.0..90.0 &&
                location.longitude.isFinite() && location.longitude in -180.0..180.0
        }
    }
}
