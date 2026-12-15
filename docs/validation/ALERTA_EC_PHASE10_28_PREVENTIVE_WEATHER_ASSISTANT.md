# ALERTA EC — Fase 10.28: asistente meteorológico preventivo

## Alcance

Se trabajó sobre el motor existente de eventos, notificaciones y voz. No se creó un segundo proveedor meteorológico ni se modificó OTA, package, certificado, versionCode o keystore.

## Fuentes utilizadas

El índice UV procede únicamente de `current.uV.index`/`hour.uV.index` o de `AlertaEcEvent.uvIndex` cuando el proveedor lo entrega. Si el valor es nulo, no se fabrica un índice a partir de temperatura, cielo o humedad.

## Reglas implementadas

`AlertaEcUvGuidance` clasifica:

- 0–2: bajo.
- 3–5: moderado.
- 6–7: alto.
- 8–10: muy alto.
- 11 o más: extremo.

Desde 3 se recomiendan sombra, cobertura, gafas UV y SPF 30+; desde 8 se recomienda reducir la exposición directa; desde 11 evitar permanecer bajo el sol y buscar sombra. La lluvia continúa priorizándose cuando hay precipitación o probabilidad relevante.

La voz de eventos aceptados puede incluir ubicación, temperatura, UV medido, nivel UV y hora local estimada de lluvia futura. `AlertVoice` conserva su deduplicación persistente, `QUEUE_FLUSH`, liberación de `TextToSpeech`, selección de voz `es-EC`/`es` y audio focus.

## Notificación visual

El `smallIcon` ya no usa bitmaps de temperatura ni el icono adaptativo. Usa `ic_notification_weather`, un vector blanco monocromático válido para barra de estado. La información meteorológica queda en cuerpo/`BigTextStyle`; los valores ausentes se omiten o se expresan como no disponibles, no como ceros inventados.

## Archivos modificados

- `app/src/main/kotlin/org/breezyweather/remoteviews/presenters/notification/WidgetNotificationIMP.kt`
- `app/src/main/kotlin/org/breezyweather/remoteviews/presenters/notification/NativeWidgetNotificationIMP.kt`
- `app/src/main/kotlin/org/breezyweather/remoteviews/presenters/notification/NotificationForecastSummary.kt`
- `app/src/main/kotlin/org/breezyweather/alertaec/AlertaEcNotifier.kt`
- `app/src/main/kotlin/org/breezyweather/alertaec/AlertaEcRecommendations.kt`
- `app/src/main/kotlin/org/breezyweather/alertaec/AlertaEcUvGuidance.kt`
- `app/src/main/kotlin/org/breezyweather/alertaec/accessibility/AlertVoicePolicy.kt`
- `app/src/main/kotlin/org/breezyweather/ui/map/MapFragment.kt`
- `app/src/test/kotlin/org/breezyweather/alertaec/AlertaEcUvGuidanceTest.kt`

## Pruebas

| Prueba | Resultado |
|---|---|
| Grafo focalizado de notificaciones/TTS/UV/mapa | APROBADA |
| Validación Python | APROBADA |
| `git diff --check` | APROBADA |
| Prueba UV nulo y NaN | Preparada; ejecución JVM BLOQUEADA por SDK ausente |
| UV bajo/moderado/alto/muy alto/extremo | Preparada; ejecución JVM BLOQUEADA por SDK ausente |
| Compilación BasicRelease | PENDIENTE cloud |
| TTS real en Samsung | PENDIENTE APK nueva |
| Notificación visual Samsung | PENDIENTE APK nueva |
| Notificación Android TV | PENDIENTE APK nueva |

## Errores y bloqueos

- El SDK Android local no está configurado; no se creó un `local.properties` inventado.
- La versión actualmente instalada 0.1.33/135 es anterior a estas modificaciones.
- No se declara que la voz ni el icono estén corregidos físicamente hasta instalar y observar la APK nueva.
- El mapa mantiene estados `REQUESTED`/`DATA_RECEIVED`/`VISIBLE`; no se presenta una capa como visible sin evidencia de renderizado.

## Dictamen

## Validación cloud y física actualizada

- Workflow exclusivo `alerta-ec-release-test.yml`, ejecución `49586811356`, commit `bafd7a663`: APROBADO.
- APK ARM64: hash `fff76eca84e7fe9977b898e277a61be21a384a219011d7de45a45d062a1fac7d`; APK ARMv7: hash `3ac1fd3ee264737c85bbb6604c7233e1c8179329ce79b6fce115b2b98d4fec45`.
- Package `com.clicktvdigital.alertaec`, versión `0.1.33`, versionCode `135`, certificado SHA-256 de producción verificado: `06badd26afa4dfe2653209d6d4e9431ef4cffbd535c9d55297aa24f8df7a125e`.
- Instalación `adb install -r`: Samsung y Skyworth APROBADA, conservando datos.
- Home y datos meteorológicos visibles: Skyworth APROBADO; Samsung quedó en launcher tras la secuencia de prueba y no se declara aprobado el flujo de introducción/Omitir.
- TTS real y notificación meteorológica visual expandida: PENDIENTES; no se ejecutó una emisión controlada que permita aprobarlas.
- Icono launcher: FALLIDO en la APK `49586811356`; Samsung mostró el robot Android. Se corrigió el source set `res_breezy` después de esa evidencia; requiere nueva APK y nueva instalación.

## Dictamen

**IMPLEMENTACIÓN DEL MOTOR UV/VOZ/NOTIFICACIÓN PARCIALMENTE APROBADA; VALIDACIÓN DEL ICONO, TTS REAL Y NOTIFICACIÓN VISUAL PENDIENTES.**
