---
name: android-autonomous-auditor
description: Auditoría selectiva y preventiva de ALERTA EC en dispositivos Android reales y CI en la nube. Usar antes de instalar APK de prueba, aceptar actualizaciones o preparar una Release, y después de corregir fallos Android.
---

# Android Autonomous Auditor - ALERTA EC

## Objetivo

Auditar ALERTA EC antes de instalar una actualización o preparar una Release, detectando regresiones sin reconstruir ni modificar innecesariamente todo el proyecto. El trabajo se limita al cambio solicitado, sus dependencias directas y las funciones relacionadas que podrían verse afectadas.

Este skill es una guía de auditoría del repositorio. No instala APK, no publica Releases y no modifica código por iniciativa propia.

## Dispositivos físicos de referencia

Usar ADB y comprobar siempre la identidad real antes de ejecutar pruebas:

1. Samsung Galaxy SM-G990U2:
   - Android 16, API 36.
   - ABI arm64-v8a, armeabi-v7a y armeabi.
   - Resolución física observada: 1080x2340.
   - Es un dispositivo físico; no confundir el serial ADB `emulator-5554` con un emulador. Confirmar `ro.kernel.qemu=0`.

2. Android TV Skyworth SWTV-20SA:
   - Android 11, API 30.
   - ABI armeabi-v7a / armeabi.
   - Resolución física observada: 1920x1080.
   - Serial ADB observado: `192.168.100.11:5555`.

Los seriales pueden cambiar. Ejecutar `adb devices -l` y consultar fabricante, modelo, versión, SDK, ABI y resolución antes de cada sesión. No asumir que un dispositivo sigue conectado por haberlo estado en una auditoría anterior.

## Principios obligatorios

- No usar Codex ni Claude como requisito de ejecución de este auditor.
- No borrar, revertir, sobrescribir ni reorganizar cambios locales del usuario.
- No ejecutar `git reset`, `git clean`, `git checkout --` ni comandos destructivos.
- No modificar `applicationId`, firma de producción, keystores, secretos, iconos de marca ni versiones sin una solicitud explícita.
- No instalar, desinstalar ni reemplazar APK durante una auditoría de solo lectura.
- No ejecutar commits, push, tags ni Releases salvo autorización expresa.
- No declarar una prueba aprobada si no se ejecutó y no existe evidencia.
- No simular resultados de dispositivos no conectados.
- No tratar un APK Debug como una Release ni como actualización válida de producción.
- No confundir ausencia de errores en Logcat con aprobación funcional completa.
- No iniciar una compilación pesada local en Termux si existe un workflow de GitHub Actions adecuado.
- Mantener la auditoría enfocada: revisar el diff, los módulos afectados y las regresiones relacionadas, no todo el proyecto en cada cambio.

## Flujo de auditoría

### 1. Identificar el estado sin modificarlo

- Confirmar repositorio, rama y `git status --short`.
- Registrar los cambios preexistentes y no tocarlos.
- Revisar el diff de los archivos modificados.
- Identificar el objetivo del cambio y los componentes que dependen de él.
- Consultar `docs/ALERTA_EC_ESTADO.md`, `README.md` y `docs/CONTINUAR_AQUI.md` cuando la tarea implique estado, arquitectura o continuidad.
- No asumir que el contenido de una rama local coincide con GitHub; comprobar el commit y la rama usados por CI.

### 2. Definir el alcance y riesgo

Clasificar el cambio como:
- UI / navegación / accesibilidad.
- Android TV / D-pad / Leanback.
- Meteorología / fuentes / mapas / ubicación.
- Notificaciones / servicios / segundo plano.
- Memoria / rendimiento / batería.
- Seguridad / permisos / privacidad.
- Empaquetado / ABI / firma / distribución.

Preparar una matriz pequeña de archivos cambiados, dependencias directas, pruebas necesarias y dispositivos afectados. Ampliar el alcance solo cuando exista una relación técnica justificada.

