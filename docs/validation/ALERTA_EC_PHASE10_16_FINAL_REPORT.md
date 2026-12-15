# ALERTA EC — Fase 10.16: informe final de integración y validación

Fecha: 2026-12-15  
Rama: `validation/phase-10-4`  
Commits: `c0a6be001`, `7478227bf`  
Versión candidata: `0.1.33` / `versionCode 135`  
Package: `com.clicktvdigital.alertaec`

## Resumen

La candidata Basic Release fue compilada y verificada en GitHub Actions mediante exclusivamente `alerta-ec-release-test.yml`. La ejecución aprobada fue `49482528032`. El APK y los splits fueron descargados, verificados e instalados con `adb install -r` en Skyworth y Samsung, sin desinstalar, limpiar datos ni cambiar permisos.

La validación visual confirmó la pantalla principal, la sensación térmica, el flujo Acerca de, la comprobación OTA sin actualización disponible y los logotipos de pagos. La descarga OTA completa, reanudación, verificación de una versión superior e instalación confirmada no pueden declararse aprobadas porque el manifiesto oficial no ofrece una versión superior a `0.1.33` y no se publicó ninguna Release de prueba.

## Auditoría y correcciones de compilación

El primer workflow de esta fase, `49481616975`, falló en `:app:compileBasicReleaseKotlin`. El log identificó exactamente:

1. `AppUpdateInstaller.kt:70`: `File.outputStream(append = ...)` no existe.
2. `AboutScreen.kt:487`: sintaxis inválida `let { } else { }`.
3. `SupportSection.kt:349`: import faltante para `sp`.

Correcciones aplicadas en `7478227bf`:

- Uso de `FileOutputStream(partial, append)`.
- Reemplazo por una expresión `if/else` válida en la acción de OTA.
- Añadido `androidx.compose.ui.unit.sp`.

El segundo workflow compiló correctamente después de estas correcciones.

## Integración revisada

- `AppUpdateInstaller`: descarga HTTPS restringida, reanudación `.part`, espacio libre, bytes, SHA-256, package, versionCode superior, certificado y ABI.
- `AppUpdateDownloadWorker`: WorkManager/Hilt, red conectada, progreso, reintento de I/O, cancelación y trabajo único persistente.
- `AboutViewModel`: consulta, encolado, observación persistente y cancelación del trabajo OTA.
- `AboutScreen`: estados Descargar, progreso, Cancelar, APK verificada e Instalar actualización.
- `AppUpdateNotifier`: abre `AboutActivity`, no la landing page.
- Manifest: `FileProvider` existente y configuración de WorkManager/Hilt conservadas.
- `applicationId`, firma, secretos, keystore y workflows de publicación: sin cambios.

## Git y workflow

| Comprobación | Resultado |
| --- | --- |
| Rama | APROBADA: `validation/phase-10-4` |
| Commit de integración | APROBADO: `c0a6be001` |
| Commit de errores de compilación | APROBADO: `7478227bf` |
| `git diff --check` | APROBADA |
| Workflows de publicación ejecutados | NO |
| Release publicada | NO |
| APKs históricos grandes | Conservados localmente, excluidos del commit por límite de 100 MB de GitHub |

## GitHub Actions

Workflow ejecutado: `alerta-ec-release-test.yml`  
Run aprobada: `49482528032`  
URL: https://github.com/clicktvdigital/Alerta-EC/actions/runs/49482528032

Resultados cloud:

- Validación Gradle/package/version: APROBADA.
- Preparación Android SDK: APROBADA.
- `:app:assembleBasicRelease`: APROBADA.
- Firma y certificado: APROBADA.
- Package y versión del APK: APROBADA.
- Splits ARM64/ARMv7: APROBADA.
- Artefacto sin publicar: APROBADO y descargado localmente.

## Verificación criptográfica y de identidad

Certificado de producción esperado y obtenido:

`06badd26afa4dfe2653209d6d4e9431ef4cffbd535c9d55297aa24f8df7a125e`

Los SHA-256 declarados en `SHA256SUMS.txt` y en el archivo individual fueron comprobados con `sha256sum -c`: APROBADO.

Todos los APK comprobados reportaron:

- Package: `com.clicktvdigital.alertaec`.
- versionCode: `135`.
- versionName: `0.1.33`.
- Firma APK v2 válida.

ABI comprobadas:

- Universal: `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`.
- Samsung: `alertaec-phone-arm64-v8a.apk`.
- Skyworth: `alertaec-tv-fhd-armeabi-v7a.apk`.
- TV Box adicional: `alertaec-tvbox-hd-armeabi-v7a.apk`.

## Instalación controlada

### Skyworth — `192.168.100.11:5555`

