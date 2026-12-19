package org.breezyweather.alertaec.accessibility

import android.app.Activity
import android.app.KeyguardManager
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.view.accessibility.AccessibilityManager
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import org.breezyweather.BuildConfig
import org.breezyweather.domain.settings.SettingsManager
import java.lang.ref.WeakReference

/** Short, local speech only while the requesting activity is visible. No service or audio backlog. */
object AlertVoice {
    private fun voiceRank(locale: java.util.Locale): Int = when (locale.country.uppercase(java.util.Locale.ROOT)) {
        "EC" -> 0
        "419", "MX", "CO", "PE", "US", "AR", "CL", "VE", "BO", "UY", "PY", "CR", "PA", "GT", "DO", "HN", "SV", "NI", "PR", "CU" -> 1
        "" -> 2
        else -> 3
    }

    private val handler = Handler(Looper.getMainLooper())
    private var screen = WeakReference<Activity>(null)
    private var ready = false
    private var engine: TextToSpeech? = null
    private var audio: AudioManager? = null
    private var focus: AudioFocusRequest? = null
    private var generation = 0
    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        if (change != AudioManager.AUDIOFOCUS_GAIN) stop()
    }

    fun resume(activity: Activity) {
        screen = WeakReference(activity)
        ready = false
    }

    /** Called only after interaction with the loaded main screen, outside the introduction. */
    fun ready() { ready = true }

    fun pause() {
        ready = false
        screen.clear()
        stop()
    }

    fun stop() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            handler.post { stop() }
            return
        }
        generation++
        handler.removeCallbacksAndMessages(null)
        engine?.stop()
        engine?.shutdown()
        engine = null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focus?.let { audio?.abandonAudioFocusRequest(it) }
        } else {
            @Suppress("DEPRECATION")
            audio?.abandonAudioFocus(focusListener)
        }
        focus = null
        audio = null
    }

    fun alert(context: Context, channel: String, phenomenon: String) {
        handler.post {
            val activity = screen.get() ?: return@post
            if (!ready) return@post
            speak(activity, channel, AlertVoicePolicy.summary(phenomenon), false) { }
        }
    }


    private var lastBgSpokenKey: String = ""
    private var lastBgSpokenAt: Long = 0L
    private var bgEngine: TextToSpeech? = null
    // Separate from [handler]: stop() on activity pause must not cancel background alerts.
    private val bgHandler = Handler(Looper.getMainLooper())

    /** Lets the phenomenon sound of the notification play before the voice starts. */
    const val VOICE_AFTER_SOUND_MILLIS = 1_500L

    fun speakFromBackground(
        context: Context,
        text: String,
        dedupeKey: String = text,
        delayMillis: Long = VOICE_AFTER_SOUND_MILLIS,
    ) {
        if (text.isBlank()) return
        val appCtx = context.applicationContext
        bgHandler.postDelayed({ speakQueued(appCtx, text, dedupeKey, attempt = 0) }, delayMillis.coerceAtLeast(0L))
    }

    /**
     * One utterance per notification/event: a key or an identical text already spoken within [VOICE_DEDUPE_MILLIS]
     * is dropped, also across processes (WeatherUpdateJob, queue worker and official alerts each run their own).
     * While another utterance is playing the new one waits instead of cutting it off.
     */
    private fun speakQueued(appCtx: Context, text: String, dedupeKey: String, attempt: Int) {
        val now = System.currentTimeMillis()
        if (dedupeKey == lastBgSpokenKey && (now - lastBgSpokenAt) < 90_000L) return
        val settings = SettingsManager.getInstance(appCtx)
        if (!settings.isAlertVoiceEnabled || !settings.isAlertSoundEnabled) return
        if (bgEngine != null && attempt < VOICE_QUEUE_MAX_WAITS) {
            bgHandler.postDelayed({ speakQueued(appCtx, text, dedupeKey, attempt + 1) }, VOICE_QUEUE_WAIT_MILLIS)
            return
        }
        if (!claimUtterance(appCtx, dedupeKey, text, now)) {
            if (BuildConfig.DEBUG) android.util.Log.d("AlertaEcVoz", "Voz omitida (ya pronunciada)")
            return
        }
        if (BuildConfig.DEBUG) android.util.Log.d("AlertaEcVoz", "Voz iniciada")
        run {
            lastBgSpokenKey = dedupeKey
            lastBgSpokenAt = now
            releaseBackgroundEngine()
            var created: TextToSpeech? = null
            created = TextToSpeech(appCtx) { status ->
                bgHandler.post {
                    val tts = created?.takeIf { it === bgEngine } ?: return@post
                    val voice = if (status == TextToSpeech.SUCCESS) {
                        tts.voices?.filter {
                            it.locale.language.equals("es", ignoreCase = true) &&
                                TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in it.features
                        }?.sortedWith(compareBy<android.speech.tts.Voice> { voiceRank(it.locale) }.thenBy { it.isNetworkConnectionRequired }.thenByDescending { it.quality })?.firstOrNull()
                            ?: tts.voices?.firstOrNull { it.locale.language.equals("es", ignoreCase = true) }
                    } else null
                    var languageReady = voice != null && tts.setVoice(voice) != TextToSpeech.ERROR
                    if (!languageReady && status == TextToSpeech.SUCCESS) {
                        for (loc in listOf(
                            java.util.Locale("es", "EC"),
                            java.util.Locale("es", "MX"),
                            java.util.Locale.forLanguageTag("es-419"),
                            java.util.Locale("es", "US"),
                            java.util.Locale("es", "ES"),
                            java.util.Locale("es"),
                            java.util.Locale.getDefault()
                        )) {
                            if (tts.setLanguage(loc) >= TextToSpeech.LANG_AVAILABLE) {
                                languageReady = true
                                break
                            }
                        }
                    }
                    // ALERTA_EC_VOICE_FALLBACK_APPLIED
                    if (!languageReady) {
                        releaseBackgroundEngine()
                        android.widget.Toast.makeText(
                            appCtx,
                            "Alerta EC: falta una voz en español. Instala Google Speech Services (Servicios de voz de Google).",
                            android.widget.Toast.LENGTH_LONG
                        ).show()
                        return@post
                    }
                    tts.setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    tts.setSpeechRate(AlertVoicePolicy.speechRate(0.95f))
                    tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) = Unit
                        override fun onDone(utteranceId: String?) { bgHandler.post { if (bgEngine === tts) releaseBackgroundEngine() } }
                        @Deprecated("Required by Android")
                        override fun onError(utteranceId: String?) { bgHandler.post { if (bgEngine === tts) releaseBackgroundEngine() } }
                        override fun onError(utteranceId: String?, errorCode: Int) {
                            bgHandler.post { if (bgEngine === tts) releaseBackgroundEngine() }
                        }
                    })
                    val params = android.os.Bundle().apply {
                        putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_ALARM)
                    }
                    if (tts.speak(text, TextToSpeech.QUEUE_FLUSH, params, "alertaec_bg_utterance") == TextToSpeech.ERROR) {
                        releaseBackgroundEngine()
                    }
                }
            }
            bgEngine = created
            // Never keep the engine alive if the utterance callbacks are lost.
            bgHandler.postDelayed({ if (bgEngine === created) releaseBackgroundEngine() }, 30_000L)
        }
    }

    private const val VOICE_PREFS = "alertaec_voice_dedupe"
    private const val VOICE_DEDUPE_MILLIS = 30 * 60_000L
    private const val VOICE_QUEUE_WAIT_MILLIS = 1_000L
    private const val VOICE_QUEUE_MAX_WAITS = 30

    /** Persistent, synchronized check-and-record of the key and of the normalized text. */
    @Synchronized
    private fun claimUtterance(context: Context, key: String, text: String, now: Long): Boolean {
        val prefs = context.getSharedPreferences(VOICE_PREFS, Context.MODE_PRIVATE)
        val textKey = "t:" + text.trim().lowercase().replace(Regex("\\s+"), " ").hashCode()
        val keyKey = "k:$key"
        fun recent(k: String) = now - prefs.getLong(k, 0L) in 0 until VOICE_DEDUPE_MILLIS
        if (recent(keyKey) || recent(textKey)) return false
        val editor = prefs.edit()
        prefs.all.forEach { (k, v) -> if (v is Long && now - v >= VOICE_DEDUPE_MILLIS) editor.remove(k) }
        editor.putLong(keyKey, now).putLong(textKey, now).commit()
        return true
    }

    private fun releaseBackgroundEngine() {
        bgEngine?.stop()
        bgEngine?.shutdown()
        bgEngine = null
    }

    fun test(activity: Activity, result: (String) -> Unit) {
        speak(activity, null, "Esta es una prueba de voz de ALERTA EC. No es una alerta real.", true, result)
    }

    private fun permitted(activity: Activity, channel: String?, test: Boolean): Boolean {
        val settings = SettingsManager.getInstance(activity)
        val audioManager = activity.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val notifications = activity.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val accessibility = activity.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val lifecycle = (activity as? LifecycleOwner)?.lifecycle ?: return false
        if (activity.isFinishing || activity.isDestroyed ||
            !lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) ||
            !activity.hasWindowFocus() ||
            (activity.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager).isKeyguardLocked ||
            !settings.isAlertVoiceEnabled || !settings.isAlertSoundEnabled ||
            audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL ||
            audioManager.getStreamVolume(AudioManager.STREAM_NOTIFICATION) == 0 ||
            audioManager.isMusicActive || audioManager.mode != AudioManager.MODE_NORMAL ||
            notifications.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
        ) return false
        // TalkBack owns automatic announcements; an explicit voice test remains available.
        if (!test && (!ready || accessibility.isTouchExplorationEnabled || !settings.isAlertPushEnabled)) return false
        if (!test) {
            val manager = NotificationManagerCompat.from(activity)
            if (!manager.areNotificationsEnabled()) return false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val notificationChannel = manager.getNotificationChannel(channel ?: return false) ?: return false
                if (notificationChannel.importance < NotificationManager.IMPORTANCE_DEFAULT ||
                    notificationChannel.sound == null
                ) return false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
                    notificationChannel.group?.let { manager.getNotificationChannelGroup(it)?.isBlocked } == true
                ) return false
            }
        }
        return true
    }

    private fun speak(activity: Activity, channel: String?, text: String, test: Boolean, result: (String) -> Unit) {
        if (!permitted(activity, channel, test)) {
            result("Voz no disponible: revisa la preferencia de voz, sonido, volumen y No molestar.")
            return
        }
        if (engine != null) {
            result("Ya hay una lectura en curso. Puedes detenerla antes de probar otra vez.")
            return
        }
        val token = ++generation
        fun finish(message: String) {
            handler.post {
                if (token == generation) {
                    stop()
                    result(message)
                }
            }
        }
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()
        engine = TextToSpeech(activity.applicationContext) { status ->
            handler.post {
                if (token != generation) return@post
                val tts = engine ?: return@post
                val voice = if (status == TextToSpeech.SUCCESS) {
                    tts.voices?.filter {
                        it.locale.language == "es" &&
                            TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in it.features
                    }?.sortedWith(compareBy<android.speech.tts.Voice> { voiceRank(it.locale) }.thenBy { it.isNetworkConnectionRequired }.thenByDescending { it.quality })?.firstOrNull()
                } else null
                if (voice == null) {
                    finish("No hay una voz local en español disponible. Revisa el motor de texto a voz de Android.")
                    return@post
                }
                if (!permitted(activity, channel, test)) {
                    finish("Lectura cancelada por las preferencias o el estado de Android.")
                    return@post
                }
                audio = activity.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                val granted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                        .setAudioAttributes(attributes).setOnAudioFocusChangeListener(focusListener).build()
                    audio!!.requestAudioFocus(focus!!)
                } else {
                    @Suppress("DEPRECATION")
                    audio!!.requestAudioFocus(focusListener, AudioManager.STREAM_NOTIFICATION, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                }
                if (granted != AudioManager.AUDIOFOCUS_REQUEST_GRANTED ||
                    tts.setVoice(voice) == TextToSpeech.ERROR
                ) {
                    finish("Android bloqueó el audio o no pudo iniciar la voz.")
                    return@post
                }
                tts.setAudioAttributes(attributes)
                tts.setSpeechRate(AlertVoicePolicy.speechRate(0.95f))
                tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = Unit
                    override fun onDone(utteranceId: String?) { finish("Prueba de voz finalizada.") }
                    @Deprecated("Required by Android")
                    override fun onError(utteranceId: String?) { finish("El motor de voz no pudo completar la lectura.") }
                    override fun onError(utteranceId: String?, errorCode: Int) {
                        finish("El motor de voz no pudo completar la lectura.")
                    }
                })
                if (tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "alerta-ec-$token") == TextToSpeech.ERROR) {
                    finish("No se pudo iniciar la lectura.")
                } else {
                    result("Reproduciendo prueba de voz.")
                }
            }
        }
        // Recheck lock, silence, preference and focus throughout initialization/playback.
        val guard = object : Runnable {
            override fun run() {
                if (token != generation) return
                if (!permitted(activity, channel, test)) {
                    finish("Lectura detenida por el estado de Android.")
                } else handler.postDelayed(this, 250)
            }
        }
        handler.postDelayed(guard, 250)
        handler.postDelayed({ finish("Tiempo de lectura agotado.") }, 20_000)
    }
}
