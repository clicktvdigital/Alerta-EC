package org.breezyweather.alertaec

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.breezyweather.R

/** Recursos separados para las dos reglas de iconos de Android. */
internal object AlertaEcNotificationBrand {
    /** Silueta blanca/transparente válida para NotificationCompat.Builder.setSmallIcon(). */
    val smallIcon: Int = R.drawable.ic_notification_alertaec

    /** Logotipo transparente para setLargeIcon(); nunca se usa como smallIcon. */
    fun largeIcon(context: Context): Bitmap? =
        BitmapFactory.decodeResource(context.resources, R.drawable.alertaec_logo_acerca)
}
