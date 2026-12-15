# ALERTA EC — Informe Fase 10.22

**Fecha:** 15 de diciembre de 2026  
**Rama:** `validation/phase-10-4`  
**Commit candidato:** `30322920d` — `fix(phase10.22): stabilize TV focus weather status and payment scaling`  
**Package:** `com.clicktvdigital.alertaec`  
**Versión:** `0.1.33` / `versionCode 135`

## Dictamen ejecutivo

La APK candidata se compiló correctamente en GitHub Actions, se verificó criptográficamente y se instaló con `adb install -r` en Skyworth y Samsung sin desinstalar ni borrar datos. La validación no queda aprobada para publicación: el Samsung está bloqueado por keyguard y el Skyworth perdió conectividad ADB antes de obtener una captura PNG válida; además, la métrica de la secuencia D-pad del Skyworth mostró jank superior al objetivo.

## Integridad del código

- `git diff --check`: **APROBADA**.
- `scripts/validate_alerta_ec.py`: **APROBADA** (`VALIDACION ALERTA EC: OK`).
- `scripts/test_alerta_ec_phase6.py`: **FALLIDA PARCIALMENTE**, 38/40. Las dos comprobaciones fallidas exigen fondo blanco y borde negro de Pichincha, incompatibles con el requisito vigente de logo transparente sin marco; se clasifican como validadores obsoletos, no como error de compilación.
- JVM local `:app:testBasicDebugUnitTest`: **BLOQUEADA** por falta de Android SDK (`sdk.dir`/`ANDROID_HOME` no configurado).
- Lint/assemble local: **BLOQUEADOS** por la misma ausencia de SDK.
- Graphify fue actualizado después de los cambios; no se detectó error de sintaxis en los archivos modificados.

## GitHub Actions

