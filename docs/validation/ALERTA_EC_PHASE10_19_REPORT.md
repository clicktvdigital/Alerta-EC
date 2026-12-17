# ALERTA EC — FASE 10.19

## Dictamen ejecutivo

La fase queda **PARCIALMENTE COMPLETADA y NO APROBADA PARA PUBLICACIÓN**.

Se confirmó y corrigió localmente un problema de arranque/nombre de ubicación en Samsung y se aplicó una optimización localizada al desplazamiento vertical del D-pad. La APK instalada en los dispositivos sigue siendo la Release 0.1.33 / versionCode 135 anterior a estos cambios; por tanto, las correcciones locales aún no están validadas visualmente en una APK nueva.

No se modificaron `applicationId`, certificado, keystore, secretos, workflows de publicación ni versionCode/versionName. No se instalaron APK, no se desinstaló ninguna aplicación y no se ejecutó `pm clear`.

## Estado del repositorio

- Rama: `validation/phase-10-4`.
- HEAD: `8102ff6d7` (`docs(phase10.16): record cloud/device validation`).
- Cambios locales de código: `MainActivity.kt`, `HomeFragment.kt`, `AndroidManifest.xml`.
- Archivos locales de evidencia/documentación existentes: `artifacts/`, informes de fases anteriores y este informe.
- No se creó commit ni se hizo push.
- `git diff --check`: **APROBADA**.

## Cambios implementados

### 1. Destino inicial y ubicación en Samsung

Archivo: `app/src/main/kotlin/org/breezyweather/ui/main/MainActivity.kt`.

Se eliminó la apertura inmediata de `ManagementFragment` cuando la lista de ubicaciones todavía está vacía durante la carga asíncrona. Ese estado transitorio enviaba el arranque a “Lugares”, aunque existieran ubicaciones persistidas. Home permanece como destino inicial y Lugares sigue disponible mediante la navegación explícita.

Archivo: `app/src/main/kotlin/org/breezyweather/ui/main/fragments/HomeFragment.kt`.

`updatePreviewSubviews()` ahora usa como respaldo `currentLocation` cuando `validLocationList` aún no emitió su primer valor. Además muestra el sector/ciudad junto al toolbar, con truncamiento controlado para teléfono y tablet/TV, conservando el icono de posición cuando corresponde.

### 2. OTA

Archivo: `app/src/main/AndroidManifest.xml`.

Se conserva el permiso `REQUEST_INSTALL_PACKAGES` incorporado para que el instalador oficial de Android pueda gestionar una actualización iniciada por el usuario. La OTA no se probó de extremo a extremo en esta fase porque no se generó ni instaló una APK candidata nueva.

### 3. Rendimiento D-pad

Archivo: `app/src/main/kotlin/org/breezyweather/ui/main/fragments/HomeFragment.kt`.

En las rutas de desplazamiento vertical principal y de revelado de tarjeta se sustituyó `smoothScrollBy` por `scrollBy` síncrono. La finalidad es evitar que una cola de animaciones deje el foco en una posición intermedia durante ráfagas de teclas en el Skyworth. No se modificaron operaciones de red, fuentes meteorológicas ni persistencia.

## Auditoría multiagente y Graphify

Los agentes especializados realizaron auditorías de solo lectura y no editaron simultáneamente los mismos archivos. Sus hallazgos se integraron manualmente:

- Android Architect: confirmó la ruta `MainActivity`/`HomeFragment` y el riesgo de la lista asíncrona vacía.
- Mobile Specialist: reprodujo en Samsung el flujo Introducción → Omitir → Lugares; Atrás llevaba después a Home.
- Android TV Specialist: confirmó foco D-pad parcial y navegación Home/toolbar; la validación completa del overflow queda pendiente.
- Weather Specialist: identificó la cadena `metno → epmaps → inamhi → openmeteo`; las capas WMS/GeoServer tienen disponibilidad runtime limitada.
- OTA/Security: confirmó validaciones de dominio, SHA-256, package, versionCode, certificado y ABI en el código; el flujo completo de instalación sigue sin ejecución física.
- QA: validadores estáticos 38/40; las dos fallas corresponden a Pichincha.

Graphify se actualizó después de los cambios:

- 13.125 nodos.
- 37.042 relaciones.
- 944 comunidades.
- Advertencia: faltan extractores para JSON, Python, Bash y SQL; el grafo no representa completamente esos formatos.

## Motor meteorológico

La auditoría localizó la generación del resumen de lluvia principalmente en:

- `RainNowViewHolder.kt`.
- `AlertaEcRainRisk.kt`.
- `AlertaEcWeatherAdapter.kt`.
- `QuitoRainGauges.kt`.
- `InamhiPointForecast.kt`.

Hallazgos:

- La probabilidad y la intensidad se mantienen como variables distintas.
- P03 está identificado en el código como estación `P03 - Rumihurco Machángara`, no como una magnitud meteorológica genérica.
- El resumen todavía puede presentar varios bloques consecutivos (“Lluvia activa ahora” y “Lluvia en la próxima hora”); no se modificó a ciegas porque requiere prueba con datos reales y diseño visual de la tarjeta.
- No se aprobó la interpretación de niebla, temperaturas nocturnas/diurnas ni capas meteorológicas únicamente por existencia de clases.
- La disponibilidad runtime de GeoServer/WMS debe verificarse nuevamente con una APK candidata y red operativa.

## Interfaz y rendimiento

Se identificaron componentes que pueden afectar la respuesta:

