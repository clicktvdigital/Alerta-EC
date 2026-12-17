# ALERTA EC Android Release Automator

## Qué valida
El workflow `.github/workflows/android-automator.yml` construye Basic Debug en GitHub Actions, inicia un emulador Android API 34, instala únicamente el APK debug en ese emulador y ejecuta Appium UiAutomator2 y Maestro.

## Evidencia
Se publica como artefacto de Actions durante 14 días:
- modelo/API/ABI/resolución del emulador;
- versión instalada;
- jerarquía UI y capturas Appium;
- navegación D-pad básica;
- resultado Maestro;
- memoria y logcat.

## Alcance
Es una prueba cloud de humo sobre emulador móvil x86_64. No certifica físicamente Samsung ARM64, Android TV 1080p ni TV Box ARMv7 720p. Para esos equipos se utiliza la skill `.agents/skills/android-automator/SKILL.md` con ADB autorizado y seleccionado explícitamente.

## Release gate
La Release estable debe depender de este workflow reutilizable. Si el Automator falla, el job de compilación/publicación estable no continúa. El workflow no crea releases, tags ni instala APK en dispositivos personales.
