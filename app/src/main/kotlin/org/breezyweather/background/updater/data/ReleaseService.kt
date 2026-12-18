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

package org.breezyweather.background.updater.data

import org.breezyweather.BuildConfig
import org.breezyweather.background.updater.model.Release
import org.breezyweather.background.updater.model.ReleaseAsset
import retrofit2.Retrofit
import javax.inject.Inject
import javax.inject.Named

/**
 * Taken from Mihon
 * Apache License, Version 2.0
 *
 * https://github.com/mihonapp/mihon/blob/02864ebd60ac9eb974a1b54b06368d20b0ca3ce5/data/src/main/java/tachiyomi/data/release/ReleaseServiceImpl.kt
 */
class ReleaseService @Inject constructor(
    @Named("JsonClient") val client: Retrofit.Builder,
) {

    /**
     * ALERTA EC publishes every signed build on its download site (GitHub Pages, version.json), not as a
     * GitHub Release, so that is the source of truth; GitHub Releases is only the fallback.
     */
    // Test builds read GitHub prereleases; customer builds keep the verified Pages manifest as source of truth.
    suspend fun latest(org: String, repository: String): Release =
        if (BuildConfig.OTA_CHANNEL == "testing") {
            fromGithub(org, repository, testing = true)
        } else {
            runCatching { fromDownloadSite() }.getOrElse { fromGithub(org, repository, testing = false) }
        }

    private fun fromDownloadSite(): Release {
        val connection = (java.net.URL("$DOWNLOAD_SITE_URL/version.json").openConnection() as java.net.HttpURLConnection)
            .apply {
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/json")
                useCaches = false
            }
        val body = try {
            check(connection.responseCode == 200) { "version.json HTTP ${connection.responseCode}" }
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
        val json = org.json.JSONObject(body)
        val version = json.getString("version")
        val notes = json.optJSONArray("release_notes")?.let { values ->
            (0 until values.length()).mapNotNull { values.optString(it).takeIf(String::isNotBlank) }
        }.orEmpty()
        val profiles = json.getJSONArray("perfiles")
        val pages = (0 until profiles.length()).associate {
            profiles.getJSONObject(it).let { p -> p.getString("perfil") to p.getString("pagina") }
        }
        val apks = (0 until profiles.length()).map { profiles.getJSONObject(it).getString("apk") }
        val metadata = (0 until profiles.length()).map { index ->
            profiles.getJSONObject(index).let { p ->
                ReleaseAsset(
                    profile = p.getString("perfil"),
                    fileName = p.optString("archivo", ""),
                    downloadLink = p.getString("apk"),
                    sha256 = p.optString("sha256", "").lowercase(),
                    bytes = p.optLong("bytes", 0L),
                )
            }
        }
        val isTv = runCatching {
            org.breezyweather.BreezyWeather.instance.packageManager
                .hasSystemFeature(android.content.pm.PackageManager.FEATURE_LEANBACK)
        }.getOrDefault(false)
        val profile = when {
            isTv -> "tv"
            android.os.Build.SUPPORTED_ABIS.firstOrNull() == "arm64-v8a" -> "celular"
            else -> "celular-v7"
        }
        return Release(
            version = version,
            info = notes.joinToString("\n") { "• $it" },
            releaseLink = pages[profile] ?: "$DOWNLOAD_SITE_URL/",
            assets = apks,
            versionCode = json.optInt("version_code", 0).takeIf { it > 0 },
            publishedAt = json.optString("published_at", null),
            minimumVersionCode = json.optInt("min_version_code", 0).takeIf { it > 0 },
            certificateSha256 = json.optString("certificate_sha256", "").lowercase().takeIf { it.isNotBlank() },
            assetMetadata = metadata,
        )
    }

    private suspend fun fromGithub(org: String, repository: String, testing: Boolean): Release {
        return client
            .baseUrl("https://api.github.com/")
            .build()
            .create(GithubApi::class.java)
            .getReleases(org, repository)
            .firstOrNull { !it.draft && it.prerelease == testing }
            ?.let(releaseMapper)
            ?: error(if (testing) "No hay versiones de prueba publicadas" else "No hay publicaciones estables disponibles en GitHub")
    }

    companion object {
        const val DOWNLOAD_SITE_URL = "https://clicktvdigital.github.io/Alerta-EC"
    }
}
