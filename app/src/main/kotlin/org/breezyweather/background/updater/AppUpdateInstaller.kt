package org.breezyweather.background.updater

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import androidx.core.net.toUri
import org.breezyweather.BuildConfig
import org.breezyweather.background.updater.model.Release
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.net.HttpURLConnection
import java.net.URL
import android.os.StatFs
import java.util.zip.ZipFile
import javax.inject.Inject

/**
 * Descarga la APK de un release de GitHub y abre el instalador del sistema.
 * Android siempre pide confirmación al usuario; no instala en silencio.
 */
class AppUpdateInstaller @Inject constructor() {

    fun getApkUrl(release: Release): String? = release.getDownloadLink()

    /**
     * Descarga la APK en la caché privada de la app. Debe ejecutarse en un hilo de IO.
     *
     * @param onProgress porcentaje descargado (0..100), solo si el servidor informa el tamaño.
     */
    fun download(context: Context, release: Release, onProgress: (Int) -> Unit = {}): File {
        val asset = release.getDownloadAsset()
            ?: error("El manifiesto no contiene una APK compatible con este dispositivo")
        // Stable and preview releases share the same application and installer.
        // GitHub asset redirects are followed only after the source URL is allowlisted;
        // the downloaded APK is still checked against SHA-256 and the pinned certificate.
        val allowedDownload = asset.downloadLink.startsWith(ALLOWED_DOWNLOAD_PREFIX) ||
            asset.downloadLink.startsWith(ALLOWED_TEST_DOWNLOAD_PREFIX)
        require(allowedDownload) {
            "Dominio de descarga no autorizado para el canal ${BuildConfig.OTA_CHANNEL}"
        }
        require(asset.sha256.matches(SHA256_PATTERN)) {
            "El manifiesto no contiene un SHA-256 válido"
        }
        require(asset.bytes > 0L) {
            "El manifiesto no contiene el tamaño de la APK"
        }
        require(release.version.isNotBlank()) {
            "El manifiesto no contiene una versión"
        }
        require(release.versionCode != null && release.versionCode > BuildConfig.VERSION_CODE) {
            "El manifiesto no contiene un versionCode superior"
        }
        require(release.certificateSha256?.lowercase() == PRODUCTION_CERTIFICATE_SHA256) {
            "El manifiesto no contiene el certificado de producción fijado"
        }
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        val target = File(dir, "Alerta-EC-update.apk")
        val partial = File(dir, "Alerta-EC-update.apk.part")

        require(asset.bytes <= 0L || StatFs(context.cacheDir.path).availableBytes > asset.bytes + 5L * 1024L * 1024L) {
            "No hay espacio suficiente para descargar la actualización"
        }
        val existingBytes = partial.takeIf { it.exists() }?.length() ?: 0L
        val connection = (URL(asset.downloadLink).openConnection() as HttpURLConnection).apply {
            // GitHub Release assets redirige al CDN oficial. El APK solo se acepta tras
            // comprobar SHA-256, applicationId, versionCode y certificado fijado.
            instanceFollowRedirects = true
            connectTimeout = 15_000
            readTimeout = 30_000
            if (existingBytes > 0L) setRequestProperty("Range", "bytes=$existingBytes-")
        }
        var completed = false
        try {
            connection.connect()
            val code = connection.responseCode
            if (code !in 200..299) {
                error("No se pudo descargar la actualización (HTTP $code)")
            }
            val append = existingBytes > 0L && code == HttpURLConnection.HTTP_PARTIAL
            if (!append) {
                partial.delete()
            }
            val initial = if (append) existingBytes else 0L
            val total = connection.contentLengthLong + initial
            connection.inputStream.use { raw -> BufferedInputStream(raw).use { input ->
                FileOutputStream(partial, append).use { output ->
                    val buffer = ByteArray(8 * 1024)
                    var copied = initial
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        copied += read
                        if (total > 0) onProgress((copied * 100 / total).toInt())
                    }
                }
            } }
            require(asset.bytes <= 0L || partial.length() == asset.bytes) {
                "El tamaño de la APK no coincide con el manifiesto"
            }
            require(sha256(partial) == asset.sha256) {
                "La huella SHA-256 de la APK no coincide con el manifiesto"
            }
            validateApk(context, partial, release)
            if (target.exists()) target.delete()
            check(partial.renameTo(target)) { "No se pudo conservar la descarga verificada" }
            completed = true
        } finally {
            connection.disconnect()
            if (completed && partial.exists()) partial.delete()
        }
        return target
    }

    @Deprecated("Usa download(context, release, onProgress) para validar el manifiesto")
    fun download(context: Context, url: String, onProgress: (Int) -> Unit = {}): File = error(
        "La descarga sin manifiesto firmado está deshabilitada: $url"
    )

    @Suppress("DEPRECATION")
    private fun validateApk(context: Context, file: File, release: Release) {
        val archiveFlags = android.content.pm.PackageManager.GET_META_DATA or
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES
            } else {
                android.content.pm.PackageManager.GET_SIGNATURES
            }
        val info = context.packageManager.getPackageArchiveInfo(file.absolutePath, archiveFlags)
            ?: error("El archivo descargado no es una APK válida")
        require(info.packageName == BuildConfig.APPLICATION_ID) {
            "applicationId inesperado en la APK"
        }
        require(PackageInfoCompat.getLongVersionCode(info) > BuildConfig.VERSION_CODE) {
            "La actualización no tiene un versionCode superior"
        }
        val declaredVersionCode = release.versionCode
            ?: error("El manifiesto no contiene versionCode")
        require(PackageInfoCompat.getLongVersionCode(info) == declaredVersionCode.toLong()) {
            "El versionCode de la APK no coincide con el manifiesto"
        }
        val actualCertificate = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            info.signingInfo?.apkContentsSigners?.firstOrNull()?.let(::certificateSha256)
        } else {
            @Suppress("DEPRECATION")
            info.signatures?.firstOrNull()?.let(::certificateSha256)
        }
        require(actualCertificate == PRODUCTION_CERTIFICATE_SHA256) {
            "El certificado de la APK no coincide con producción"
        }
        require(hasCompatibleAbi(file)) {
            "La APK no contiene una ABI compatible con este dispositivo"
        }
        release.minimumVersionCode?.let { minimum ->
            require(BuildConfig.VERSION_CODE >= minimum) { "Esta versión no es compatible con la actualización" }
        }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun certificateSha256(signature: android.content.pm.Signature): String =
        MessageDigest.getInstance("SHA-256").digest(signature.toByteArray())
            .joinToString("") { "%02x".format(it) }

    private fun hasCompatibleAbi(file: File): Boolean {
        ZipFile(file).use { zip ->
            val supported = android.os.Build.SUPPORTED_ABIS.toSet()
            return zip.entries().asSequence().any { entry ->
                val abi = entry.name.removePrefix("lib/").substringBefore('/')
                entry.name.startsWith("lib/") && abi in supported
            } || zip.entries().asSequence().none { it.name.startsWith("lib/") }
        }
    }

    companion object {
        private const val ALLOWED_DOWNLOAD_PREFIX = "https://clicktvdigital.github.io/Alerta-EC/apk/"
        private const val ALLOWED_TEST_DOWNLOAD_PREFIX = "https://github.com/clicktvdigital/Alerta-EC/releases/download/"
        private val SHA256_PATTERN = Regex("[0-9a-f]{64}")
        // Pin local de confianza; nunca se sustituye por el valor recibido del manifiesto.
        private const val PRODUCTION_CERTIFICATE_SHA256 =
            "06badd26afa4dfe2653209d6d4e9431ef4cffbd535c9d55297aa24f8df7a125e"
    }

    fun canInstallPackages(context: Context): Boolean {
        return android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.O ||
            context.packageManager.canRequestPackageInstalls()
    }

    /** Pantalla del sistema para permitir instalar apps desde esta app. */
    fun unknownSourcesSettingsIntent(context: Context): Intent {
        return Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            "package:${context.packageName}".toUri()
        ).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }
    }

    /** Intent que abre el instalador de Android con la APK descargada. */
    fun installIntent(context: Context, apk: File): Intent {
        val uri = FileProvider.getUriForFile(
            context,
            "${BuildConfig.APPLICATION_ID}.fileprovider",
            apk
        )
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
}
