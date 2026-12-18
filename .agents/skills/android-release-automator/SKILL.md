---
name: android-release-automator
description: Ejecuta la puerta de calidad de ALERTA EC antes de APK de prueba o Release, coordinando CI cloud, Appium, Maestro y validación física ADB.
---

# 🤖 Android Release Automator — ALERTA EC

## 🎯 Objetivo
Ser la puerta de calidad común para teléfono, Android TV y TV Box. Toda preparación de APK de prueba o Release debe consultar esta skill y producir evidencias verificables.

## 🧰 Herramientas
- GitHub Actions: runners cloud para análisis y pruebas reproducibles.
- Android Emulator: smoke tests automatizados en Android API 34.
- ADB + UIAutomator nativo del sistema: instalación temporal, apertura, jerarquía de interfaz, capturas, memoria y Logcat.
- No instalar Appium, Maestro, Node ni drivers adicionales en el runner para el smoke test básico; solo incorporarlos si existe una prueba funcional concreta que los requiera y se justifica su coste.
- Android Automator: ADB/UIAutomator en dispositivos físicos autorizados.
- Graphify y JCodeMunch: contexto de arquitectura y símbolos; solo declarar uso cuando estén instalados y ejecutados.

## 🔁 Secuencia obligatoria
1. Leer `AGENTS.md`, `CONTINUAR_AQUI.md`, `COORDINACION_MULTIAGENTE.md` y la skill `alerta-ec-multiagent`.
2. Confirmar rama de trabajo `testing` o rama estable `alerta-ec`, estado Git y cambios locales. Las correcciones se integran en `testing`; `alerta-ec` solo recibe promociones aprobadas. No crear ramas nuevas para skills, automatizadores o agentes.
3. Consultar Graphify y JCodeMunch antes de explorar fuentes; comprobar disponibilidad real de ambos.
4. Ejecutar los siete perfiles deterministas con `fish scripts/alerta-ec-multiagent.fish`. No requiere Codex, Claude ni credenciales LLM. Cada perfil carga su definición y los skills disponibles; registrar ausencias y no simular agentes LLM.
5. Ejecutar pruebas unitarias, validadores, lint disponible y compilación Debug.
6. Ejecutar `.github/workflows/android-automator.yml` en GitHub Actions. Debe generar evidencias ADB/UIAutomator nativo, captura, memoria y Logcat.
7. Para hardware físico, usar `.agents/skills/android-automator/SKILL.md` con identificador ADB elegido explícitamente por el usuario.
8. Clasificar cada comprobación como PASS, FAIL, BLOCKED o NOT RUN. Adjuntar evidencia y pasos reproducibles.
9. Corregir por prioridad, sin que dos agentes editen el mismo archivo. Repetir las pruebas afectadas y la regresión.
10. Solo permitir Release cuando todos los controles obligatorios estén aprobados y el usuario autorice la publicación.

## 📱 Matriz de dispositivos
- Teléfono moderno: arm64-v8a, interfaz táctil, widgets, notificaciones, rotación, memoria y ANR.
- Teléfono antiguo: armeabi-v7a cuando el dispositivo y Android mínimo lo permitan; memoria limitada, arranque, rendimiento y compatibilidad.
- Android TV 1080p: foco, D-pad, navegación, banner, legibilidad a distancia y estabilidad.
- TV Box ARMv7 720p: resolución, memoria, ABI, navegación con mando y rendimiento limitado.

## 🔒 Seguridad
- El runner cloud instala únicamente el APK Debug en su emulador temporal. No instala herramientas de automatización dentro del Samsung o Android TV.
- Nunca instalar, actualizar, borrar datos ni cambiar ajustes de dispositivos físicos sin autorización expresa.
- Nunca elegir automáticamente `emulator-5554` si existen varios dispositivos.
- No cambiar package, certificado, keystore, secretos, versionCode ni versionName como parte de una auditoría.
- No publicar Releases ni crear tags automáticamente.
- No declarar validado un equipo físico por haber pasado un emulador.
- No declarar PASS sin evidencia; registrar BLOCKED si falta dispositivo, runner o herramienta.

## 📦 Evidencias
Guardar como artefactos de GitHub Actions: modelo/API/ABI, versión instalada, jerarquía UI, capturas, logs, memoria, resultados Appium/Maestro y resumen PASS/FAIL/BLOCKED/NOT RUN.
