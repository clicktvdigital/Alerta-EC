---
name: android-release-automator
description: Prepara y ejecuta auditorías automatizadas de ALERTA EC antes de generar APK de prueba o Release, usando Appium UiAutomator2, Maestro, GitHub Actions y la skill Android Automator física.
---

# ALERTA EC Android Release Automator

## Objetivo
Actuar como puerta de calidad previa a cualquier APK de prueba o Release. Ejecuta análisis estático y pruebas de interfaz en runners cloud. Mantiene Android Automator ADB como respaldo para hardware físico.

## Herramientas
- Appium + UiAutomator2: automatización black-box Android. Compatible con emuladores y dispositivos físicos; UiAutomator2 declara soporte para Android TV.
- Maestro: recorridos de UI de alto nivel sin agregar dependencias de test al APK.
- GitHub Actions + Android Emulator: ejecuta la batería cloud sin usar Termux, Gradle ni Android SDK en el teléfono.
- Android Lint, pruebas JVM y validadores del repositorio.
- Graphify y JCodeMunch: consultar solo si están instalados/configurados en el runner; nunca afirmar que se ejecutaron si no existen.

## Ejecución
1. Leer `AGENTS.md`, `COORDINACION_MULTIAGENTE.md`, `.agents/skills/alerta-ec-multiagent/SKILL.md` y esta skill.
2. Revisar estado Git, versión, applicationId, ABI, manifest, permisos, componentes exportados y workflows.
3. Ejecutar `.github/workflows/android-automator.yml` mediante workflow_dispatch para diagnóstico manual, o como workflow reutilizable antes de una Release.
4. El workflow compila solo el APK Basic Debug en runner cloud, lo instala en un emulador Android API 34 y ejecuta:
   - arranque real de la aplicación mediante Appium;
   - lectura de jerarquía UI y captura de pantalla;
   - navegación D-pad básica (arriba/abajo) como smoke test;
   - flujo Maestro de apertura y captura;
   - recolección de versión, ABI, memoria y logs.
5. Guardar screenshots, page source, logs y resultados como artefactos de GitHub Actions.
6. Ejecutar análisis y pruebas existentes (unit tests, lint y validadores) antes de autorizar publicación.
7. En un ciclo Release, el job de automatización debe ser dependencia obligatoria de `build-release`. Si falla, no se construye ni publica la Release.
8. Entregar PASS/FAIL/BLOCKED/NOT RUN por escenario, con enlaces a artefactos.

## Límites y seguridad
- Todo Gradle, SDK, Appium y Maestro corre en GitHub Actions; nunca en Samsung, Android TV, TV Box ni Termux.
- El workflow cloud usa un emulador móvil estándar. No equivale a validar físicamente Samsung, Android TV, TV Box ARMv7 ni rendimiento térmico real.
- Appium UiAutomator2 soporta Android TV, pero el soporte físico requiere dispositivo ADB autorizado.
- Las pruebas no borran datos de dispositivos físicos, no actualizan ni instalan APK en equipos personales y no cambian permisos o ajustes.
- No elegir automáticamente `emulator-5554` en ADB local. Exigir ID concreto.
- No publicar, firmar, crear tags, cambiar versionCode/versionName, package, keystore o secretos desde este workflow.
- No declarar una Release apta si hay pruebas bloqueadas que sean obligatorias para el hardware objetivo. Marcar explícitamente el alcance cubierto.
- Mantener los APK de prueba como artefactos temporales; no convertirlos en Release.
