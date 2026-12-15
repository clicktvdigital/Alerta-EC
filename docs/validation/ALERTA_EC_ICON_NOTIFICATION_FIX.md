# ALERTA EC — Corrección de icono y notificaciones

Fecha: 15 de diciembre de 2026
Rama: `validation/phase-10-4`
Package: `com.clicktvdigital.alertaec`

## Causa identificada

Los dos presenters de la notificación de widget (`WidgetNotificationIMP` y `NativeWidgetNotificationIMP`) enviaban un bitmap dinámico de temperatura como `smallIcon`, o usaban el recurso del launcher monocromático como fallback. Android y algunos launchers OEM pueden enmascarar esos recursos como icono genérico. El launcher es un camino separado: el manifest declara `@mipmap/ic_launcher` y `@mipmap/ic_launcher_round`, con recursos adaptativos en `res_fork`; no se modificó sin evidencia de un APK nuevo.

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
- `app/src/main/res/drawable/ic_notification_weather.xml` y los iconos meteorológicos monocromáticos por fenómeno.

## Validación

- `graphify query`: ejecutado sobre notificaciones, iconos, TTS, mapa y UV.
- `graphify update . --no-cluster`: ejecutado después de modificar; grafo actualizado a 13.156 nodos y 37.071 relaciones.
- `git diff --check`: APROBADO.
- `scripts/validate_alerta_ec.py`: APROBADO.
- JVM local: BLOQUEADA por `SDK location not found`; no se declaró aprobada.
- APK nueva: PENDIENTE de compilación cloud.
- Instalación física de esta corrección: PENDIENTE; la APK 0.1.33/135 instalada es anterior a estos cambios.

## Evidencia física

No se declara corregido visualmente todavía. Debe instalarse una APK nueva y verificarse en Samsung y Skyworth:

- icono del launcher,
- small icon de notificación,
- large icon,
- notificación contraída y expandida,
- ausencia de duplicados.

No se modificaron package, versionCode, certificado, keystore, secretos ni manifiesto OTA.

## Estado

**PARCIALMENTE IMPLEMENTADO / PENDIENTE DE COMPILACIÓN EVIDENCIA FÍSICA.**
