package org.breezyweather.ui.support

import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.text.InputType
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RatingBar
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.FileProvider
import androidx.fragment.app.DialogFragment
import org.breezyweather.background.location.ActiveLocationController
import java.io.File
import java.util.Date
import org.breezyweather.alertaec.community.AlertaEcCommunity
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope

/** Formulario nativo independiente de la tarjeta Compose reciclable de Inicio.
 * Las pruebas de Android deben verificar IME, URI, retorno de cámara y chooser.
 */
class AlertaEcFeedbackDialog : DialogFragment() {
    companion object {
        private const val TEMP_REPORT_PREFIX = "alerta_ec_report_"
        private const val TEMP_REPORT_MAX_AGE_MS = 48L * 60L * 60L * 1000L

        fun create(isReport: Boolean) = AlertaEcFeedbackDialog().apply {
            arguments = Bundle().apply { putBoolean("isReport", isReport) }
        }
    }
    private var selectedUri: Uri? = null
    private var mediaUriPending: Uri? = null
    private var attachedLabel: TextView? = null
    private var attachedMime: String? = null
    private var mediaFilePending: File? = null

    private val pickMedia = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            if (!acceptAttachment(uri)) return@registerForActivityResult
            runCatching {
                requireContext().contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            showAttached("Archivo seleccionado")
        }
    }
    private val takePhoto = registerForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok && mediaUriPending != null) {
            val uri = mediaUriPending
            if (uri != null && isWithinAttachmentLimit(uri)) {
                selectedUri = uri
                attachedMime = "image/jpeg"
                showAttached("Fotografía tomada")
            } else {
                mediaFilePending?.delete()
                showMessage("No se pudo verificar una fotografía válida de hasta 50 MB")
            }
        } else {
            mediaFilePending?.delete()
            showMessage("La fotografía no se guardó")
        }
        mediaFilePending = null
        mediaUriPending = null
    }
    private val takeVideo = registerForActivityResult(ActivityResultContracts.CaptureVideo()) { ok ->
        if (ok && mediaUriPending != null) {
            val uri = mediaUriPending
            if (uri != null && isWithinAttachmentLimit(uri)) {
                selectedUri = uri
                attachedMime = "video/mp4"
                showAttached("Video grabado")
            } else {
                mediaFilePending?.delete()
                showMessage("No se pudo verificar un video válido de hasta 50 MB")
            }
        } else {
            mediaFilePending?.delete()
            showMessage("El video no se guardó")
        }
        mediaFilePending = null
        mediaUriPending = null
    }

    private fun showMessage(message: String) {
        if (isAdded) Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }
    private fun showAttached(label: String) {
        if (!isAdded) return
        val size = runCatching {
            requireContext().contentResolver.openFileDescriptor(selectedUri!!, "r")?.use { it.statSize }
        }.getOrNull()
        attachedLabel?.text = "$label · ${attachedMime ?: "archivo"}" +
            (size?.takeIf { it > 0 }?.let { " · ${it / 1024} KB" } ?: "")
    }

    private fun acceptAttachment(uri: Uri): Boolean {
        if (!isAdded) return false
        val context = requireContext()
        val mime = runCatching { context.contentResolver.getType(uri)?.lowercase() }.getOrNull()
        val allowed = mime != null && (
            mime.startsWith("image/") || mime.startsWith("video/") || mime.startsWith("audio/")
        )
        if (!allowed) {
            showMessage("Tipo de archivo no compatible")
            return false
        }
        val size = runCatching {
            context.contentResolver.openFileDescriptor(uri, "r")?.use { it.statSize }
        }.getOrNull()
        if (!ReportAttachmentPolicy.hasValidSize(size)) {
            showMessage("Selecciona un archivo no vacío cuyo tamaño se pueda verificar (máximo 50 MB)")
            return false
        }
        selectedUri = uri
        attachedMime = mime
        return true
    }

    private fun isWithinAttachmentLimit(uri: Uri): Boolean = runCatching {
        requireContext().contentResolver.openFileDescriptor(uri, "r")?.use { descriptor ->
            ReportAttachmentPolicy.hasValidSize(descriptor.statSize)
        } ?: false
    }.getOrDefault(false)
    private fun launchAttachmentAction(message: String, action: () -> Unit) {
        try {
            action()
        } catch (_: ActivityNotFoundException) {
            clearPendingCapture()
            showMessage(message)
        } catch (_: SecurityException) {
            clearPendingCapture()
            showMessage("No se dispone de permiso para abrir esta función")
        }
    }

    private fun clearPendingCapture() {
        mediaFilePending?.delete()
        mediaFilePending = null
        mediaUriPending = null
    }

    private fun tempUri(extension: String): Uri? = runCatching {
        val ctx = requireContext()
        val dir = ctx.externalCacheDir ?: error("Almacenamiento temporal no disponible")
        cleanupOldReportFiles(dir)
        val file = File.createTempFile(TEMP_REPORT_PREFIX, ".$extension", dir)
        mediaFilePending = file
        runCatching {
            FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
        }.getOrElse {
            file.delete()
            throw it
        }
    }.getOrNull()

    override fun onDestroyView() {
        mediaFilePending?.delete()
        mediaFilePending = null
        mediaUriPending = null
        attachedLabel = null
        super.onDestroyView()
    }

    /** Solo inspecciona archivos directos de externalCacheDir con nuestro prefijo. */
    private fun cleanupOldReportFiles(dir: File) {
        val now = System.currentTimeMillis()
        val canonicalDir = runCatching { dir.canonicalFile }.getOrNull() ?: return
        runCatching { dir.listFiles().orEmpty() }.getOrDefault(emptyArray()).forEach { file ->
            val isOurFile = file.name.startsWith(TEMP_REPORT_PREFIX) &&
                runCatching { file.canonicalFile.parentFile == canonicalDir }.getOrDefault(false)
            val isOld = file.lastModified() > 0L && now - file.lastModified() > TEMP_REPORT_MAX_AGE_MS
            if (isOurFile && file.isFile && isOld) runCatching { file.delete() }
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val context = requireContext()
        val isReport = requireArguments().getBoolean("isReport")
        val dp = context.resources.displayMetrics.density
        fun d(n: Int) = (n * dp + 0.5f).toInt()
        val column = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(d(18), d(12), d(18), d(12))
        }
        val scroll = ScrollView(context).apply {
            isFillViewport = false
            addView(column)
        }
        fun description(t: String) = TextView(context).apply {
            text = t
            textSize = 14f
            setPadding(0, d(8), 0, d(8))
            column.addView(this)
        }
        fun button(t: String, action: () -> Unit) = Button(context).apply {
            text = t
            isAllCaps = false
            setOnClickListener { action() }
            column.addView(this)
        }
        val rating = if (!isReport) RatingBar(context).apply {
            numStars = 5
            stepSize = 1f
            column.addView(this)
        } else null
        val categories = arrayOf("Lluvia intensa", "Inundación", "Deslizamiento", "Rayos", "Otro fenómeno", "Error de aplicación")
        val spinner = if (isReport) Spinner(context).apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, categories)
            column.addView(this)
        } else null
        val severity = if (isReport) {
            description("Gravedad")
            Spinner(context).apply {
                adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, AlertaEcCommunity.SEVERITIES)
                column.addView(this)
            }
        } else null
        description(if (isReport) "¿Qué ocurrió y cuándo?" else "Escribe tu opinión sobre ALERTA EC")
        val input = EditText(context).apply {
            hint = if (isReport) "Describe lo observado..." else "Escribe tu reseña..."
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            isSingleLine = false
            minLines = 3
            maxLines = 6
            setHorizontallyScrolling(false)
        }
        column.addView(input)
        if (isReport) {
            description("🔒 Al fotografiar o grabar, enfoca el agua, el cauce o el daño: sin rostros, placas ni documentos.")
        }
        attachedLabel = if (isReport) description("Sin archivos adjuntos") else null
        if (isReport) {
            button("🖼️ Adjuntar fotografía") {
                launchAttachmentAction("No hay selector de archivos disponible en este dispositivo") {
                    pickMedia.launch(arrayOf("image/*"))
                }
            }
            button("🎞️ Adjuntar video") {
                launchAttachmentAction("No hay selector de archivos disponible en este dispositivo") {
                    pickMedia.launch(arrayOf("video/*"))
                }
            }
            button("🎵 Adjuntar audio") {
                launchAttachmentAction("No hay selector de archivos disponible en este dispositivo") {
                    pickMedia.launch(arrayOf("audio/*"))
                }
            }
            button("📷 Tomar fotografía") {
                tempUri("jpg")?.let { uri ->
                    mediaUriPending = uri
                    launchAttachmentAction("No hay cámara disponible en este dispositivo") { takePhoto.launch(uri) }
                }
                    ?: showMessage("No se pudo preparar la cámara")
            }
            button("🎥 Grabar video") {
                tempUri("mp4")?.let { uri ->
                    mediaUriPending = uri
                    launchAttachmentAction("No hay videocámara disponible en este dispositivo") { takeVideo.launch(uri) }
                }
                    ?: showMessage("No se pudo preparar la videocámara")
            }
            button("Quitar archivo") {
                selectedUri = null; attachedMime = null
                attachedLabel?.text = "Sin archivos adjuntos"
            }
        }
        val includeGps = if (isReport) CheckBox(context).apply {
            text = "Adjuntar ubicación GPS reciente (voluntario)"
            isChecked = false
            column.addView(this)
        } else null
        if (isReport) {
            description(
                if (AlertaEcCommunity.isConfigured) {
                    "«Publicar en la comunidad» lo comparte con otros usuarios de ALERTA EC (sin tu nombre; " +
                        "el GPS, si lo marcas, se redondea a ~1 km; los archivos adjuntos no se publican). " +
                        "No es atención de emergencias: ante peligro llama al ECU 911."
                } else {
                    "Este formulario prepara un reporte voluntario para enviarlo por la aplicación que elijas. " +
                        "No es atención de emergencias: ante peligro llama al ECU 911."
                }
            )
        }
        val dialog = AlertDialog.Builder(context)
            .setTitle(if (isReport) "📢 Reporte ALERTA EC" else "⭐ Reseña ALERTA EC")
            .setView(scroll)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Elegir dónde enviar", null)
            .apply { if (AlertaEcCommunity.isConfigured) setNeutralButton("Publicar en la comunidad", null) }
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL)?.setOnClickListener { publishButton ->
                val body = input.text.toString().trim()
                if (body.length < 5) { input.error = "Escribe al menos 5 caracteres"; input.requestFocus(); return@setOnClickListener }
                val stars = rating?.rating?.toInt() ?: 0
                if (!isReport && stars !in 1..5) { showMessage("Selecciona de 1 a 5 estrellas"); return@setOnClickListener }
                val snapshot = if (includeGps?.isChecked == true) ActiveLocationController.getLatest(context) else null
                val recent = snapshot?.takeIf { System.currentTimeMillis() - it.timestamp in 0L..600_000L }
                publishButton.isEnabled = false
                showMessage("Publicando…")
                lifecycleScope.launch {
                    val result = if (isReport) {
                        AlertaEcCommunity.publishReport(
                            categories[spinner?.selectedItemPosition ?: 0],
                            AlertaEcCommunity.SEVERITIES[severity?.selectedItemPosition ?: 0],
                            body,
                            recent?.latitude,
                            recent?.longitude
                        )
                    } else {
                        AlertaEcCommunity.publishReview(stars, body)
                    }
                    when (result) {
                        is AlertaEcCommunity.Result.Ok -> {
                            showMessage(if (isReport) "Reporte publicado en la comunidad. ¡Gracias!" else "Reseña enviada. ¡Gracias!")
                            dismissAllowingStateLoss()
                        }
                        is AlertaEcCommunity.Result.Error -> {
                            publishButton.isEnabled = true
                            showMessage(result.message)
                        }
                    }
                }
            }
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val body = input.text.toString().trim()
                if (body.isBlank()) { input.error="Escribe un mensaje"; input.requestFocus(); return@setOnClickListener }
                if (!isReport) {
                    val stars = rating?.rating?.toInt() ?: 0
                    if (stars !in 1..5) { showMessage("Selecciona de 1 a 5 estrellas"); return@setOnClickListener }
                    val subject = "Reseña ALERTA EC"
                    val text = "Valoración: $stars/5\nComentario: $body"
                    val uri = Uri.parse("mailto:clicktvdigital@gmail.com?subject=" + Uri.encode(subject) + "&body=" + Uri.encode(text))
                    try {
                        startActivity(Intent(Intent.ACTION_SENDTO, uri))
                        dismissAllowingStateLoss()
                    } catch (e: Exception) { showMessage("No hay aplicación de correo disponible") }
                } else {
                    val snapshot = if (includeGps?.isChecked == true) ActiveLocationController.getLatest(context) else null
                    val gps = when {
                        includeGps?.isChecked != true -> "GPS: no compartido"
                        snapshot == null -> "GPS: sin posición guardada"
                        System.currentTimeMillis() - snapshot.timestamp !in 0L..120000L -> "GPS: posición antigua, no compartida"
                        else -> "GPS reciente: ${snapshot.latitude}, ${snapshot.longitude}; precisión horizontal: ${snapshot.accuracy ?: "no disponible"} m"
                    }
                    val subject = "Reporte ALERTA EC - ${categories[spinner?.selectedItemPosition ?: 0]}"
                    val text = "Reporte voluntario ALERTA EC\n$subject\nDescripción: $body\n$gps\nHora del teléfono: ${Date()}\nEnvío pendiente de confirmación por el usuario."
                    if (selectedUri?.let { !isWithinAttachmentLimit(it) } == true) {
                        showMessage("El archivo ya no está disponible o su tamaño no es válido. Quítalo o selecciona otro.")
                        return@setOnClickListener
                    }
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = if (selectedUri == null) "text/plain" else attachedMime ?: "application/octet-stream"
                        putExtra(Intent.EXTRA_SUBJECT, subject)
                        putExtra(Intent.EXTRA_TEXT, text)
                        selectedUri?.let { uri ->
                            putExtra(Intent.EXTRA_STREAM, uri)
                            clipData = ClipData.newRawUri("Evidencia ALERTA EC", uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                    }
                    try {
                        startActivity(Intent.createChooser(intent, "Elegir aplicación para enviar el reporte"))
                        dismissAllowingStateLoss()
                    } catch (e: Exception) { showMessage("No hay aplicación para compartir el reporte") }
                }
            }
            input.requestFocus()
            dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE or
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
            input.postDelayed({
                val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                imm?.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT)
            }, 180L)
        }
        return dialog
    }
}