### 3. Validación estática y pruebas en la nube

Priorizar el workflow de validación Android sin publicación cuando corresponda. Verificar en GitHub Actions:
- validadores del proyecto y pruebas de regresión existentes;
- pruebas JVM y unitarias Android;
- compilación Kotlin Release sin firmar ni publicar;
- Lint;
- compilación del APK Debug de validación;
- pruebas instrumentales en emulador solo cuando exista cobertura `androidTest`.

Registrar el identificador del workflow, commit, rama, resultado de cada job y enlaces a artefactos. Un workflow exitoso solo valida lo que realmente ejecutó. Si un paso se omite o no existe cobertura, indicarlo como pendiente.

No instalar herramientas pesadas en el Samsung o Android TV para sustituir CI. Appium, Maestro o UIAutomator no deben añadirse como dependencias obligatorias sin demostrar que son necesarios y compatibles con el entorno.

### 4. Pruebas en los dispositivos físicos

Usar los scripts existentes del repositorio cuando sean adecuados:
- `scripts/android-device-audit.fish`
- `scripts/alerta_ec_adb.fish` y `scripts/alerta_ec_adb.sh`
- `scripts/alerta_ec_tv_navigation.fish` y `scripts/alerta_ec_tv_navigation.sh`
- `scripts/alerta_ec_controlled_lab.py`

Antes de ejecutar, inspeccionar argumentos y efectos del script. Preferir diagnóstico de solo lectura. Las pruebas de navegación que envían teclas deben estar acotadas y realizarse con ALERTA EC abierta. No ejecutar una prueba de navegación de TV en el Samsung ni asumir que un teléfono valida el comportamiento D-pad de Android TV.

Samsung:
- inicio y navegación táctil;
- rotación y cambios de ciclo de vida si el cambio los afecta;
- permisos, ubicación y notificaciones según el alcance;
- memoria PSS, fluidez, errores y ANR;
- accesibilidad, escala de texto y TalkBack cuando corresponda.

Skyworth Android TV:
- inicio y estabilidad en Android 11 / API 30 / ARMv7;
- navegación completa con D-pad, foco visible y retorno;
- resolución 1920x1080 y legibilidad a distancia;
- memoria disponible, PSS, presión de memoria y cierres;
- mapas, ubicación, red y notificaciones si el cambio los afecta;
- comportamiento al volver desde segundo plano.

Capturar Logcat, memoria, pantalla y resultados con fecha y serial. Los datos de memoria de `/proc/meminfo` pueden contener valores anómalos del firmware; contrastarlos con `dumpsys meminfo`, `free` y PSS. No interpretar un valor imposible como memoria real.

### 4.1 Anomalías de memoria del firmware Android TV

En el Skyworth SWTV-20SA con Android 11 se observó un caso donde `MemAvailable` y `KReclaimable` de `/proc/meminfo` reportaron cifras de miles de millones de kB, imposibles frente a `MemTotal` de aproximadamente 1.7 GB. No interpretar esos contadores como memoria real ni atribuirlos a una fuga de ALERTA EC.

Para este caso:
- Contrastar `/proc/meminfo` con `free`, `dumpsys meminfo` y el PSS del proceso `com.clicktvdigital.alertaec`.
- Marcar como anomalía de contador del kernel/firmware cualquier `MemAvailable` superior a dos veces `MemTotal` o `KReclaimable` superior a `MemTotal`.
- Mantener los valores originales en los artefactos de auditoría y guardar el resultado de la comprobación en `memory-sanity.txt`.
- No cambiar parámetros del kernel, no modificar el firmware y no intentar “limpiar RAM” como solución.
- Determinar si existe presión real de memoria con `free`, PSS, procesos del sistema, swap, LMK/OOM y estabilidad observable.
- La corrección del auditor consiste en detectar y etiquetar el contador inválido. La corrección del firmware solo puede realizarse mediante una actualización oficial del fabricante, si existe.

