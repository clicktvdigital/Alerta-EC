# ALERTA EC — FASE 10.21

## Dictamen ejecutivo

**Estado: CORRECCIONES LOCALES IMPLEMENTADAS; VALIDACIÓN DE APK NUEVA BLOQUEADA; NO APROBADA PARA PUBLICACIÓN.**

Se continuó desde Fase 10.20 sin reiniciar el proyecto ni sobrescribir cambios locales. Se implementaron correcciones concretas en foco/D-pad, desplazamiento, resumen de lluvia, estado de capas WMS y escala de pagos. La APK instalada en Samsung y Skyworth sigue siendo 0.1.33 / versionCode 135 anterior a estas modificaciones; por tanto, no se declara aprobada ninguna corrección local en hardware.

No se desinstalaron aplicaciones, no se ejecutó `pm clear`, no se borraron datos, no se incrementó la versión, no se modificó `applicationId`, certificado, keystore, secretos ni workflows de publicación.

## Estado y respaldo

- Rama: `validation/phase-10-4`.
- HEAD: `8102ff6d7`.
- Package: `com.clicktvdigital.alertaec`.
- Versión de referencia: `0.1.33 / 135`.
- `git diff --check`: **APROBADA**.
- No se creó commit ni se hizo push.

Se creó un respaldo verificable antes de la edición en:

`/data/data/com.termux/files/usr/tmp/alerta21-backup.zhjGT5`

Hashes del respaldo:

```text
542efb2dda2dd2fb0dd602dca94059c3f4b1f0535fc7c615e17379e569914a8a  AndroidManifest.xml
950c7823bcce514b0a1c83dfefa48b95838812f3509bf953db18033e17e008d3  MainActivity.kt
667a31083abb24d18f13d56aa89b8e4eca1b26a65313e14ec1b1f4830158e435  HomeFragment.kt
01c9fcf834debb46d22095a24fb15f4121c245f6ccffed1af3c83c375fdbccba  SupportSection.kt
```

## Archivos modificados

Cambios locales acumulados al cierre:

- `app/src/main/AndroidManifest.xml`
- `app/src/main/kotlin/org/breezyweather/ui/main/MainActivity.kt`
- `app/src/main/kotlin/org/breezyweather/ui/main/fragments/HomeFragment.kt`
- `app/src/main/kotlin/org/breezyweather/ui/support/SupportSection.kt`
- `app/src/main/kotlin/org/breezyweather/ui/common/widgets/TvDpadScroll.kt`
- `app/src/main/kotlin/org/breezyweather/ui/main/widgets/FitTabletRecyclerView.kt`
- `app/src/main/kotlin/org/breezyweather/ui/main/adapters/main/holder/AbstractMainViewHolder.kt`
- `app/src/main/kotlin/org/breezyweather/ui/main/adapters/main/holder/RainNowViewHolder.kt`
- `app/src/main/kotlin/org/breezyweather/ui/map/MapFragment.kt`

## Correcciones implementadas

### Android TV, foco y rendimiento

1. `TvDpadScroll.kt`

   Se sustituyó `animateScrollBy` por `scrollBy` para las listas Compose controladas por D-pad. Las flechas son interacciones de alta frecuencia; no deben acumular animaciones.

2. `FitTabletRecyclerView.kt`

   Se sustituyó `smoothScrollBy` por `scrollBy` en rutas de flechas verticales y horizontales.

3. `HomeFragment.kt`

   - Scroll principal, retorno a la parte superior y listas horarias usan desplazamiento inmediato.
   - `selectRemote()` intenta transferir el foco nativo a la vista seleccionada cuando está adjunta y es focusable.
   - El anillo visual ya no queda separado del foco real de Android.
   - El caso de inicio Samsung mantiene Home y usa `currentLocation` como fallback para mostrar ubicación.

4. `AbstractMainViewHolder.kt`

   El cambio de escala de foco TV dejó de animarse 120 ms por tecla. Se aplica directamente para no mantener el foco entre dos estados.

5. `RainNowViewHolder.kt`

   El salto a la tarjeta de colaboración usa `scrollToPosition` y `postOnAnimation` en lugar de `smoothScrollToPosition` y espera fija de 600 ms.

### Motor de lluvia

