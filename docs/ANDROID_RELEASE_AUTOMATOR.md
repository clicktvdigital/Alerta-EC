# 🤖 ALERTA EC — Android Release Automator

## 1. Propósito
Puerta de calidad cloud para comprobar una compilación Debug antes de preparar una Release. Se ejecuta en GitHub Actions, no en Termux ni en el teléfono.

## 2. Herramientas
- GitHub Actions y Android Emulator.
- Appium + UiAutomator2 para inspección y navegación.
- Maestro para recorridos de interfaz.
- Android Automator ADB para pruebas en equipos físicos autorizados.

## 3. Evidencias
El workflow conserva por 14 días modelo/API/ABI/resolución, versión instalada, jerarquía UI, capturas, logs, memoria y resultados.

## 4. Alcance y límites
El runner inicial usa un emulador móvil x86_64. No certifica físicamente Samsung ARM64, Android TV 1080p ni TV Box ARMv7 720p. Cada perfil requiere pruebas específicas; la ausencia de dispositivo se registra como BLOCKED, no como PASS.

## 5. Puerta de Release
El workflow de Release estable depende del Android Automator. Si las pruebas obligatorias fallan, la compilación/publicación no continúa. El Automator no crea tags, no publica y no instala APK en dispositivos físicos.

## 6. Coste
Appium y Maestro son herramientas open-source. GitHub Actions aplica sus límites y cuotas; no se requiere Copilot, Gemini, Claude ni una API de IA de pago.
