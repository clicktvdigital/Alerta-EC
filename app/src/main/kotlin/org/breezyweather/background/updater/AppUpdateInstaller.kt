package org.breezyweather.background.updater

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import org.breezyweather.BuildConfig
import org.breezyweather.background.updater.model.Release
import java.io.BufferedInputStream
import java.io.File
import java.security.MessageDigest
import java.net.HttpURLConnection
import java.net.URL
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
        require(asset.downloadLink.startsWith(ALLOWED_DOWNLOAD_PREFIX)) {
            "Dominio de descarga no autorizado"
        }
        require(asset.sha256.matches(SHA256_PATTERN)) {
            "El manifiesto no contiene un SHA-256 válido"
        }
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        val target = File(dir, "Alerta-EC-update.apk")
        val partial = File(dir, "Alerta-EC-update.apk.part")

        val connection = (URL(asset.downloadLink).openConnection() as HttpURLConnection).apply {
            // No se siguen redirecciones a dominios no autorizados.
            instanceFollowRedirects = false
            connectTimeout = 15_000
            readTimeout = 30_000
        }
        try {
            connection.connect()
            val code = connection.responseCode
            if (code !in 200..299) {
                error("No se pudo descargar la actualización (HTTP $code)")
            }
            val total = connection.contentLengthLong
            partial.delete()
            connection.inputStream.use { raw -> BufferedInputStream(raw).use { input ->
                partial.outputStream().use { output ->
                    val buffer = ByteArray(8 * 1024)
                    var copied = 0L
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
        } finally {
            connection.disconnect()
            if (partial.exists()) partial.delete()
        }
        return target
    }

    @Deprecated("Usa download(context, release, onProgress) para validar el manifiesto")
    fun download(context: Context, url: String, onProgress: (Int) -> Unit = {}): File = error(
        "La descarga sin manifiesto firmado está deshabilitada: $url"
    )

    private fun validateApk(context: Context, file: File, release: Release) {
        val info = context.packageManager.getPackageArchiveInfo(
            file.absolutePath,
            android.content.pm.PackageManager.GET_META_DATA
        ) ?: error("El archivo descargado no es una APK válida")
        require(info.packageName == BuildConfig.APPLICATION_ID) {
            "applicationId inesperado en la APK"
        }
        require(info.longVersionCode > BuildConfig.VERSION_CODE) {
            "La actualización no tiene un versionCode superior"
        }
        val expectedCertificate = release.certificateSha256
            ?.takeIf { it.matches(SHA256_PATTERN) }
            ?: error("El manifiesto no contiene el certificado esperado")
        val actualCertificate = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            info.signingInfo?.apkContentsSigners?.firstOrNull()?.let(::certificateSha256)
        } else {
            @Suppress("DEPRECATION")
            info.signatures?.firstOrNull()?.let(::certificateSha256)
        }
        require(actualCertificate == expectedCertificate) {
            "El certificado de la APK no coincide con producción"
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

    companion object {
        private const val ALLOWED_DOWNLOAD_PREFIX = "https://clicktvdigital.github.io/Alerta-EC/apk/"
        private val SHA256_PATTERN = Regex("[0-9a-f]{64}")
    }

    fun canInstallPackages(context: Context): Boolean {
        return context.packageManager.canRequestPackageInstalls()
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