- Sin datos de weather: ahora se informa una sola vez que faltan datos para lluvia actual y próxima hora.
- Sin precipitación actual: se muestra `No está lloviendo en este momento.`.
- El pronóstico de la próxima hora permanece separado y conserva probabilidad/acumulación cuando existen datos válidos.
- No se convierten valores nulos en cero.
- P03 sigue siendo una estación EPMAPS identificada como `P03 - Rumihurco Machángara`; no se cambió su significado sin fuente adicional.

### Capas meteorológicas

En `MapFragment.kt`, después de registrar `RasterSource` y `RasterLayer`, la capa queda en `REQUESTED`, no en `VISIBLE`. Añadir una fuente al estilo solo demuestra que se creó la solicitud; no demuestra que el proveedor haya entregado píxeles. Esto evita presentar como visible una capa vacía.

El sistema existente conserva estados `LOADING`, `REQUESTED`, `VISIBLE`, `NO_DATA`, `EXPIRED` y `ERROR`. La confirmación de píxeles renderizados requiere una API/evento MapLibre compatible y prueba runtime; queda pendiente y no se simuló.

### Pagos

En `SupportSection.kt`:

- PayPhone: máximo `420.dp`.
- Binance: máximo `420.dp` en teléfono y `640.dp` en TV.
- Pichincha: máximo `520.dp` en teléfono y `600.dp` en TV.
- `ContentScale.Fit` conserva proporciones.
- Pichincha continúa usando `alertaec_marca_pichincha_profesional`, recurso RGBA transparente, sin marco blanco ni borde negro forzado.

## Auditoría multiagente

- Android Architect: confirmó la cadena `MainActivity → ViewModel → currentLocation/validLocationList → HomeFragment` y riesgos de integración de scroll síncrono.
- Android TV Specialist: confirmó que el anillo podía existir sin foco nativo y que había carreras de focusability; midió jank y latencia en Skyworth.
- Mobile/QA Specialist: verificó Samsung físico, package, versión y ausencia de crash/ANR en la sesión disponible; navegación completa queda pendiente.
- Weather/Map Specialist: confirmó que `MapFragment` marcaba `VISIBLE` antes de comprobar teselas; recomendó mantener estado de solicitud.
- UI/UX con `emil-design-eng`: confirmó que las acciones de alta frecuencia no deben animarse y que los logos requieren escala por marca/dispositivo.
- OTA/Security: confirmó inconsistencia del manifiesto remoto y ausencia de `certificate_sha256`/`min_version_code`.
- QA/Architecture: no observó errores sintácticos evidentes, pero la compilación real sigue bloqueada por SDK.

## Graphify

Se ejecutó consulta focalizada antes de revisar los componentes y `graphify update .` después de los cambios.

Resultado:

- 13.131 nodos.
- 37.040 relaciones.
- 959 comunidades.
- Advertencias: extractores ausentes para JSON, Python, Bash y SQL; esas áreas no están completamente representadas.

## Validación estática

- `python3 scripts/validate_alerta_ec.py`: **APROBADA**.
- `python3 scripts/test_alerta_ec_phase6.py`: **38/40**.
- `git diff --check`: **APROBADA**.

Las dos fallas de Phase 6 son:

1. `Pichincha usa logotipo negro sobre blanco`.
2. `Pichincha tiene marco negro controlado`.

Son comprobaciones históricas que esperan explícitamente fondo blanco y borde negro, mientras el requisito vigente exige eliminar ese fondo/marco. No se añadió un borde artificial para hacer pasar una prueba contradictoria.

## Compilación

Se ejecutó:

```text
./gradlew :app:testBasicDebugUnitTest :app:lintBasicRelease :app:assembleBasicRelease --no-daemon
```

Resultado: **BLOQUEADA antes de compilar el módulo Android**.

Error real:

```text
SDK location not found. Define a valid SDK location with an ANDROID_HOME environment variable
or by setting the sdk.dir path in local.properties.
```

No se declaró éxito de Kotlin, JVM, Lint ni BasicRelease.

## GitHub Actions y Release

El run anterior `49482528032` de `alerta-ec-release-test.yml` fue exitoso, pero corresponde al commit anterior y no contiene los cambios locales de esta fase.

No se ejecutó un workflow nuevo porque:

