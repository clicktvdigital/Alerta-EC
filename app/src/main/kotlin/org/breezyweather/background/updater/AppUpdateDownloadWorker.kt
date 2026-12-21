package org.breezyweather.background.updater

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import org.breezyweather.background.updater.model.Release
import org.breezyweather.background.updater.model.ReleaseAsset
import java.util.UUID

@HiltWorker
class AppUpdateDownloadWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: androidx.work.WorkerParameters,
    private val installer: AppUpdateInstaller,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val input = inputData
        val asset = ReleaseAsset(
            profile = input.getString(KEY_PROFILE).orEmpty(),
            fileName = input.getString(KEY_FILE_NAME).orEmpty(),
            downloadLink = input.getString(KEY_URL).orEmpty(),
            sha256 = input.getString(KEY_SHA256).orEmpty(),
            bytes = input.getLong(KEY_BYTES, 0L),
        )
        val release = Release(
            version = input.getString(KEY_VERSION).orEmpty(),
            info = input.getString(KEY_INFO).orEmpty(),
            releaseLink = "",
            assets = listOf(asset.downloadLink),
            versionCode = input.getInt(KEY_VERSION_CODE, 0),
            minimumVersionCode = input.getInt(KEY_MIN_VERSION_CODE, 0).takeIf { it > 0 },
            certificateSha256 = input.getString(KEY_CERTIFICATE),
            assetMetadata = listOf(asset),
        )
        return try {
            val apk = installer.download(applicationContext, release) { progress ->
                setProgressAsync(workDataOf(KEY_PROGRESS to progress))
            }
            // A notification failure must not invalidate an APK that already passed verification.
            runCatching { AppUpdateNotifier(applicationContext).promptReadyToInstall(release) }
                .onFailure { android.util.Log.w("AlertaEcOTA", "No se pudo mostrar el aviso", it) }
            Result.success(
                workDataOf(
                    KEY_APK_PATH to apk.absolutePath,
                    KEY_VERSION to release.version,
                    KEY_INFO to release.info,
                    KEY_VERSION_CODE to (release.versionCode ?: 0),
                    KEY_SHA256 to asset.sha256,
                    KEY_BYTES to asset.bytes,
                )
            )
        } catch (error: java.io.IOException) {
            Result.retry()
        } catch (error: Exception) {
            Result.failure(workDataOf(KEY_ERROR to (error.message ?: "No se pudo verificar la actualización")))
        }
    }

    companion object {
        const val KEY_PROGRESS = "progress"
        const val KEY_APK_PATH = "apk_path"
        const val KEY_ERROR = "error"
        private const val KEY_PROFILE = "profile"
        private const val KEY_FILE_NAME = "file_name"
        private const val KEY_URL = "url"
        internal const val KEY_SHA256 = "sha256"
        internal const val KEY_BYTES = "bytes"
        internal const val KEY_VERSION = "version"
        internal const val KEY_INFO = "info"
        internal const val KEY_VERSION_CODE = "version_code"
        private const val KEY_MIN_VERSION_CODE = "min_version_code"
        private const val KEY_CERTIFICATE = "certificate"
        const val UNIQUE_NAME = "alertaec-ota-download"

        fun enqueue(context: Context, release: Release): UUID {
            val asset = release.getDownloadAsset()
                ?: error("El manifiesto no contiene una APK compatible y verificable")
            val data = Data.Builder()
                .putString(KEY_PROFILE, asset.profile)
                .putString(KEY_FILE_NAME, asset.fileName)
                .putString(KEY_URL, asset.downloadLink)
                .putString(KEY_SHA256, asset.sha256)
                .putLong(KEY_BYTES, asset.bytes)
                .putString(KEY_VERSION, release.version)
                .putString(KEY_INFO, release.info)
                .putInt(KEY_VERSION_CODE, release.versionCode ?: 0)
                .putInt(KEY_MIN_VERSION_CODE, release.minimumVersionCode ?: 0)
                .putString(KEY_CERTIFICATE, release.certificateSha256)
                .build()
            val request = OneTimeWorkRequestBuilder<AppUpdateDownloadWorker>()
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .setInputData(data)
                .addTag(UNIQUE_NAME)
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                UNIQUE_NAME,
                androidx.work.ExistingWorkPolicy.KEEP,
                request
            )
            return request.id
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_NAME)
        }
    }
}
