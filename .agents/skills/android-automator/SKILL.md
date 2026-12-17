---
name: android-automator
description: Automatiza comprobaciones reproducibles de Android TV y móviles usando ADB y UIAutomator nativo del sistema.
---

# Android Automator — ALERTA EC

## Propósito
Realizar pruebas repetibles en dispositivos Android TV y teléfonos con ADB, sin depender de Appium o Maestro. Usar el UIAutomator integrado en Android para capturar jerarquía de pantalla y ADB para screenshots, navegación y logs.

## Reglas de seguridad
- Nunca instalar, desinstalar, actualizar, borrar datos, reiniciar ni cambiar ajustes de un dispositivo sin autorización expresa del usuario para esa ejecución.
- Nunca usar `adb` sin `-s DEVICE_ID` cuando hay más de un dispositivo.
- No elegir automáticamente `emulator-5554`.
- Antes de cualquier prueba, registrar modelo, versión Android, ABI, resolución y estado del dispositivo.
- Las pruebas iniciales son de solo lectura: `adb devices -l`, `getprop`, `wm size`, `wm density`, `dumpsys package`, `uiautomator dump`, `screencap` y `logcat -d`.
- No enviar datos personales ni secretos a informes. Redactar tokens, direcciones y claves.

## Preflight
1. Confirmar `command -q adb`.
2. Ejecutar `adb devices -l` y exigir que el usuario seleccione un identificador concreto si hay más de uno.
3. Comprobar `adb -s DEVICE_ID get-state`.
4. Registrar `ro.product.model`, `ro.build.version.release`, `ro.product.cpu.abi`, tamaño y densidad.
5. Crear carpeta de evidencia con fecha y dispositivo.

## Captura de pantalla y jerarquía (Fish)
```fish
set device "DEVICE_ID"
set out "build/android-automator/$device"
mkdir -p "$out"
adb -s "$device" shell uiautomator dump /sdcard/window.xml
adb -s "$device" pull /sdcard/window.xml "$out/window.xml"
adb -s "$device" shell screencap -p /sdcard/screen.png
adb -s "$device" pull /sdcard/screen.png "$out/screen.png"
adb -s "$device" logcat -d -t 4000 > "$out/logcat.txt"
```

## Pruebas
- TV: revisar jerarquía de foco, elemento seleccionado, scroll y accesibilidad. Las acciones de D-pad/Back solo se envían en una sesión de prueba autorizada.
- Móvil: revisar targets táctiles, rotación, widgets, notificaciones y navegación. No tocar botones que generen compras, llamadas, envíos o cambios de cuenta.
- Después de cada escenario: guardar screenshot, jerarquía, logcat, pasos exactos y resultado.
- Separar PASS, FAIL, BLOCKED y NOT RUN. No inferir PASS por ausencia de errores.

## Informe
Incluir dispositivo, build instalada, escenario, pasos, evidencia, resultado y defecto reproducible. No instalar APK ni modificar el estado del dispositivo por iniciativa propia.