- Los cambios siguen sin commit/push.
- El entorno local no tiene Android SDK.
- Ejecutar el workflow sobre el commit remoto anterior no validaría esta candidata.
- No existe autorización para hacer push/commit automático en `AGENTS.md`.

No se ejecutaron workflows de publicación.

## OTA

La auditoría de `ReleaseService`, `Release`, `AppUpdateInstaller` y `AppUpdateDownloadWorker` confirmó:

- Package y certificado se validan en el instalador.
- `FileProvider` y `REQUEST_INSTALL_PACKAGES` están configurados.
- El manifiesto remoto anuncia `0.1.31 / 133`, inferior a la instalada `0.1.33 / 135`.
- Falta `certificate_sha256`.
- Falta `min_version_code`.
- El fallback de GitHub Releases no proporciona metadatos completos aceptados por el instalador.

Estado OTA: **BLOQUEADA**. No se descargó ni instaló ningún APK OTA y no se modificó el manifiesto oficial.

## Dispositivos físicos

### Skyworth — `192.168.100.11:5555`

- Modelo: `SWTV-20SA`.
- ABI: `armeabi-v7a`.
- APK instalada: `0.1.33 / 135`.
- Package: `com.clicktvdigital.alertaec`.
- Firma observada: `29782d25`.
- No se instaló la APK local.
- Mediciones del agente TV en sesión controlada: 653 frames, 58,35 % janky, P50 18 ms, P90 19 ms, P95 19 ms, P99 38 ms; otra sesión de scroll registró 98,48 % janky.
- InputDispatcher mostró avisos de foco ausente temporal durante arranque/sueño.
- UIAutomator mostró foco final en `ImageButton Lista de ubicaciones`, no necesariamente en una tarjeta.
- Resultado D-pad: **BLOQUEADO/PARCIAL**, pendiente de APK nueva y repetición limpia.

### Samsung — `192.168.100.166:5555`

- Modelo: `SM-G990U2`.
- ABI: `arm64-v8a`.
- APK instalada: `0.1.33 / 135`.
- Package: `com.clicktvdigital.alertaec`.
- Firma observada: `29782d25`.
- No se instaló la APK local.
- MainActivity abrió y permaneció en primer plano.
- No se observaron `FATAL EXCEPTION` ni `ANR in` en la sesión QA.
- PSS/RSS puntual reportado: 101.290/140.896 KB.
- Navegación táctil básica y selector horario: **APROBADOS solo para la APK instalada anterior y esa sesión**.
- Intro → Omitir → Home, ubicación corregida, mapas, capas, pagos, TTS, widgets y OTA: **PENDIENTES** para APK nueva.

No se utilizó `emulator-5554`.

## Evidencias

Evidencias históricas conservadas:

- `artifacts/phase-10-17-evidence/samsung/`.
- `artifacts/phase-10-17-evidence/skyworth/`.
- `artifacts/phase-10-18-before.png`.
- `artifacts/phase-10-18-after-old-apk.png`.
- `artifacts/phase-10-18-home-old-apk.png`.
- `artifacts/ota-audit-installed/`.

No se generaron capturas antes/después de la APK modificada porque no fue posible compilarla ni instalarla. No se presentan capturas de la APK anterior como evidencia de estas correcciones.

## Pruebas pendientes obligatorias

1. Habilitar Android SDK compatible o usar el entorno cloud autorizado.
2. Revisar diff y crear commit solo con autorización.
3. Ejecutar exclusivamente `alerta-ec-release-test.yml`.
4. Verificar APK: package, versionCode/versionName, ABI, hash y certificado.
5. Instalar con `adb install -r` en Samsung y Skyworth conservando datos.
6. Repetir Intro → Omitir → Home y ubicación en Samsung.
7. Repetir D-pad, foco, OK, BACK y extremos horizontales en Skyworth.
8. Capturar pagos, icono, lluvia, pronóstico horario y mapa/capas.
9. Confirmar renderizado real de cada capa WMS; `REQUESTED` no equivale a visible.
10. Ejecutar OTA hasta PackageInstaller con confirmación del usuario.

## Recomendación

No publicar ni declarar la aplicación lista. Las correcciones locales son pequeñas y trazables, pero la cadena de validación real está incompleta: no hay APK nueva, no hay firma/hash de candidata, no hay instalación controlada de estos cambios y el rendimiento TV aún no tiene una medición limpia posterior.

