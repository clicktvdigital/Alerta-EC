# ALERTA EC — Auditoría previa a OTA 0.1.38 (140)

**Fecha:** 2026-12-17 (America/Guayaquil)  
**Repositorio:** `clicktvdigital/Alerta-EC`  
**Rama auditada:** `testing`  
**HEAD auditado:** `2fd1d3e14a8ae5a2f16ffd852477c133aa442314`  
**Package:** `com.clicktvdigital.alertaec`

## Decisión ejecutiva

**NO-GO para publicar OTA 0.1.38 (140).** La compilación y las pruebas automáticas del HEAD auditado terminaron en verde, pero el APK firmado que produjo Android Automator sigue siendo **0.1.37 / versionCode 139**. Es el mismo nivel de versión que el usuario ya tiene instalado en Samsung y Android TV. No debe instalarse ni presentarse como actualización.

## Evidencia CI verificada

| Workflow | Run | Resultado |
|---|---:|---|
| Alerta EC - Verificación continua | `50187787658` | SUCCESS |
| ALERTA EC - Android Release Automator | `50187787562` | SUCCESS |

En Automator finalizaron correctamente:
- Pruebas JVM.
- Compilación del APK Release firmado.
- Verificación de package, versión y certificado.
- Ejecución del emulador Android con ADB nativo y UIAutomator.
- Carga de evidencias.

Artefactos disponibles (no expirados al momento de la auditoría):
- `alerta-ec-signed-apk-50187787562.zip` (APK universal).
- `alerta-ec-android-automator-50187787562` (evidencias).
- `alerta-ec-prueba-2fd1d3e14a8ae5a2f16ffd852477c133aa442314`.
- `alerta-ec-auditoria-2fd1d3e14a8ae5a2f16ffd852477c133aa442314`.
- `intro-review`.

El job verificó explícitamente package, versión y certificado antes de subir el APK. El archivo descargado del artefacto es `app-basic-universal-release.apk`. La configuración Gradle que produjo ese artefacto declara 0.1.37 / 139.

## Auditoría funcional del HEAD

### Iconos de notificación

**Implementado en código y cubierto por prueba unitaria.** `AlertaEcNotificationAppearance.icon()` asigna iconos monocromáticos específicos a lluvia, tormenta/ciclón, viento, inundación, deslizamiento, sismo, volcán, incendio y tsunami; los fenómenos restantes usan icono meteorológico general o marca. Los 17 fenómenos están comprobados en `AlertaEcNotificationAppearanceTest`.

**Pendiente:** inspección visual real de los iconos en la barra de estado del Samsung. La prueba unitaria verifica recursos asignados, no su legibilidad a tamaño real ni el comportamiento de cada fabricante.

### Pronóstico diario y horario

**Hallazgo confirmado en código:** Open-Meteo solicita `forecastDays = 16`. El adaptador diario usa `location.weather.dailyForecast.size` y el horario usa `location.weather.nextHourlyForecast.size`; no se encontró un límite fijo de 7/15 en esos adaptadores.

**Pendiente:** reproducir el reporte del usuario en Samsung y TV. Comprobar que el proveedor entrega 16 días reales, que el bloque diario y el horario aparecen en la pantalla principal, que las listas se desplazan y que no hay datos vacíos o duplicados. No cambiar el límite del proveedor sin esta comprobación.

### Datos meteorológicos adicionales

El modelo y los adaptadores ya contienen variables separadas para precipitación, sensación térmica, viento, UV, calidad del aire y otros indicadores. **Pendiente:** revisar qué variables están visibles y configuradas por defecto en las tarjetas principales de móvil y TV, y cuáles faltan según el plan funcional de Amaru. No confundir existencia del modelo con presentación completa en pantalla.

### Android TV / TV Box y teléfonos antiguos

La configuración de ABI declara `armeabi-v7a` y `arm64-v8a`, además de x86/x86_64 para pruebas. El workflow de descargas genera perfiles para móvil ARM64, móvil ARMv7, TV FHD ARMv7 y TV Box HD ARMv7, reutilizando los APK ABI correspondientes.

**Pendiente:** no se ha demostrado con este run la instalación y revisión visual de los cuatro perfiles en los equipos físicos. El emulador UIAutomator no sustituye pruebas en Samsung, Android TV y TV Box reales. La paridad de datos y funciones entre móvil y TV requiere pruebas de pantalla, navegación táctil y D-pad.

### Sonidos y voz meteorológica

Los perfiles de sonido por fenómeno, patrones de vibración y canales versionados ya existen en el código auditado. El cambio de iconos no modifica estos perfiles.

**Pendiente:** evaluación auditiva de los audios de aviso y voz, volumen, inteligibilidad, repetición, prioridad y comportamiento de canales en equipos reales. No declarar sonidos modernos aprobados solo por compilar.

## Bloqueadores de publicación

1. `app/build.gradle.kts` declara actualmente `versionName = "0.1.37"` y `versionCode = 139`.
2. La OTA solicitada es `0.1.38` / `140`. No incrementar la versión hasta cerrar la tanda funcional, pero hacerlo antes de compilar el candidato final.
3. `.github/workflows/alerta-ec-release.yml` valida que el tag coincida con `versionName` y que `versionCode` sea positivo; no exige que 0.1.38 corresponda a code 140. Añadir una comprobación explícita de coherencia de versión/código antes de habilitar la publicación.
4. El workflow de Release genera APK universal y splits; el workflow de descargas publica los cuatro perfiles y `version.json` tras un Release publicado. La ejecución Automator revisada no es la publicación de esos cuatro perfiles ni una OTA publicada.
5. El generador `scripts/build_download_site.py` crea `version.json` desde la versión, commit y versionCode recibidos y calcula SHA-256 de cada APK. Verificar que el commit, los cuatro APK y el manifiesto correspondan exactamente al candidato aprobado.
6. Faltan pruebas físicas en Samsung, Android TV y TV Box, incluida instalación OTA sobre la versión 139 sin borrar datos.

## Secuencia para continuar sin repetir trabajo

1. Mantener el trabajo en `testing`; no crear ramas nuevas ni compilar en Termux.
2. Reproducir y corregir presentación de bloques horarios/diarios en móvil y TV.
3. Completar y revisar variables meteorológicas, sonidos/voz y paridad funcional.
4. Ejecutar las pruebas de cada cambio en GitHub Actions y registrar evidencia por commit.
5. Cuando el alcance esté listo, cambiar Gradle a 0.1.38 / 140 y endurecer el validador del workflow de Release.
6. Compilar en GitHub Actions los perfiles firmados; comprobar package, versionName, versionCode, certificado y SHA-256.
7. Instalar por ADB con serial explícito en los equipos físicos y probar OTA conservando datos.
8. Solo entonces promover el mismo commit aprobado a `alerta-ec`, crear el tag `v0.1.38`, publicar Release y verificar GitHub Pages/`version.json`.

## Regla de entorno

Android SDK, Gradle, APK y pruebas JVM/Android se ejecutan en GitHub Actions/cloud. Termux + Fish se usa para Git, Graphify, JCodeMunch, validación ligera, ADB, logs y portapapeles. No ejecutar Gradle ni instalar SDK en el teléfono.

## Corrección de precisión sobre agentes

El workflow de verificación ejecuta nueve perfiles de auditoría determinista. Esto no equivale a nueve agentes LLM autónomos trabajando en paralelo. Registrar los agentes y skills efectivamente invocados en cada sesión; no afirmar ejecución de herramientas que no dejaron evidencia.
