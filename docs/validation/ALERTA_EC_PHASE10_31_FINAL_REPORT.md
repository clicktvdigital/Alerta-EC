# ALERTA EC — Informe final Fase 10.31

Fecha: 2026-12-15
Rama: `validation/phase-10-4`
HEAD inicial: `2afd0923f0be2d6a2e9934c1b09b5562bcde49eb`
Package esperado: `com.clicktvdigital.alertaec`
Versión de referencia: `0.1.33` / `versionCode 135`

## Dictamen ejecutivo

**PARCIAL.** Se implementaron correcciones acotadas y comprobables para preferencias de tendencias, selección segura, validación de raster WMS y recomendaciones de notificación. No se declara terminada la fase: la compilación estaba bloqueada temporalmente por el lock de Gradle, no hay Android SDK expuesto, sólo aparece `emulator-5554` (excluido), y no están conectados Samsung ni Skyworth.

## 1. Problemas encontrados y causas raíz

- `HourlyTrendAdapter` reordenaba las preferencias para poner precipitación primero; esto destruía el orden elegido por el usuario.
- Las preferencias históricas se completaban en los holders, pero los índices seleccionados no se limitaban al cambiar la lista.
- La sonda WMS consideraba válida cualquier imagen decodificable con un píxel opaco; una imagen uniforme podía aparentar una capa funcional.
- `NotificationForecastSummary` convertía ausencia de acumulación/probabilidad en `0.0` para recomendaciones, confundiendo “sin dato” con “sin lluvia”.
- El modelo y el refresco meteorológico todavía permiten diferencias por coordenadas, fuentes persistidas, cachés y tiempos locales; requieren una corrección de arquitectura e integración más amplia.

## 2. Archivos modificados en esta fase

- `HourlyTrendDisplay.kt` y `DailyTrendDisplay.kt`: función `complete()` que conserva el orden configurado y añade variables faltantes sin duplicados.
- `HourlyTrendAdapter.kt` y `DailyTrendAdapter.kt`: uso de `complete()`, límite seguro de `selectedIndex` y reinicio de caché de vista al enlazar datos.
- `HourlyTrendDisplayTest.kt` y `DailyTrendDisplayTest.kt`: pruebas de orden y completado de preferencias.
- `InamhiWmsTiles.kt`: exige variación de color entre píxeles opacos antes de considerar válida la respuesta raster.
- `InamhiWmsTilesTest.kt`: pruebas para transparencia, raster uniforme y raster con variación.
- `NotificationForecastSummary.kt`: las recomendaciones de lluvia sólo se activan con valores futuros finitos y presentes.
- `scripts/validate_phase10_31.sh`: validación estática reutilizable de package, versión, manifest, iconos fuente, WMS y Gradle.
- `PHASE10_31_PREIMAGE_SHA256.txt`: hashes SHA-256 previos de los archivos locales que ya tenían cambios y podían verse afectados.

Se conservaron los cambios locales previos, incluidos mapa, lluvia, holders, `.codex/hooks.json`, `artifacts/` e informes anteriores. No hubo commit, push, publicación, cambio de package, versión, firma, secretos ni OTA.

## 3. Correcciones implementadas

**APROBADO a nivel unitario:** orden de preferencias y prevención de índices inválidos.
**PARCIAL:** variables sin datos siguen visibles para evitar que desaparezcan; el estado visual uniforme “Sin datos” de cada gráfico y la navegación D-pad completa aún requieren trabajo específico.

**PARCIAL:** WMS ahora rechaza PNG transparente o de color único, pero `DATA_RECEIVED` sigue significando respuesta raster recibida, no renderizado MapLibre confirmado. No se inventan colores ni datos.

**APROBADO a nivel de lógica aislada:** una recomendación no interpreta `null` como lluvia cero. La notificación completa y su procedencia fuente/observación/caché aún no están validadas en dispositivo.

## 4. Pruebas automatizadas

Añadidas:

- completado ordenado de todas las variables horarias;
- completado ordenado de todas las variables diarias;
- rechazo de PNG transparente, vacío o uniforme;
- aceptación de raster decodificado con variación de color.

Ya existentes y revisadas: frescura, riesgo de lluvia, parser/tiempos WMS, estados de capas, notificaciones, widgets y políticas de voz.

## 5. Resultados de compilación

