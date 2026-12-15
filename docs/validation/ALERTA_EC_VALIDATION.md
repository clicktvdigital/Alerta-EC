# ALERTA EC — laboratorio de validación

Este material es local. No publica APK, no despliega Pages y no modifica GitHub ni Supabase.

## Estados y ejecución

`APROBADA`, `FALLIDA`, `BLOQUEADA` y `NO EJECUTADA` son estados distintos; una prueba bloqueada no cuenta como aprobada.

```sh
python3 scripts/validate_alerta_ec.py
python3 scripts/test_alerta_ec_phase6.py
python3 scripts/alerta_ec_landing_check.py
python3 scripts/alerta_ec_controlled_lab.py --serial SERIAL --repetitions 3 --interval 0.25 --idle 30 60
bash scripts/alerta_ec_validation.sh
```

El informe se guarda en `build/alerta-ec-validation/report.md`.

El laboratorio físico guarda su referencia en `build/alerta-ec-controlled-lab/`, con un subdirectorio por serial, resúmenes JSON, capturas, memoria, `gfxinfo` y eventos filtrados. La salida de terminal solo muestra un resumen.

La primera referencia real de esta fase está documentada en `docs/validation/FASE_8_2_REFERENCE.md`.

Desde Fish se pueden usar los wrappers `scripts/alerta_ec_adb.fish` y `scripts/alerta_ec_tv_navigation.fish`; ambos conservan el mismo comportamiento seguro de los scripts Bash.

## Firma e identidad del APK

Para validar un APK sin exponer contraseñas ni tocar un keystore:

```sh
bash scripts/alerta_ec_verify_apk.sh APK CERT_SHA256 133 0.1.31 com.clicktvdigital.alertaec
```

El procedimiento compara certificado, `applicationId`, `versionCode`, `versionName` y SHA-256. El APK debug debe validarse por separado y nunca puede usarse para actualizar la instalación firmada de producción.

## SDK y compilación

El proyecto usa `compileSdk = 37`, `targetSdk = 37` y `buildToolsVersion = 37.0.0`. El Termux auditado es ARM64, Android API 36, y no tiene `android.jar`, `sdkmanager`, `avdmanager` ni `emulator`; la compilación Android y los tests instrumentales quedan `BLOQUEADA` localmente. No se debe bajar el SDK para ocultar el bloqueo.

La alternativa segura es un runner Linux compatible con herramientas oficiales de Android y las versiones Java/Gradle del proyecto, con `contents: read`, artefactos de diagnóstico de retención corta y sin pasos de Release, Pages o instalación en dispositivos.

## ADB y dispositivos

```sh
bash scripts/alerta_ec_adb.sh --serial SERIAL
```

El diagnóstico es de solo lectura: ABI, Android, resolución, RAM, versión de ALERTA EC, firma reportada por `dumpsys package`, CPU, memoria, `gfxinfo`, ANR, excepciones recientes y capturas `before/after`. El `gfxinfo` completo se guarda en archivo y la terminal muestra solo sus contadores. Todos los comandos tienen límite de tiempo y el script no instala ni desinstala aplicaciones.

Android 11+: activar Depuración inalámbrica, elegir «Emparejar con código» y ejecutar `adb pair IP:PUERTO_DE_EMPAREJAMIENTO`; después `adb connect IP:PUERTO_DE_DEPURACIÓN`.

Android antiguo: habilitar Depuración USB y autorizar el equipo; tras la conexión USB ejecutar `adb tcpip 5555`, retirar USB y ejecutar `adb connect IP:5555` en una red confiable. Estos comandos no están automatizados.

## Navegación Android TV

Con ALERTA EC abierta y el foco visible:

```sh
bash scripts/alerta_ec_tv_navigation.sh --serial SERIAL --count 100 --interval 0.08
```

La secuencia acotada ejecuta 100 pulsaciones abajo y 100 arriba, con límite global y capturas inicial/final. Completar manualmente alternancia rápida, extremo del Home, regreso al inicio, apertura/regreso de tarjetas, cambio de ubicación, actualización meteorológica, mapas, skin y pérdida/recuperación de conexión. Registrar foco visual/real, saltos, tarjetas inaccesibles, ANR, latencia y `gfxinfo`.

## Supabase `report_flags`

La migración `docs/supabase/migrations/20261214_secure_report_flags.sql` es local. Usa `auth.uid()` cuando existe y un bucket anónimo conservador cuando no existe identidad; no trata cabeceras del cliente como identidad. Incluye bloqueo transaccional, límite temporal, unicidad por reporte/hash y desactiva el ocultamiento automático heredado. El límite por IP debe vivir en Edge Function/WAF. No sustituye moderación autenticada ni detección de abuso distribuido.

Probar primero en staging, revisar duplicados antes de índices, verificar permisos de funciones `SECURITY DEFINER` y ensayar rollback desde una copia controlada. No ejecutar en producción desde este repositorio.

## Landing

La landing se genera con `scripts/build_download_site.py`. `tv`, `tvbox` y `celular-v7` son páginas distintas que el workflow actual alimenta con el mismo APK `armeabi-v7a`; no son binarios distintos. `celular` usa `arm64-v8a`. Los SHA-256 deben recalcularse desde los APK de cada compilación.

Auditoría pública sin descarga completa de APK:

```sh
python3 scripts/alerta_ec_landing_check.py
```
