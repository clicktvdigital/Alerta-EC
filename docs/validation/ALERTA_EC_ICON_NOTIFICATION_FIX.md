# ALERTA EC — Corrección de icono y notificaciones

Fecha: 15 de diciembre de 2026
Rama: `validation/phase-10-4`
Package: `com.clicktvdigital.alertaec`

## Causa identificada

Los dos presenters de la notificación de widget (`WidgetNotificationIMP` y `NativeWidgetNotificationIMP`) enviaban un bitmap dinámico de temperatura como `smallIcon`, o usaban el recurso del launcher monocromático como fallback. Android y algunos launchers OEM pueden enmascarar esos recursos como icono genérico.

La comprobación de la APK cloud `49586811356` demostró además que `BasicRelease` toma `src/res_breezy` (`Config.isBreezy=true`), no `src/res_fork`. Ese source set todavía empaquetaba el icono meteorológico genérico. En Samsung, la captura real `artifacts/phase-10-28-evidence/samsung/alerta_10_28_samsung_postback.png` mostró el robot Android en el launcher.

## Corrección aplicada

- `WidgetNotificationIMP.kt`: `setSmallIcon(R.drawable.ic_notification_weather)` estable y monocromático.
- `NativeWidgetNotificationIMP.kt`: mismo `smallIcon`; la imagen meteorológica permanece en `largeIcon`/contenido.
- `AlertaEcNotifier.kt`: título corto `ALERTA EC`; la ubicación queda como primera línea expandida para evitar títulos truncados.
- `AlertaEcUvGuidance.kt`: bandas UV 0–2, 3–5, 6–7, 8–10 y 11+ con recomendaciones explícitas.
- `AlertVoicePolicy.kt`: voz preventiva opcional con ubicación, UV medido y hora futura de lluvia, manteniendo deduplicación y preferencias existentes.
- `NotificationForecastSummary.kt` y `AlertaEcRecommendations.kt`: recomendaciones UV desde índice 3, sin calcularlo por temperatura.

## Recursos revisados

- `app/src/main/AndroidManifest.xml`: `@mipmap/ic_launcher`, `@mipmap/ic_launcher_round` y banner TV existentes.
- `app/src/res_fork/mipmap-anydpi-v26/ic_launcher.xml` y `ic_launcher_round.xml`.
- `app/src/res_fork/drawable/ic_launcher_foreground.png` y `ic_launcher_foreground_safe.xml`.
- `app/src/res_fork/drawable/ic_launcher_monochrome.xml`.
- `app/src/res_breezy/mipmap-anydpi-v26/ic_launcher.xml` y `ic_launcher_round.xml` ahora apuntan al foreground seguro del cóndor.
- `app/src/res_breezy/drawable/ic_launcher_foreground.png`, `ic_launcher_foreground_safe.xml`, `ic_launcher_background.xml` y los fallbacks por densidad reutilizan el arte existente de `res_fork`.
- `app/src/main/res/drawable/ic_notification_weather.xml` y los iconos meteorológicos monocromáticos por fenómeno.

## Validación

- `graphify query`: ejecutado sobre notificaciones, iconos, TTS, mapa y UV.
- `graphify update . --no-cluster`: ejecutado después de modificar; grafo actualizado a 13.156 nodos y 37.071 relaciones.
- `git diff --check`: APROBADO.
- `scripts/validate_alerta_ec.py`: APROBADO.
- JVM local: BLOQUEADA por `SDK location not found`; no se declaró aprobada.
- APK cloud `49586811356`: APROBADA antes de esta corrección de recursos; package/version/firma/ABI/hash verificados.
- Instalación física de `49586811356`: APROBADA con `adb install -r` en Samsung y Skyworth, pero la captura de Samsung confirmó que el icono seguía genérico.
- Nueva compilación que contiene esta corrección: PENDIENTE.
- Nueva comprobación física del launcher, small icon y notificación expandida: PENDIENTE.

## Evidencia física

No se declara corregido visualmente todavía. Debe instalarse una APK nueva y verificarse en Samsung y Skyworth:

- icono del launcher,
- small icon de notificación,
- large icon,
- notificación contraída y expandida,
- ausencia de duplicados.

No se modificaron package, versionCode, certificado, keystore, secretos ni manifiesto OTA.

## Estado

**CORRECCIÓN DE CÓDIGO PREPARADA / VALIDACIÓN FÍSICA DEL ICONO PENDIENTE.**