- `MainActivity.dispatchKeyEvent()` y `HomeFragment.handleRemoteKey()`.
- `FitTabletRecyclerView`.
- `HourlyTrendAdapter` y `DailyTrendAdapter`, que usan `notifyDataSetChanged()`.
- `RainNowViewHolder`, que conserva un `postDelayed` de 600 ms para devolver foco dentro de una lista interna.
- Varias rutas de `smoothScrollToPosition`/`smoothScrollBy`.

La corrección aplicada se limitó al desplazamiento principal del Home. No se alteraron todavía los adaptadores de pronóstico ni el foco interno de las listas, porque requieren una regresión visual específica para no romper D-pad.

## Validación de dispositivos físicos

### Skyworth — `192.168.100.11:5555`

- Identidad: `SWTV-20SA`, SDK 30, ABI `armeabi-v7a`.
- Estado ADB: `device`.
- APK instalada: Release 0.1.33 / versionCode 135 anterior a los cambios locales.
- Secuencia agrupada de seis eventos: 19, 20, 21, 22, 23 y 4.
- Tiempos de llamada ADB observados: 1.077–1.768 ms por evento remoto medido desde el host (es decir, aproximadamente 1,1–1,8 s); incluyen transporte y procesamiento del comando, no son una métrica pura de UI.
- `dumpsys gfxinfo`: 205 frames con jank de 91,52 %, P50 27 ms, P90 53 ms, P95 93 ms, P99 650 ms.
- PSS total: 158.810 KB.
- Resultado: **FALLIDA para fluidez actual / PENDIENTE para validar la corrección local**, porque la APK nueva no pudo compilarse ni instalarse.

### Samsung — `192.168.100.166:5555`

- Identidad: `SM-G990U2`, SDK 36, ABI `arm64-v8a`.
- Estado ADB: `device`.
- APK instalada: Release 0.1.33 / versionCode 135 anterior a los cambios locales.
- En la evidencia existente, Omitir llevó a Lugares y Atrás llevó a Home; el toolbar de Home no mostraba la ubicación.
- Secuencia agrupada de seis eventos: primer evento 824 ms por arranque; eventos posteriores 62–122 ms.
- `dumpsys gfxinfo`: 4 frames con jank de 3,77 %, P50 14 ms, P90 15 ms, P95 25 ms, P99 200 ms.
- PSS total: 140.610 KB.
- Resultado: **PENDIENTE para validar la corrección local**; la medición de la APK anterior no permite aprobar el nuevo flujo.

No se usó `emulator-5554`.

## Eficiencia de la auditoría ADB

En el bloque optimizado se aplicó:

- Una comprobación agrupada de identidad por dispositivo.
- Dos secuencias físicas separadas, una por dispositivo.
- Cero capturas después de cada pulsación.
- Lectura agrupada de memoria, frames y logcat filtrado.
- Sin esperas fijas de 5, 10 o 30 segundos.
- Sin reconexiones innecesarias.

Resultado del bloque medido: aproximadamente 11 segundos de ejecución remota para las dos secuencias y lecturas; no se contaron como latencia de la aplicación. Las pruebas físicas de cada dispositivo permanecieron secuenciales. No se repitieron capturas históricas válidas.

## Pruebas ejecutadas

| Prueba | Resultado |
|---|---|
| `python3 scripts/validate_alerta_ec.py` | **APROBADA** |
| `python3 scripts/test_alerta_ec_phase6.py` | **38/40; FALLIDA parcial** |
| `git diff --check` | **APROBADA** |
| Graphify incremental update | **APROBADA con advertencias de extractores** |
| JVM `:app:testBasicDebugUnitTest` | **BLOQUEADA**: falta Android SDK/local.properties |
| BasicRelease local | **BLOQUEADA** por el mismo SDK ausente |
| APK nueva, package, firma, SHA-256, ABI | **BLOQUEADA**: no hay APK nueva |
| Instalación física de cambios locales | **NO EJECUTADA** |
| Flujo OTA completo | **PENDIENTE** |
| Mapa y capas en APK nueva | **PENDIENTE** |
| Capturas antes/después de APK nueva | **PENDIENTE** |

Las dos fallas estáticas son:

1. Pichincha usa logotipo negro sobre blanco.
2. Pichincha tiene marco negro controlado.

No se ocultaron ni reinterpretaron esas fallas.

## Evidencias existentes

Las evidencias físicas históricas se conservan en:

- `artifacts/phase-10-17-evidence/samsung/`.
- `artifacts/phase-10-17-evidence/skyworth/`.
- `artifacts/phase-10-18-before.png`.
- `artifacts/phase-10-18-after-old-apk.png`.
- `artifacts/phase-10-18-home-old-apk.png`.

Estas capturas pertenecen a la APK instalada anterior y no se presentan como evidencia de la corrección local.

## Riesgos y pendientes

1. Compilar BasicRelease con Android SDK disponible.
2. Verificar APK, package, versionCode 135, ABI, hash y certificado original.
3. Instalar únicamente la APK candidata verificada con `adb install -r`, conservando datos.
4. Repetir en Samsung Introducción → Omitir → Home y verificar ubicación visible.
5. Repetir en Skyworth la secuencia D-pad y medir jank después del cambio.
6. Resolver o documentar las dos fallas de Pichincha.
7. Validar visualmente selector meteorológico, lluvia, mapa, capas, pagos, notificaciones y TTS.
8. Ejecutar exclusivamente `alerta-ec-release-test.yml` cuando exista un commit/push autorizado; no se ejecutó workflow cloud en esta fase para no publicar ni enviar cambios sin autorización.
9. Completar OTA hasta PackageInstaller y confirmación del usuario.

## Recomendación

No publicar ni declarar lista la Release. La corrección de navegación/ubicación y la optimización D-pad están implementadas localmente, pero faltan compilación reproducible, verificación criptográfica, instalación controlada y evidencia visual sobre la APK que contiene esos cambios.

