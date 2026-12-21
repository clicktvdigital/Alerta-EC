#!/usr/bin/env python3
"""Regresiones estáticas de las correcciones locales de ALERTA EC."""
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[1]


def read(relative: str) -> str:
    return (ROOT / relative).read_text(encoding="utf-8")


vm = read("app/src/main/kotlin/org/breezyweather/ui/main/MainActivityViewModel.kt")
adapter = read("app/src/main/kotlin/org/breezyweather/ui/main/adapters/main/MainAdapter.kt")
focus = read("app/src/main/kotlin/org/breezyweather/ui/common/widgets/TvFocusDiagnostics.kt")
map_fragment = read("app/src/main/kotlin/org/breezyweather/ui/map/MapFragment.kt")
migration = read("docs/supabase/migrations/20261214_secure_report_flags.sql")
intro = read("app/src/main/kotlin/org/breezyweather/ui/main/intro/AlertaEcVideoIntro.kt")
notification_summary = read("app/src/main/kotlin/org/breezyweather/remoteviews/presenters/notification/NotificationForecastSummary.kt")
notification_widget = read("app/src/main/kotlin/org/breezyweather/remoteviews/presenters/notification/WidgetNotificationIMP.kt")
notification_native = read("app/src/main/kotlin/org/breezyweather/remoteviews/presenters/notification/NativeWidgetNotificationIMP.kt")
notification_multi = read("app/src/main/kotlin/org/breezyweather/remoteviews/presenters/notification/MultiCityWidgetNotificationIMP.kt")
launcher = read("app/src/res_fork/mipmap-anydpi-v26/ic_launcher.xml")
manifest = read("app/src/main/AndroidManifest.xml")
home = read("app/src/main/kotlin/org/breezyweather/ui/main/fragments/HomeFragment.kt")
rain_holder = read("app/src/main/kotlin/org/breezyweather/ui/main/adapters/main/holder/RainNowViewHolder.kt")
tv_recycler = read("app/src/main/kotlin/org/breezyweather/ui/main/widgets/FitTabletRecyclerView.kt")
main_activity = read("app/src/main/kotlin/org/breezyweather/ui/main/MainActivity.kt")
pressure_presentation = read("app/src/main/kotlin/org/breezyweather/alertaec/AlertaEcPressurePresentation.kt")
pressure_holder = read("app/src/main/kotlin/org/breezyweather/ui/main/adapters/main/holder/PressureViewHolder.kt")
precipitation_layout = read("app/src/main/res/layout/container_main_precipitation.xml")
notification_big = read("app/src/main/res/layout/notification_big.xml")
notification_brand = read("app/src/main/kotlin/org/breezyweather/alertaec/AlertaEcNotificationBrand.kt")
notification_icon = read("app/src/main/res/drawable/ic_notification_alertaec.xml")
notification_multi_layout = read("app/src/main/res/layout/notification_multi_city.xml")
preference = read("app/src/main/kotlin/org/breezyweather/ui/settings/preference/composables/Preference.kt")
tv_focus = read("app/src/main/kotlin/org/breezyweather/ui/common/widgets/TvListFocus.kt")
neon_button = read("app/src/main/kotlin/org/breezyweather/ui/common/widgets/NeonButton.kt")
support = read("app/src/main/kotlin/org/breezyweather/ui/support/SupportSection.kt")
card_widgets = read("app/src/main/kotlin/org/breezyweather/ui/common/widgets/Material3Widgets.kt")
holder_base = read("app/src/main/kotlin/org/breezyweather/ui/main/adapters/main/holder/AbstractMainViewHolder.kt")
map_holder = read("app/src/main/kotlin/org/breezyweather/ui/main/adapters/main/holder/InamhiMapViewHolder.kt")
feedback_entry = read("app/src/main/kotlin/org/breezyweather/ui/support/AlertaEcFeedbackEntry.kt")
feedback_dialog = read("app/src/main/kotlin/org/breezyweather/ui/support/AlertaEcFeedbackDialog.kt")
attachment_policy = read("app/src/main/kotlin/org/breezyweather/ui/support/ReportAttachmentPolicy.kt")
about_screen = read("app/src/main/kotlin/org/breezyweather/ui/about/AboutScreen.kt")
emergency_screen = read("app/src/main/kotlin/org/breezyweather/ui/emergency/EmergencyCenterScreen.kt")
home_fragment = read("app/src/main/kotlin/org/breezyweather/ui/main/fragments/HomeFragment.kt")
checks: list[tuple[str, bool, str]] = [
    ("AtomicBoolean usa compareAndSet", "compareAndSet(false, true)" in vm, "falta la toma atómica"),
    ("Cancelación conserva CancellationException", "catch (e: CancellationException)" in vm, "falta la ruta de cancelación"),
    ("Resultado se aplica en Main", "Dispatchers.Main.immediate" in vm, "falta serialización explícita"),
    ("No hay runBlocking en ViewModel", "runBlocking" not in vm, "runBlocking sigue presente"),
    ("Actualización visible parcial segura", "notifyVisibleWeatherChanged" in adapter and "RecyclerView.NO_POSITION" in adapter, "falta filtro de holders"),
    ("Traza usa API del framework", "import android.os.Trace" in focus and "androidx.tracing.Trace" not in focus, "Trace no disponible"),
    ("Caché gráfica débil", "WeakHashMap<View" in map_fragment, "falta reutilización"),
    ("source_hash se asigna en servidor", "new.source_hash := source" in migration, "falta asignación en trigger"),
    ("Límite serializado", "pg_advisory_xact_lock" in migration, "falta protección transaccional"),
    ("Timestamps futuros rechazados", "new.created_at > now() + interval '5 minutes'" in migration, "falta validación temporal"),
    ("Botón Omitir reintenta foco TV", "scheduleSkipFocus" in intro and "pendingSkipFocus" in intro, "falta restauración diferida del foco"),
    ("Botón Omitir acepta OK del mando", "KEYCODE_DPAD_CENTER" in intro and "performClick()" in intro, "falta ruta explícita para OK"),
    ("Notificación no expone proveedor interno", "forecastSource" not in notification_summary and "forecastSource" not in notification_widget, "el proveedor interno sigue visible"),
    ("Notificación usa expansión nativa", "NotificationCompat.BigTextStyle" in notification_widget and "setCustomBigContentView" not in notification_widget, "la expansión sigue atada a RemoteViews"),
    ("SmallIcon usa silueta ALERTA EC", "setSmallIcon(AlertaEcNotificationBrand.smallIcon)" in notification_widget and "setSmallIcon(AlertaEcNotificationBrand.smallIcon)" in notification_native, "la notificación usa un icono genérico"),
    ("SmallIcon es vector blanco transparente", "ic_notification_alertaec" in notification_brand and "@android:color/white" in notification_icon and "android:pathData" in notification_icon, "falta la silueta monocromática"),
    ("LargeIcon usa logotipo transparente", "AlertaEcNotificationBrand.largeIcon(context)?.let(::setLargeIcon)" in notification_widget and "alertaec_logo_acerca" in notification_brand, "falta largeIcon de marca"),
    ("Notificación expandida evita duplicados", "return summary.details" in notification_widget, "la expansión vuelve a ensamblar líneas repetidas"),
    ("Launcher usa identidad ALERTA EC", "android:icon=\"@mipmap/ic_launcher\"" in manifest and "android:roundIcon=\"@mipmap/ic_launcher_round\"" in manifest, "el manifest puede resolver el icono genérico de res_fork"),
    ("Launcher conserva zona segura adaptativa", "ic_launcher_foreground_safe" in launcher, "falta foreground seguro"),
    ("Contenido nativo de notificación está limitado", "MAX_DETAIL_LINES" in notification_summary and ".take(MAX_DETAIL_LINES)" in notification_summary and ".setSummaryText(summary.compactPlace)" in notification_native, "la ruta nativa no limita el contenido"),
    ("MultiCity limita líneas largas", ".take(52)" in notification_multi, "MultiCity permite texto sin límite"),
    ("TV evita animación de fondo en SYSTEM", "BackgroundAnimationMode.SYSTEM -> !context.isTelevisionUi()" in home, "la animación SYSTEM sigue activa en TV"),
    ("Monochrome usa recurso dedicado", "ic_launcher_monochrome" in launcher, "falta recurso monocromo dedicado"),
    ("Layouts de notificación reducen altura fija", "android:layout_height=\"88dp\"" in notification_big and "android:layout_height=\"64dp\"" in notification_multi_layout, "persisten alturas grandes"),
    ("Callbacks de foco quedan invalidados", "focusGeneration" in tv_recycler and "generation != focusGeneration" in tv_recycler, "falta invalidación de callbacks antiguos"),
    ("DPAD no acumula smooth scroll", "scrollBy(0, delta)" in tv_recycler and "postOnAnimation(retry)" in tv_recycler, "se siguen acumulando animaciones de scroll"),
    ("Preferencias no duplican el anillo de foco", "collectIsFocusedAsState" not in preference and ".border(" not in preference, "la preferencia conserva un segundo borde"),
    ("Indicador TV conserva esquinas de botón", "RoundedCornerShape(20.dp)" in tv_focus and "TvNeonCyan" in tv_focus, "el anillo no coincide con los botones o pierde cyan"),
    ("NeonButton conserva una sola geometría redondeada", "val shape = RoundedCornerShape(50)" in neon_button and "BorderStroke" in neon_button, "el botón neon no define borde y forma coherentes"),
    ("Pichincha usa PNG profesional transparente", "alertaec_marca_pichincha_profesional" in support and "alertaec_marca_pichincha_sobre_blanco" not in support, "sigue seleccionado el recurso con panel blanco"),
    ("Pichincha no añade rectángulo blanco", "background(Color.White" not in support and "border(2.dp, Color.Black" not in support, "la UI aún tapa la transparencia"),
    ("Recomendaciones no usan salida genérica como único consejo", "Verifica la fuente y vigencia" not in read("app/src/main/kotlin/org/breezyweather/alertaec/AlertaEcRecommendations.kt"), "queda el consejo genérico de OTHER"),
    ("Pluviómetro expone hora de consulta y limitación espacial", "retrievedAtMillis" in read("app/src/main/kotlin/org/breezyweather/alertaec/observation/QuitoRainGauges.kt") and ("no confirma por sí sola" in rain_holder or "no representa automáticamente" in rain_holder), "falta distinguir estación y ubicación"),
    ("Tarjeta es la capa única de foco de lista", "border = if (glow) BorderStroke(3.dp, TvNeonCyan)" in card_widgets, "falta el indicador centralizado de la tarjeta"),
    ("Intro no se reproduce al volver de una pantalla interna", "AlertaEcReturnIntro.consume()" in main_activity and "leftAppByUser" not in main_activity, "onRestart confunde DetailsActivity con el launcher"),
    ("Tarjeta de lluvia adapta el título al ancho", "precipitation_short" in precipitation_layout and "autoSizeTextType=\"uniform\"" in precipitation_layout, "el título largo vuelve a truncarse en celular"),
    ("Presión principal usa hPa y equivalencia", "AlertaEcPressurePresentation.hPa" in pressure_holder and "mmHg" in pressure_holder, "persisten unidades diferentes sin equivalencia"),
    ("Conversión de presión está centralizada y regional", "1013.25" in pressure_presentation and "es-EC" in pressure_presentation, "la conversión/formato no es reproducible"),
    ("Bloques Compose exponen entrada de foco interna", "openFromRemote" in holder_base and "FOCUS_AFTER_DESCENDANTS" in map_holder, "el bloque Compose consume OK sin llegar a sus controles"),
    ("Home entrega OK a todos los bloques Compose", "holder.openFromRemote()" in home_fragment and "remoteInner" in home_fragment, "solo DonationsViewHolder puede entrar en sus botones"),
    ("Subbloques Compose forman un grupo de foco", ".focusGroup()" in feedback_entry, "faltan límites de navegación D-pad para los subbotones"),
    ("Adjuntos validan tipo y tamaño",
     all(mime in feedback_dialog for mime in ('mime.startsWith("image/")', 'mime.startsWith("video/")', 'mime.startsWith("audio/")'))
     and "acceptAttachment" in feedback_dialog
     and "ReportAttachmentPolicy.hasValidSize(size)" in feedback_dialog
     and "ReportAttachmentPolicy.hasValidSize(descriptor.statSize)" in feedback_dialog
     and "selectedUri?.let { !isWithinAttachmentLimit(it) }" in feedback_dialog
     and "MAX_ATTACHMENT_BYTES = 50L * 1024L * 1024L" in attachment_policy
     and "bytes in 1L..MAX_ATTACHMENT_BYTES" in attachment_policy,
     "el formulario acepta adjuntos sin límite local"),
    ("Moderación no se oculta automáticamente", "visibility is not changed automatically" in feedback_entry and "quedó registrada para revisión" in feedback_entry and "hide it until" not in feedback_entry, "el texto promete ocultamiento automático"),
    ("Acerca de expone filas D-pad", ".focusable()" in about_screen and "Explicit D-pad target" in about_screen, "las filas dependen del foco implícito"),
    ("Emergencias usa sistema neón", emergency_screen.count("NeonButton(") >= 4 and "OutlinedButton" not in emergency_screen, "persisten botones visualmente distintos"),
]
log_sources = list((ROOT / "app/src/main/kotlin/org/breezyweather").rglob("*.kt"))
sensitive_log = re.compile(r"(?:Log\.[a-z]+|println|printStackTrace)\([^\n]*(?:latitude|longitude|latitud|longitud|formattedId|dedupeKey)", re.I)
log_text = "\n".join(path.read_text(encoding="utf-8") for path in log_sources)
checks.append(("Logs revisados sin coordenadas", sensitive_log.search(log_text) is None, "se detectó un campo sensible junto a un log"))

failed = 0
for name, passed, detail in checks:
    status = "APROBADA" if passed else "FALLIDA"
    print(f"{status}: {name}" + (f" — {detail}" if not passed else ""))
    failed += int(not passed)
print(f"Resultado: {len(checks) - failed}/{len(checks)} comprobaciones estáticas aprobadas")
sys.exit(1 if failed else 0)
