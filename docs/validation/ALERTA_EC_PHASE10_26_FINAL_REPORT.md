# ALERTA EC — Fase 10.26: informe final de validación

Fecha: 15 de diciembre de 2026  
Rama: `validation/phase-10-4`  
Package: `com.clicktvdigital.alertaec`  
Versión candidata: `0.1.33` / `versionCode 135`

## Dictamen ejecutivo

La candidata fue compilada correctamente en GitHub Actions sobre el commit exacto `ad55f41088ad7065165e7144cacd054bbc24c724`. Las APK ARMv7 y ARM64 fueron verificadas e instaladas con `adb install -r` en Skyworth y Samsung, conservando ambas instalaciones y sus datos. El primer intento contra Samsung fue rechazado, pero la reconexión posterior fue exitosa.

La fase queda **BLOQUEADA para aprobación multidispositivo y publicación**. No se aprueba OTA de extremo a extremo: el manifiesto oficial continúa anunciando `0.1.31/133`, inferior a la instalada, y no existe un endpoint staging autorizado para una actualización superior firmada.

## Estado inicial y conservación

- Rama confirmada: `validation/phase-10-4`.
- Commits de esta fase: `23a832f14` y `ad55f4108`.
- No se modificaron `applicationId`, secretos, keystore, certificado ni workflows de publicación.
- Se conservaron los archivos locales históricos y `artifacts/`; no se incluyeron en commits.
- Respaldos verificables:
  - Fase 10.24: `/data/data/com.termux/files/usr/tmp/alerta24-backup.Tn9VNX`.
  - Fase 10.25: `/data/data/com.termux/files/usr/tmp/alerta25-backup.rGQr7I`.
  - Los hashes están en `phase25-current-SHA256SUMS.txt` y el hash previo de `AppUpdateInstaller` está documentado en el respaldo de Fase 10.25.
- `git diff --check`: aprobado para los cambios de código de esta fase.

## Correcciones implementadas

### OTA y seguridad

`AppUpdateInstaller.kt` ahora usa un pin local inmutable del certificado de producción:

`06badd26afa4dfe2653209d6d4e9431ef4cffbd535c9d55297aa24f8df7a125e`

También exige package, ABI, dominio HTTPS permitido, SHA-256, tamaño positivo, `versionCode` superior, coincidencia exacta entre el manifiesto y el APK y certificado igual al pin local. Se corrigió la comparación `Long`/`Int` del `versionCode` en `ad55f4108`.

### Selectores meteorológicos

`HourlyTrendDisplay.kt` y `DailyTrendDisplay.kt` eliminan duplicados persistidos. Los adaptadores conservan el orden configurado y agregan las variables faltantes. Limitación pendiente: la disponibilidad de datos todavía puede reducir las opciones visibles; no se demostró aún en Samsung ni se garantiza automáticamente una fila de cinco botones en todos los anchos.

### WMS y mapa

- `InamhiWmsTiles.kt`: excepciones WMS solicitadas con `INIMAGE`.
- `InamhiLayerStatus.kt`: añadido `DATA_RECEIVED`, separado de `VISIBLE`.
- `InamhiLegend.kt`: las leyendas fallback se identifican como orientativas.
- `MapFragment.kt`: la leyenda se posiciona debajo de la dirección, respetando su altura real.
- No se marcó una capa como `VISIBLE` únicamente por registrar `RasterSource`/`RasterLayer`.

La validación de píxeles meteorológicos reales en proveedor/MapLibre sigue pendiente; no se declara ninguna capa meteorológica aprobada.

### Pagos

`SupportSection.kt` usa alturas y tamaños mínimos diferenciados para teléfono y TV, manteniendo `ContentScale.Fit`, proporciones y transparencia. No se realizó aprobación visual en Samsung y la captura gráfica del Skyworth quedó bloqueada por el firmware.

### Pruebas

Se actualizaron `HourlyTrendDisplayTest.kt`, `DailyTrendDisplayTest.kt`, `InamhiLayerStatusTest.kt` e `InamhiLayersTest.kt` para deduplicación, estados WMS y `EXCEPTIONS=INIMAGE`.

## Archivos modificados en Fase 10.26

