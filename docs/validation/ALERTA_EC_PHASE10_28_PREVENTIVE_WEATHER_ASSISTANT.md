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

**IMPLEMENTACIÓN LOCAL PARCIALMENTE APROBADA; VALIDACIÓN FÍSICA Y CLOUD PENDIENTES.**
