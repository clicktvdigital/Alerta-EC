# ALERTA EC — Informe Fase 10.24

**Estado:** BLOQUEADA antes de APK cloud e instalación física.  
**Rama:** `validation/phase-10-4`  
**Package:** `com.clicktvdigital.alertaec`  
**Versión de referencia:** `0.1.33` / `versionCode 135`  
**Fecha:** 15 de diciembre de 2026

## Continuidad y conservación

- Se conservaron los cambios locales de Fase 10.23.
- No se ejecutó `git reset`, `git clean`, checkout destructivo, `pm clear` ni desinstalación.
- No se modificaron `applicationId`, firma, certificado, keystore ni secretos.
- No se modificó el `versionCode`.
- Se creó respaldo verificable en:
  `/data/data/com.termux/files/usr/tmp/alerta24-backup.Tn9VNX`
- Hashes del respaldo en `SHA256SUMS.txt`:
  - `DailyTrendAdapter.kt`: `cb29079f500ea91b6a9c172df794025b19415c366b77b68aeb93dbeb22e8d0f3`
  - `HourlyTrendAdapter.kt`: `0564a2e49bf37ba6b52a8e0a901ae56d69d9e1b7bb09ba60bec05df39ce89692`
  - `InamhiWmsTiles.kt`: `70f61af11d0decd8bc7592844baae5d0794670399e0c6e888c98ddcaa6cc0362`
  - `SupportSection.kt`: `c78054817bf064149d21a75a5f72f87af4fdcf1db9b16d4ba4a6e89ef4cc8b4d`

## Cambios reales integrados localmente

### Selectores meteorológicos

Archivos:

- `HourlyTrendAdapter.kt`
- `DailyTrendAdapter.kt`

Correcciones:

- Se conserva el orden configurado por el usuario.
- Se agregan las variables válidas ausentes en preferencias históricas.
- Se aplica `distinct()` para eliminar duplicados.
- El overflow recibe opciones reales en lugar de una lista ya reducida a dos elementos.
- No se cambia el `applicationId` ni la persistencia existente.

Causa confirmada: preferencias persistidas distintas entre dispositivos, combinadas con el filtro `isValid(location)` y `MaterialButtonGroup` con overflow. No existe una bifurcación directa Samsung/TV que explique por sí sola la diferencia.

### Pagos

Archivo:

- `SupportSection.kt`

Correcciones:

- Área de marca aumentada de forma adaptativa para teléfono y TV.
- `ContentScale.Fit` preservado.
- No se deforman PayPhone, Binance ni Pichincha.
- Se conserva transparencia de Pichincha, QR, URLs y validación HTTPS.

La comprobación visual real queda pendiente hasta compilar e instalar esta versión.

### WMS

Archivo:

- `InamhiWmsTiles.kt`

Corrección:

- `EXCEPTIONS=BLANK` → `EXCEPTIONS=INIMAGE`, evitando que los errores del proveedor parezcan imágenes transparentes válidas.
- El estado de capa continúa siendo `REQUESTED` hasta que exista confirmación de datos; no se declara `VISIBLE` solo por registrar `RasterSource`/`RasterLayer`.

El endpoint INAMHI no respondió desde este entorno durante la auditoría; la entrega efectiva de píxeles sigue pendiente de prueba real.

### Icono

La auditoría del Basic source set confirmó que el manifest usa `@mipmap/ic_launcher` y `@mipmap/ic_launcher_round`, y que Basic agrega `res_fork` con adaptive icon, foreground del cóndor y recursos por densidad. No se sustituyeron recursos correctos a ciegas. La comprobación del launcher real requiere una APK nueva y dispositivos accesibles.

## Validaciones ejecutadas

- `graphify query`: ejecutado antes de la inspección focalizada.
- `graphify update .`: ejecutado anteriormente para estos cambios; presenta advertencias conocidas por extractores JSON/Python/Bash/SQL no instalados.
- `git diff --check`: **APROBADA**.
- `python3 scripts/validate_alerta_ec.py`: **APROBADA**.
- `python3 scripts/test_alerta_ec_phase6.py`: **38/40 APROBADAS**. Las dos fallas requieren fondo blanco y borde negro en Pichincha, contradiciendo el requisito vigente de transparencia.
- JVM `./gradlew :app:testBasicDebugUnitTest --no-daemon`: **BLOQUEADA** por `SDK location not found`.

## Cloud, APK e instalación

**BLOQUEADOS.** No se ejecutó commit ni push de estos cambios porque `AGENTS.md` exige autorización explícita. Por ello no se ejecutó `alerta-ec-release-test.yml`, no existe APK 10.24 verificada y no se instaló nada en:

- Skyworth `192.168.100.11:5555`.
- Samsung `192.168.100.166:5555`.

La APK 0.1.33 anterior no se reutilizó para declarar esta fase aprobada.

## Pruebas pendientes

1. Autorizar commit/push a `validation/phase-10-4`.
2. Ejecutar únicamente `alerta-ec-release-test.yml`.
3. Verificar package, version, ABI, SHA-256 y certificado original.
4. Instalar con `adb install -r` las variantes ARMv7/ARM64 verificadas.
5. Comprobar cinco opciones y overflow en ambos dispositivos.
6. Comprobar PayPhone, Binance y Pichincha visualmente.
7. Comprobar icono del launcher, información de aplicación y banner TV.
8. Probar respuesta HTTP/GetMap y píxeles reales de cada capa WMS.
9. Confirmar leyendas sin superposición con dirección GPS.
10. Medir navegación, jank, memoria, ANR y excepciones.

## Dictamen

Las correcciones locales de selector, deduplicación, área de logos y diagnóstico WMS están implementadas y validadas estáticamente. La Fase 10.24 **no está terminada ni aprobada**: falta autorización para publicar el cambio en la rama de validación, compilación cloud, instalación y evidencia visual real en Samsung y Skyworth.

