# ALERTA EC — Informe Fase 10.23

**Estado:** BLOQUEADA antes de compilación cloud e instalación de la nueva candidata.  
**Rama:** `validation/phase-10-4`  
**Package:** `com.clicktvdigital.alertaec`  
**Versión de referencia:** `0.1.33` / `versionCode 135`

## Cambios implementados localmente

1. `HourlyTrendAdapter.kt`
   - La lista ya no depende exclusivamente de una preferencia histórica con dos elementos.
   - Se conservan las variables configuradas y se agregan las restantes variables disponibles.
   - El grupo de botones puede enviar las adicionales al overflow real.

2. `DailyTrendAdapter.kt`
   - Misma normalización para el pronóstico diario.
   - Se eliminan las diferencias causadas únicamente por preferencias persistidas entre teléfono y TV.

3. `SupportSection.kt`
   - Mayor área vertical de renderizado para PayPhone y Binance.
   - Se mantienen `ContentScale.Fit`, transparencia, proporciones, QR y enlaces.
   - Pichincha continúa sin fondo blanco ni borde forzado.

4. `InamhiWmsTiles.kt`
   - `EXCEPTIONS=BLANK` fue sustituido por `EXCEPTIONS=INIMAGE` para evitar que errores WMS parezcan teselas transparentes válidas.

## Causas identificadas

- Samsung y Skyworth no tenían una bifurcación directa por dispositivo.
- La diferencia provenía de preferencias persistidas, el filtro `isValid(location)` y el overflow de `MaterialButtonGroup`.
- Con solo dos elementos almacenados no había elementos adicionales que el overflow pudiera mostrar.
- Las marcas PayPhone/Binance estaban limitadas por un área vertical pequeña respecto de su escala legible.
- El WMS podía ocultar errores del proveedor con respuestas transparentes mediante `EXCEPTIONS=BLANK`.

## Icono de aplicación

La auditoría confirmó que BasicRelease usa:

- Manifest: `@mipmap/ic_launcher` y `@mipmap/ic_launcher_round`.
- Source set Basic: `app/src/res_fork`.
- Adaptive icon: `mipmap-anydpi-v26/ic_launcher.xml`.
- Foreground: `ic_launcher_foreground_safe.xml` → `ic_launcher_foreground.png`.
- Imagen del cóndor con ambas alas: `432x432`, contenido recortado aproximado `406x403`.
- Recursos legacy por densidad presentes.

No se cambió el icono a ciegas. La comprobación definitiva del recurso empaquetado y del launcher Samsung/Skyworth queda pendiente de la nueva APK.

## Validaciones ejecutadas

- `git diff --check`: **APROBADA**.
- `python3 scripts/validate_alerta_ec.py`: **APROBADA**.
- `python3 scripts/test_alerta_ec_phase6.py`: **38/40 APROBADAS**. Las dos fallas son checks obsoletos que exigen fondo blanco y borde negro para Pichincha, contrario al requisito actual de transparencia.
- `graphify update .`: ejecutado; completó extracción incremental, con advertencias conocidas por extractores JSON/Python/Bash/SQL no instalados.
- `./gradlew :app:testBasicDebugUnitTest --no-daemon`: **BLOQUEADA** por `SDK location not found`; no existe `local.properties` válido ni `ANDROID_HOME` configurado.

## Pendientes bloqueados

1. Commit y push del cambio local: requiere autorización explícita según `AGENTS.md`.
2. Ejecutar exclusivamente `alerta-ec-release-test.yml` sobre el commit de Fase 10.23.
3. Verificar package, versionCode, certificado, ABI y hash de la nueva APK.
4. Instalar con `adb install -r` la APK nueva en:
   - Skyworth `192.168.100.11:5555`, ARMv7.
   - Samsung `192.168.100.166:5555`, ARM64.
5. Comprobar visualmente cinco opciones, overflow, logos, icono, mapa, capas y leyendas en ambos dispositivos.
6. Confirmar que las capas WMS entreguen píxeles reales; no basta con que exista `RasterLayer`.

## Dictamen

La causa del selector y los ajustes de logos/WMS fueron corregidos localmente y pasaron validación estática. La fase **no puede declararse completada**: todavía no existe una APK 10.23 compilada ni evidencia visual posterior. No se ejecutó push, workflow, instalación ni publicación.