- Workflow exclusivo: `alerta-ec-release-test.yml`.
- Ejecución: [49495870548](https://github.com/clicktvdigital/Alerta-EC/actions/runs/49495870548).
- Resultado: **APROBADA**; duración aproximada 10m31s.
- `assembleBasicRelease`, verificación de identidad/firma y carga de artefactos: **APROBADOS**.
- No se ejecutaron workflows de publicación ni se creó una Release pública.

## Archivos modificados en el commit

- `AndroidManifest.xml`: permiso requerido para el flujo oficial de instalación OTA ya existente.
- `TvDpadScroll.kt`, `FitTabletRecyclerView.kt`: desplazamiento inmediato en rutas D-pad.
- `MainActivity.kt`: evita abrir Lugares por un estado transitorio de lista vacía.
- `AbstractMainViewHolder.kt`: foco sin animación retardada de 120 ms.
- `HomeFragment.kt`: ubicación adaptativa, foco nativo y scroll D-pad inmediato.
- `RainNowViewHolder.kt`: mensaje de lluvia no contradictorio y actualización sin espera fija.
- `MapFragment.kt`: una capa WMS queda como `REQUESTED`, no falsamente `VISIBLE`, hasta disponer de datos.
- `SupportSection.kt`: escalas independientes y proporcionales para Pichincha, PayPhone y Binance.

## APK y verificación criptográfica

Todos los artefactos pasaron `sha256sum -c SHA256SUMS.txt`, `apksigner verify --verbose` y comprobación de manifest.

| Artefacto | ABI | SHA-256 APK | Resultado |
|---|---|---|---|
| `Alerta-EC-v0.1.33.apk` | universal: arm64-v8a, armeabi-v7a, x86, x86_64 | `222bcb904b139db6043ced9eeb6faddd7ecb05eb6f768090a85548fdb9dd6940` | **APROBADA** |
| `alertaec-phone-arm64-v8a.apk` | arm64-v8a | `f5d8f7cd8d62743d74be5e2d6730962c272e88eeba9575ab42c551b0ddb970e3` | **APROBADA** |
| `alertaec-phone-armeabi-v7a.apk` | armeabi-v7a | `998cf67224194d974358bfb584863bb7849d309d8ab2f2e1e38b56bd561aed3c` | **APROBADA** |

También se verificaron los artefactos TV ARMv7 del workflow. En todos: package `com.clicktvdigital.alertaec`, version `0.1.33`, code `135`, un firmante, APK v2 **presente**, APK v3 no presente.

Certificado observado:

`06badd26afa4dfe2653209d6d4e9431ef4cffbd535c9d55297aa24f8df7a125e`

DN: `CN=Ing. Richard Ontaneda, OU=Desarrollo de Software, O=CLICK TV DIGITAL, L=Quito, ST=Pichincha, C=EC`.

## Instalación controlada

| Dispositivo | Identidad/ABI | APK utilizada | Resultado |
|---|---|---|---|
| Skyworth `192.168.100.11:5555` | `SWTV-20SA`, `armeabi-v7a` | `alertaec-tvbox-hd-armeabi-v7a.apk` | `Success`; **APROBADA** |
| Samsung `192.168.100.166:5555` | `SM-G990U2`, `arm64-v8a` | `alertaec-phone-arm64-v8a.apk` | `Success`; **APROBADA** |

Después de instalar, ambos conservaron package, `versionCode 135`, `versionName 0.1.33` y el token de firma observado `29782d25`. No se ejecutó `pm clear` ni se desinstaló ninguna variante.

## Pruebas físicas

### Skyworth — `192.168.100.11:5555`

- Identidad y ABI: **APROBADA**.
- Home y ubicación: **PARCIALMENTE APROBADA**. UIAutomator confirmó `Atucucho, Quito ⊙`.
- Lluvia actual: **PARCIALMENTE APROBADA**. Se observó `No está lloviendo en este momento.` y probabilidad `0 %`; también se verificó el bloque horario.
- D-pad agrupado arriba/abajo/izquierda/derecha/OK/BACK: **EJECUTADO**. La secuencia terminó con foco UI en `Precipitaciones`, por lo que el foco no desapareció durante el recorrido observado.
- Pronóstico horario: **EJECUTADO PARCIALMENTE**; el árbol UI contiene `Pronóstico por horas`.
- Mapa, capas, pagos e icono: **PENDIENTES**; no se obtuvo evidencia visual válida de cada pantalla.
- Métrica tras reset de `gfxinfo`: 63 frames, 14 janky (22,22%), P50 7 ms, P95 150 ms, P99 150 ms, 3 missed vsync, PSS total 161497 kB, RSS 255180 kB. **NO APROBADA** como rendimiento fluido.
- Logcat: no mostró `AndroidRuntime` fatal; sí apareció un `ActivityTaskManager` de timeout de lanzamiento durante la sesión.
- Evidencia UI: `artifacts/phase-10-22-run-49495870548/skyworth/window.xml`, `after-dpad.xml`. Las capturas obtenidas por la sesión ADB no fueron PNG válidos; no se presentan como evidencia visual.
- Estado final: **BLOQUEADA** para completar capturas y pruebas restantes por `No route to host` al reconectar el dispositivo.

### Samsung — `192.168.100.166:5555`

- Identidad, ABI e instalación: **APROBADA**.
- La aplicación quedó asociada a `MainActivity`, pero el dispositivo permaneció en `NotificationShade`/keyguard (`isKeyguardShowing=true`, `mDreamingLockscreen=true`, estado `Dozing`).
- Introducción, Omitir, Home, ubicación, táctil, meteorología, pagos, icono, mapa, capas y OTA: **BLOQUEADAS** por pantalla bloqueada. No se introdujo PIN ni se intentó evadir la seguridad del dispositivo.
- Evidencia del estado bloqueado: `artifacts/phase-10-22-run-49495870548/samsung/window.xml` y `current.png`.

## OTA

**BLOQUEADA / NO APROBADA.** El manifiesto remoto auditado continúa anunciando `0.1.31` / `versionCode 133`, inferior a la instalada `0.1.33` / `135`, y no contiene `certificate_sha256` ni `min_version_code`. No se modificó el manifiesto, no se fabricó una versión remota y no se abrió una landing page para simular la actualización.

## Pendientes críticos

1. Repetir pruebas visuales y funcionales del Samsung con el dispositivo desbloqueado por su usuario autorizado.
2. Reconectar Skyworth y obtener capturas PNG válidas de Home, pagos, icono, mapa y capas.
3. Investigar el jank P95/P99 de la secuencia Skyworth y el timeout de lanzamiento.
4. Ejecutar JVM/Lint/assemble local cuando el Android SDK esté disponible o conservar la validación cloud como referencia.
5. Corregir o actualizar los dos checks obsoletos de Pichincha sin reintroducir fondo blanco ni borde negro.
6. Alinear el manifiesto OTA con una versión real y sus datos criptográficos antes de aprobar OTA.

## Dictamen

La APK candidata está **compilada, firmada, verificada e instalada** en ambos dispositivos. La fase **no está cerrada para publicación**: la validación física multidispositivo y OTA siguen incompletas, y el rendimiento D-pad medido en Skyworth no alcanza el objetivo establecido.