- `app/src/main/java/org/breezyweather/background/updater/AppUpdateInstaller.kt`
- `app/src/main/java/org/breezyweather/common/options/appearance/DailyTrendDisplay.kt`
- `app/src/main/java/org/breezyweather/common/options/appearance/HourlyTrendDisplay.kt`
- `app/src/main/java/org/breezyweather/ui/main/adapters/trend/DailyTrendAdapter.kt`
- `app/src/main/java/org/breezyweather/ui/main/adapters/trend/HourlyTrendAdapter.kt`
- `app/src/main/java/org/breezyweather/ui/map/InamhiLayerStatus.kt`
- `app/src/main/java/org/breezyweather/ui/map/InamhiLegend.kt`
- `app/src/main/java/org/breezyweather/ui/map/InamhiWmsTiles.kt`
- `app/src/main/java/org/breezyweather/ui/map/MapFragment.kt`
- `app/src/main/java/org/breezyweather/ui/support/SupportSection.kt`
- pruebas unitarias meteorológicas y de selectores.
- `scripts/alerta_ec_landing_check.py`

## Compilación cloud

Workflow exclusivo: `alerta-ec-release-test.yml`  
Run: [49568655365](https://github.com/clicktvdigital/Alerta-EC/actions/runs/49568655365)  
Job: `build-and-release` / `152629826549`  
Commit verificado: `ad55f41088ad7065165e7144cacd054bbc24c724`  
Resultado: **APROBADA**.

Pasos cloud aprobados: Java 17, Android SDK, configuración de firma, compilación Release, verificación APK/firma/identidad y entrega de artefactos. No se ejecutó ningún workflow de publicación.

## Artefactos y verificación criptográfica

Directorio: `artifacts/phase-10-26-run-49568655365/ALERTA-EC-v0.1.33-RELEASE-PRUEBA/`

| APK | ABI | SHA-256 | Estado |
|---|---|---|---|
| `alertaec-phone-arm64-v8a.apk` | `arm64-v8a` | `fff76eca84e7fe9977b898e277a61be21a384a219011d7de45a45d062a1fac7d` | APROBADA |
| `alertaec-phone-armeabi-v7a.apk` | `armeabi-v7a` | `3ac1fd3ee264737c85bbb6604c7233e1c8179329ce79b6fce115b2b98d4fec45` | APROBADA |
| `alertaec-tv-fhd-armeabi-v7a.apk` | `armeabi-v7a` | `3ac1fd3ee264737c85bbb6604c7233e1c8179329ce79b6fce115b2b98d4fec45` | APROBADA |
| `alertaec-tvbox-hd-armeabi-v7a.apk` | `armeabi-v7a` | `3ac1fd3ee264737c85bbb6604c7233e1c8179329ce79b6fce115b2b98d4fec45` | APROBADA |

Todas reportan package `com.clicktvdigital.alertaec`, `versionName 0.1.33`, `versionCode 135`, firma APK v2 válida y un único firmante. El certificado SHA-256 de la APK es exactamente `06badd26afa4dfe2653209d6d4e9431ef4cffbd535c9d55297aa24f8df7a125e`.

## Dispositivos físicos

### Skyworth `192.168.100.11:5555`

- Identidad: `SWTV-20SA`, producto `SW4H_B`, ABI `armeabi-v7a`.
- Conectividad: **APROBADA** tras `adb connect` explícito.
- APK instalada: `alertaec-tvbox-hd-armeabi-v7a.apk` mediante `adb install -r`.
- Resultado de instalación: **APROBADA**.
- Después de instalar: package correcto, `0.1.33/135`, datos conservados según la actualización in-place.
- Inicio y navegación de introducción: **APROBADOS parcialmente**. `Omitir introducción` llevó a la pantalla meteorológica/Home, con `Atucucho, Quito`, estado meteorológico, pronóstico y P03 visibles en UIAutomator.
- Evidencia UI: `artifacts/phase-10-26-evidence/skyworth/alerta_phase10_26_sky_after_skip.xml`.
- Captura PNG: **BLOQUEADA**; el firmware devolvió `open mma dev failed` al usar `screencap`.
- Métricas de la candidata tras 200 frames: 65 janky frames (32.50%), P50 13 ms, P90 28 ms, P95 65 ms, P99 1350 ms, PSS 145273 kB, RSS 222872 kB. Esto no aprueba rendimiento; el P99 y el jank requieren corrección/medición adicional.
- D-pad completo, overflow, capas WMS, pagos, icono del launcher y OTA: **PENDIENTES/BLOQUEADOS** por falta de evidencia visual suficiente.

### Samsung `192.168.100.166:5555`

- Conexión inicial: rechazada; reintento posterior: **APROBADO**. `ping` respondió sin pérdida y ADB identificó `SM-G990U2`, `arm64-v8a`.
- APK instalada: `alertaec-phone-arm64-v8a.apk` mediante `adb install -r`.
- Resultado de instalación: **APROBADA**.
- Después de instalar: package correcto, `0.1.33/135`, firma coincidente y datos conservados según la actualización in-place.
- Evidencia UI: `artifacts/phase-10-26-evidence/samsung/alerta_phase10_26_samsung_start.xml`.
- Inicio de `MainActivity`: **APROBADO**. El árbol UI mostró `Omitir introducción`, `Atucucho, Quito`, temperatura, sensación térmica, lluvia, P03 y acceso al mapa.
- Estabilidad del bloque observado: no se encontraron `FATAL EXCEPTION` ni `ANR in` en el filtro de logcat ejecutado.
- Métricas observadas: 641 frames, 5 janky frames (0.78%), P50 5 ms, P90 7 ms, P95 10 ms, P99 34 ms, PSS 138837 kB, RSS 218420 kB.
- Se obtuvo un archivo PNG técnicamente válido en `artifacts/phase-10-26-evidence/samsung/alerta_phase10_26_samsung_home.png`, pero la imagen no muestra la interfaz de ALERTA EC en primer plano; por tanto no cuenta como evidencia visual funcional de la aplicación.
- Icono, selectores completos, pagos, mapas/capas, navegación táctil exhaustiva y OTA: **PENDIENTES**; la existencia del texto en UI no equivale a aprobación visual o funcional completa.

## Validaciones locales

- `python3 scripts/validate_alerta_ec.py`: **APROBADA** (`VALIDACION ALERTA EC: OK`).
- `python3 scripts/test_alerta_ec_phase6.py`: **FALLIDA PARCIAL**: 38/40; dos comprobaciones históricas aún esperan fondo blanco/borde negro de Pichincha, incompatibles con el requisito actual de transparencia.
- `python3 -m py_compile scripts/alerta_ec_landing_check.py`: **APROBADA**.
- JVM local: **BLOQUEADA** por falta de Android SDK (`SDK location not found`); la compilación y verificación cloud sí fueron ejecutadas.

## OTA

Estado: **BLOQUEADA / NO APROBADA**.

El validador del manifiesto público detectó `0.1.31/133`, certificado ausente/no coincidente y `min_version_code` insuficiente frente a la instalación `135`. No se modificó ni desplegó el manifiesto oficial. Tampoco existe un endpoint staging autorizado con APK superior, firma original, SHA-256 y datos coherentes para ejecutar una actualización real. Se verificó la defensa local del instalador, pero no el flujo físico completo de descarga, instalación y conservación de datos.

## Pendientes críticos

1. Recuperar conectividad del Samsung y repetir instalación/pruebas con su APK ARM64.
2. Corregir o actualizar mediante el proceso autorizado el entorno de pruebas OTA; no usar el manifiesto público obsoleto.
3. Ejecutar JVM con Android SDK disponible.
4. Resolver las dos aserciones históricas del validador de Fase 6 o documentar su retiro formal.
5. Medir y corregir el jank/P99 observado en Skyworth.
6. Obtener capturas PNG válidas de ambos dispositivos y comprobar icono, pagos, selectores, mapa y leyendas.
7. Validar GetCapabilities/GetMap, PNG real y renderizado de cada capa WMS; ninguna está aprobada actualmente.

## Recomendación de publicación

**NO PUBLICAR.** La compilación, firma, package y artefactos son correctos, pero faltan la validación física completa en Samsung, la evidencia visual suficiente, la validación real de capas meteorológicas y una prueba OTA extremo a extremo segura. La APK candidata queda apta para continuar validación controlada, no para Release pública.
