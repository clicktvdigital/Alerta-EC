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

/*
 * Taken from Mihon
 * Apache License, Version 2.0
 *
 * https://github.com/mihonapp/mihon/blob/d29b7c4e5735dc137d578d3bcb3da1f0a02573e8/data/src/main/java/tachiyomi/data/release/GithubRelease.kt
 */

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.breezyweather.background.updater.model.Release
import org.breezyweather.background.updater.model.ReleaseAsset

/**
 * Contains information about the latest release from GitHub.
 */
@Serializable
data class GithubRelease(
    @SerialName("tag_name") val version: String,
    @SerialName("body") val info: String,
    @SerialName("html_url") val releaseLink: String,
    @SerialName("assets") val assets: List<GitHubAssets>,
    @SerialName("draft") val draft: Boolean = false,
    @SerialName("prerelease") val prerelease: Boolean = false,
)

/**
 * Assets class containing download url.
 */
@Serializable
data class GitHubAssets(
    @SerialName("browser_download_url") val downloadLink: String,
    @SerialName("name") val fileName: String = "",
    @SerialName("size") val bytes: Long = 0L,
    @SerialName("digest") val digest: String? = null,
)

// Maps verified GitHub prerelease assets into the OTA release model.
val releaseMapper: (GithubRelease) -> Release = { githubRelease ->
    val versionCode = Regex("ALERTAEC_VERSION_CODE=(\\d+)")
        .find(githubRelease.info)?.groupValues?.getOrNull(1)?.toIntOrNull()
    val declaredSha256 = Regex("ALERTAEC_APK_SHA256=([0-9a-fA-F]{64})")
        .find(githubRelease.info)?.groupValues?.getOrNull(1)?.lowercase().orEmpty()
    val declaredBytes = Regex("ALERTAEC_APK_BYTES=(\\d+)")
        .find(githubRelease.info)?.groupValues?.getOrNull(1)?.toLongOrNull() ?: 0L
    val notes = githubRelease.info
        .replace(Regex("(?m)^<!-- ALERTAEC_(?:VERSION_CODE|APK_SHA256|APK_BYTES)=[^>]+ -->\\s*$"), "")
        .trim()
    val assets = githubRelease.assets.map { asset ->
        ReleaseAsset(
            profile = "universal",
            fileName = asset.fileName,
            downloadLink = asset.downloadLink,
            sha256 = asset.digest.orEmpty().substringAfter("sha256:", "").lowercase()
                .ifBlank { if (asset.fileName.endsWith(".apk", ignoreCase = true)) declaredSha256 else "" },
            bytes = asset.bytes.takeIf { it > 0L }
                ?: if (asset.fileName.endsWith(".apk", ignoreCase = true)) declaredBytes else 0L,
        )
    }
    Release(
        version = githubRelease.version,
        info = notes,
        releaseLink = githubRelease.releaseLink,
        assets = githubRelease.assets.map(GitHubAssets::downloadLink),
        versionCode = versionCode,
        certificateSha256 = "06badd26afa4dfe2653209d6d4e9431ef4cffbd535c9d55297aa24f8df7a125e",
        assetMetadata = assets,
    )
}
