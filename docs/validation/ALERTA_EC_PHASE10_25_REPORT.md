# ALERTA EC — Informe Fase 10.25

**Estado:** BLOQUEADA antes de APK cloud e instalación física.  
**Rama:** `validation/phase-10-4`  
**Package:** `com.clicktvdigital.alertaec`  
**Versión instalada de referencia:** `0.1.33` / `versionCode 135`  
**Fecha:** 15 de diciembre de 2026

## Conservación

- Se conservaron todos los cambios locales de Fases 10.22–10.24.
- No se ejecutó `git reset`, `git clean`, checkout destructivo, `pm clear` ni desinstalación.
- No se cambiaron package, applicationId, firma, certificado, keystore, secretos ni versionCode.
- Respaldos Fase 10.25:
  `/data/data/com.termux/files/usr/tmp/alerta25-backup.rGQr7I`
- Los hashes están en `SHA256SUMS.txt` y `phase25-current-SHA256SUMS.txt` dentro de ese directorio.

## Correcciones implementadas

### Seguridad OTA

Archivo: `app/src/main/kotlin/org/breezyweather/background/updater/AppUpdateInstaller.kt`.

- Se incorporó un pin local inmutable del certificado de producción:
  `06badd26afa4dfe2653209d6d4e9431ef4cffbd535c9d55297aa24f8df7a125e`.
- La APK ya no confía exclusivamente en el certificado recibido del manifiesto.
- Se exige `certificate_sha256` igual al pin local.
- Se exige `version_code` positivo, superior a la versión instalada y exactamente igual al `versionCode` de la APK.
- Se exige versión no vacía, tamaño de APK positivo, SHA-256 válido, package idéntico y ABI compatible.
- Se conserva WorkManager, descarga reanudable, progreso, validación SHA-256 y PackageInstaller oficial.
- No se habilita instalación silenciosa ni se abre la landing page para instalar.

### Manifiesto de descargas

Archivo: `scripts/alerta_ec_landing_check.py`.

El validador ahora espera la referencia instalada `0.1.33/135`, el certificado original y `min_version_code` positivo. No modifica ni publica `version.json`.

Resultado contra el sitio remoto actual:

- `version.json` responde: **APROBADA**.
- Cuatro perfiles y APK accesibles: **APROBADO**.
- Version pública: **FALLIDA**, remoto anuncia `0.1.31`.
- versionCode público: **FALLIDA**, remoto anuncia `133`.
- Certificado de producción publicado: **FALLIDA**.
- `min_version_code`: **FALLIDA**.

Conclusión OTA: **RECHAZADA correctamente** hasta sincronizar un manifiesto real con artefactos firmados. No se inventó ni desplegó una versión.

### Selectores meteorológicos

Archivos:

- `HourlyTrendAdapter.kt`
- `DailyTrendAdapter.kt`
- `HourlyTrendDisplay.kt`
- `DailyTrendDisplay.kt`

Correcciones:

- Se agregan variables válidas ausentes de preferencias históricas.
- Se eliminan duplicados persistidos mediante `distinct()`.
- Se conserva el orden configurado y se completa con el resto de variables.
- Se mantiene el filtro de datos válidos; las variables sin datos aún requieren una mejora de UI para aparecer deshabilitadas como “Sin datos”, en vez de desaparecer.

Estado: **implementado estáticamente; no aprobado visualmente**. El reparto exacto de cinco botones directos sigue dependiendo de las dimensiones reales de `MaterialButtonGroup`.

### Mapas WMS y leyendas

Archivos:

- `InamhiWmsTiles.kt`
- `InamhiLayerStatus.kt`
- `InamhiLegend.kt`
- `MapFragment.kt`
- pruebas WMS relacionadas.

Correcciones:

- `EXCEPTIONS=INIMAGE` para no ocultar errores como transparencia.
- Nuevo estado `DATA_RECEIVED`, separado de `VISIBLE`.
- `DATA_RECEIVED` comunica que el servidor entregó datos pero el renderizado aún no está confirmado.
- Las leyendas fallback se marcan como `orientativa`.
- La leyenda se posiciona debajo de la dirección GPS usando su altura real y listener de layout.
- `VISIBLE` no se asigna solo por agregar `RasterSource`/`RasterLayer`.

Estado: **implementado estáticamente; datos WMS y píxeles reales bloqueados**. El endpoint INAMHI no respondió desde el entorno de desarrollo, por lo que no se declara ninguna capa funcional.

### Pagos e icono

- `SupportSection.kt` conserva `ContentScale.Fit`, transparencia, QR, enlaces y proporciones.
- PayPhone y Binance reciben mayor espacio efectivo según teléfono/TV.
- Pichincha permanece sin fondo blanco ni borde forzado.
- Basic utiliza `res_fork` con adaptive icon del cóndor, foreground, monochrome, densidades y banner TV.

Estado: **pendiente de APK nueva y comprobación visual en Samsung/Skyworth**.

## Validaciones ejecutadas

- `graphify query`: **EJECUTADO** antes de revisar la cadena OTA/WMS.
- `graphify update . --no-cluster`: **EJECUTADO**, grafo actualizado a 13.135 nodos y 37.059 relaciones. Persisten advertencias por extractores JSON/Python/Bash/SQL ausentes.
- `git diff --check`: **APROBADA**.
- `python3 scripts/validate_alerta_ec.py`: **APROBADA**.
- `python3 scripts/test_alerta_ec_phase6.py`: **38/40 APROBADAS**. Las dos fallas exigen fondo blanco y borde negro de Pichincha, contrario al requisito actual de transparencia.
- `python3 -m py_compile scripts/alerta_ec_landing_check.py`: **APROBADA**.
- `./gradlew :app:testBasicDebugUnitTest --no-daemon`: **BLOQUEADA** por falta de Android SDK (`local.properties`/`ANDROID_HOME`). No alcanzó compilación Kotlin.

## Cloud e instalación física

**BLOQUEADAS.** No se hizo commit ni push de Fase 10.25 porque `AGENTS.md` exige autorización explícita. En consecuencia:

- No se ejecutó `alerta-ec-release-test.yml` para este cambio.
- No se generó APK candidata 10.25.
- No se instaló nada en Skyworth `192.168.100.11:5555`.
- No se instaló nada en Samsung `192.168.100.166:5555`.
- No se utilizó `emulator-5554` como sustituto.

## Pendientes críticos

1. Autorizar commit y push a `validation/phase-10-4`.
2. Ejecutar exclusivamente `alerta-ec-release-test.yml`.
3. Verificar package, versión, ABI, hashes, APK v2/v3 y certificado original.
4. Instalar con `adb install -r` las variantes ARMv7 y ARM64 verificadas.
5. Validar cinco opciones/overflow y selección en ambos dispositivos.
6. Validar logos e icono en launcher, información de aplicación y banner TV.
7. Probar GetCapabilities/GetMap, HTTP, Content-Type, PNG, TIME y píxeles reales de cada capa.
8. Repetir métricas limpias de navegación, jank, memoria, ANR y excepciones.
9. Sincronizar el manifiesto OTA únicamente con artefactos reales firmados.

## Dictamen final

La seguridad OTA quedó fortalecida localmente y el cliente ahora rechaza el manifiesto remoto obsoleto. También se implementaron correcciones de deduplicación, estado WMS, leyendas e interfaz. La fase **no está terminada ni aprobada** porque faltan SDK local/cloud, APK nueva, instalación y evidencia física real en ambos dispositivos.