En la evidencia recibida, ALERTA EC consumía alrededor de 43 MB PSS en el TV; el dispositivo completo mostraba presión de memoria. Estos datos por sí solos no demuestran una fuga de ALERTA EC.

### 5. Regresión selectiva

Además de probar la función modificada, revisar solo las rutas que comparten estado, API, navegación, recursos o ciclo de vida con ella. Comprobar que:
- las funciones no relacionadas conservan su comportamiento;
- la configuración del usuario se mantiene;
- no se duplican notificaciones ni eventos;
- no se muestran pronósticos como observaciones o alertas oficiales;
- no se introducen permisos innecesarios;
- el comportamiento en Android 11 y ARMv7 no se rompe por APIs recientes;
- las variantes y perfiles APK requeridos se conservan.

Si no se puede comprobar una ruta relacionada, dejarla expresamente como pendiente.

### 6. Puerta antes de instalar o publicar

Emitir uno de estos estados:

- **BLOQUEADA:** error crítico, fallo de compilación, fallo de pruebas relevante, firma/paquete incorrectos o riesgo de pérdida de datos.
- **APROBADA CON PENDIENTES:** las validaciones ejecutadas pasan, pero faltan pruebas funcionales o cobertura en algún dispositivo.
- **APROBADA PARA INSTALACIÓN DE PRUEBA:** CI satisfactoria y pruebas requeridas para el alcance completadas. No significa Release aprobada.
- **APROBADA PARA RELEASE:** además de lo anterior, versión, `applicationId`, ABI, firma de producción y actualización sobre la versión pública anterior están verificadas; Samsung y Android TV han superado las pruebas aplicables.

Nunca instalar una actualización pública si no se ha comprobado que conserva el paquete y la firma de producción. No desinstalar la versión anterior para forzar una actualización. Si la firma no coincide, detener el proceso.

## Uso coordinado de skills y agentes

Seleccionar únicamente los skills que correspondan al cambio y a sus riesgos; no invocar los 428 skills en cada revisión. Para tareas de memoria/rendimiento usar `android-profiler`; para bloqueos o ANR usar `anr-audit-and-fix`; para navegación TV usar `android-cli` y los scripts ADB existentes; para seguridad de workflows usar `agentic-actions-auditor`. Los roles de AGENTS.md deben recibir tareas disjuntas, con archivos y preguntas concretas. Ningún agente debe editar el mismo archivo que otro.

Los archivos SKILL.md son instrucciones para agentes compatibles, no procesos autónomos ni servicios que GitHub Actions ejecute por sí solos. No afirmar que un agente cloud trabajó si no existe una ejecución verificable en la plataforma que lo hospeda. GitHub Actions puede ejecutar validadores y pruebas deterministas; una integración de agentes de IA requiere un runner y credenciales explícitas, con permisos mínimos y sin exponer secretos a contenido no confiable.

## Informe obligatorio

Entregar un resumen claro con:
1. Rama y commit auditados.
2. Alcance y archivos revisados.
3. Pruebas ejecutadas y resultados reales.
4. Estado de Samsung y Android TV por separado.
5. Errores encontrados con evidencia y nivel de gravedad.
6. Funciones relacionadas que podrían verse afectadas.
7. Correcciones recomendadas, sin aplicarlas salvo autorización.
8. Pendientes y limitaciones.
9. Decisión final de la puerta: BLOQUEADA, APROBADA CON PENDIENTES, APROBADA PARA INSTALACIÓN DE PRUEBA o APROBADA PARA RELEASE.

## Criterio de finalización

IMPLEMENTADO -> VALIDADO EN CI -> PROBADO EN DISPOSITIVOS APLICABLES -> DOCUMENTADO -> AUTORIZADO PARA INSTALACIÓN / RELEASE.

La auditoría no sustituye las pruebas reales ni la aprobación del responsable del proyecto.