- `:app:testBasicDebugUnitTest`: **BLOQUEADA** por infraestructura al finalizar la ejecución: `SDK location not found`; `ANDROID_HOME` no está definido y Gradle no encontró `local.properties` con `sdk.dir`. El lock temporal de `buildLogic` se liberó normalmente; no se eliminó ni se mató ningún proceso.
- `:app:lintBasicRelease`: **BLOQUEADA**, depende del SDK Android ausente.
- `:app:assembleBasicRelease`: **BLOQUEADA**, depende del SDK Android ausente.
- `git diff --check`: **APROBADO**.

`graphify update .` se ejecutó después de los cambios: **APROBADO**, grafo actualizado a 13.306 nodos, 37.592 relaciones y 959 comunidades. Graphify avisó que faltan extractores opcionales para algunos JSON/Python/Shell/SQL; no afecta a los archivos Kotlin modificados.

## 6–7. Evidencia Samsung y Skyworth

**BLOQUEADO.** `adb devices` sólo mostró `emulator-5554`, que está excluido. No se ejecutó instalación, no se borraron datos y no se declararon pruebas físicas aprobadas para `192.168.100.166:5555` ni `192.168.100.11:5555`.

## 8. Estado de mapas y capas

**PARCIAL.** Hay validación HTTP, `Content-Type`, decodificación PNG, coordenadas, BBOX y ausencia de píxeles; falta comprobar GetCapabilities completo, CRS/BBOX/TIME negociados, paleta oficial y callback real de visibilidad MapLibre. `VISIBLE` no se declara por crear un `RasterLayer`.

## 9. Estado de iconos

**PENDIENTE.** El source set `basic` sin `-Pbreezy` apunta a `res_fork` y contiene recursos del cóndor ALERTA EC; no existe APK candidata verificada en esta ejecución. Falta inspeccionar con `aapt`/`unzip` el icono, banner, ABI y manifest fusionados del `BasicRelease`.

## 10. Notificaciones y TTS

**PARCIAL.** Existen idioma `es-EC`, AudioFocus, liberación, deduplicación y políticas unitarias. Falta validar una locución real, cola FIFO concurrente, cancelación, contenido de fecha/hora/fuente y comportamiento en ambos dispositivos.

## 11. Widgets y pagos

**PENDIENTE.** Hay providers, presenters, HTTPS y allowlists, pero no se observaron `RemoteViews`, launcher, QR, navegación externa ni foco D-pad en hardware real.

## 12. OTA y Release

**PARCIAL.** La configuración conserva package, versionCode, HTTPS, SHA-256, certificado fijado, ABI y PackageInstaller. El fallback GitHub debe revisarse porque puede crear un `Release` sin metadatos de asset requeridos por la descarga validada. No se ejecutó ningún workflow ni se modificó `version.json`.

## 13. Bloqueos reales

1. Samsung y Skyworth no están conectados; sólo está visible el emulador excluido.
2. `ANDROID_HOME` no está definido y Gradle confirmó que no existe un SDK utilizable mediante `local.properties`.
3. No puede aprobarse renderizado MapLibre, icono empaquetado, TTS, widgets o navegación TV sin APK y observación física.

## 14. Riesgos pendientes

- divergencia de coordenadas, fuentes persistidas y caché entre dispositivos;
- `refreshTime` puede representar reutilización de caché como actualización reciente;
- lluvia actual y lluvia prevista aún necesitan un modelo explícito de estados `UNKNOWN`, `NOT_RAINING`, `RAINING` y `FORECAST_RAIN`;
- Capabilities WMS aún no valida CRS, cobertura, formatos ni negociación de versión;
- el foco diario y la detección de TV no están centralizados;
- la ruta OTA GitHub sin `assetMetadata` puede no completar una descarga segura.

## 15. Clasificación resumida

| Área | Estado |
|---|---|
| Preferencias horario/diario | APROBADO en pruebas unitarias |
| Lluvia actual vs. prevista | PARCIAL |
| Sincronización Samsung/Skyworth | BLOQUEADO |
| Validación raster WMS | PARCIAL |
| Renderizado visible MapLibre | PENDIENTE |
| Índice UV y recomendaciones | PARCIAL |
| Notificaciones/TTS | PARCIAL |
| Icono empaquetado | PENDIENTE |
| D-pad/foco TV | PENDIENTE |
| Widgets/pagos | PENDIENTE |
| OTA/firma/ABI | PARCIAL |
| Release/publicación | NO EJECUTADA |

## 16. Dictamen final

**PARCIAL — no apto para declarar validación multidispositivo completa.** Las correcciones realizadas son pequeñas, no destructivas y cubiertas por pruebas unitarias nuevas. La finalización requiere liberar el proceso Gradle, disponer de SDK, compilar y auditar el APK, conectar exclusivamente los dos dispositivos autorizados y observar las rutas funcionales indicadas por el usuario.