- Modelo: `SWTV-20SA`.
- ABI: `armeabi-v7a,armeabi`.
- APK utilizada: `alertaec-tv-fhd-armeabi-v7a.apk`.
- Comando: `adb -s 192.168.100.11:5555 install -r ...`.
- Resultado: APROBADO, `Success`.
- Postinstalación: package correcto, `0.1.33`, `135`, token de firma `29782d25`.

### Samsung — `192.168.100.166:5555`

- Modelo: `SM-G990U2`.
- ABI: `arm64-v8a,armeabi-v7a,armeabi`.
- APK utilizada: `alertaec-phone-arm64-v8a.apk`.
- Comando: `adb -s 192.168.100.166:5555 install -r ...`.
- Resultado: APROBADO, `Success`.
- Postinstalación: package correcto, `0.1.33`, `135`, token de firma `29782d25`.

`emulator-5554` estuvo conectado, pero fue excluido de todas las pruebas.

## Evidencia visual

Capturas guardadas localmente en `artifacts/phase-10-16-evidence/`:

| Evidencia | Skyworth | Samsung |
| --- | --- | --- |
| Inicio posterior a instalación | `skyworth/home-after-install.png` | `samsung/home-after-install.png` |
| Configuración/About | `skyworth/about-screen.png` | `samsung/about-screen.png` |
| Comprobación OTA | `skyworth/update-check.png` | `samsung/update-check.png` |
| Pagos | `skyworth/payment-logos-top.png` | `samsung/payment-logos-top.png` |
| Pagos/Binance | `skyworth/payment-logos.png` | `samsung/payment-logos.png` |
| Meteorología | `skyworth/weather-menu-open.png` | `samsung/weather-main.png` |

Observaciones visuales ejecutadas:

- Sensación térmica visible en la pantalla meteorológica: APROBADA en ambos dispositivos.
- Pichincha sin Box blanco adicional forzado: APROBADA visualmente en la captura Skyworth.
- PayPhone visible y proporcional: APROBADA visualmente en ambas capturas.
- Binance visible y ampliado: APROBADA visualmente en ambas capturas.
- Pantalla About y versión `Release 0.1.33`: APROBADA en ambos dispositivos.
- D-pad/overflow en Skyworth: PARCIALMENTE APROBADA; el overflow general respondió y el contenido meteorológico permaneció visible, pero no se recorrieron todas las variables del selector en esta sesión.
- Navegación táctil Samsung: PARCIALMENTE APROBADA; se recorrieron Configuración, About y pagos, pero no se completó toda la matriz meteorológica.

## OTA ejecutado

| Caso | Resultado |
| --- | --- |
| Entrar a Configuración > About | APROBADO en Skyworth y Samsung |
| Ver versión instalada | APROBADO: Release 0.1.33 |
| Buscar actualización | APROBADO: acción interna visible y ejecutada |
| Landing page abierta durante el flujo | NO OBSERVADA |
| Sin actualización disponible | APROBADO; no se mostró instalador externo |
| Actualización disponible | PENDIENTE; no hay versionCode superior oficial |
| Descarga WorkManager | PENDIENTE; requiere activo superior real |
| Progreso/cancelación/reanudación | PENDIENTE; no se debe simular publicando un APK |
| SHA/firma/package/versionCode/ABI OTA | Lógica compilada y revisada; ejecución con APK superior PENDIENTE |
| PackageInstaller confirmado/cancelado | PENDIENTE; no se llegó a un APK superior |
| Versión posterior a instalar | PENDIENTE |

## Estabilidad

- `FATAL EXCEPTION` en los últimos 400 mensajes revisados: no observado.
- `ANR in`: no observado.
- Skyworth memoria: `TOTAL PSS 177090 KB`, `TOTAL RSS 261700 KB`.
- Samsung memoria: `TOTAL PSS 125426 KB`, `TOTAL RSS 181976 KB`.
- Conservación de datos: no se ejecutó `pm clear`, no se desinstaló y la instalación fue `-r`; no se realizó una comparación completa de cada preferencia/base de datos.

## Pruebas pendientes

1. Completar navegación de todas las variables meteorológicas horizontales y verticales.
2. Completar pruebas de mapas, capas, reportes, notificaciones, TTS, widgets y OTA en ambos equipos.
3. Probar actualización superior real mediante un manifiesto oficial de una futura Release sin publicarla durante esta fase.
4. Confirmar descarga, cancelación, reanudación, firma y PackageInstaller hasta instalación confirmada.
5. Comparar Logcat antes/después de una sesión larga y revisar ANR con mayor cobertura.

## Recomendación

La candidata está compilada, firmada, instalada y parcialmente validada. No recomiendo publicar todavía: la OTA completa y la matriz funcional/meteorológica no están totalmente ejecutadas. Mantener la Release sin publicar hasta disponer de una versión superior oficial y completar las pruebas pendientes.
