---
name: replica-test
description: Convierte el benchmark funcional en pruebas de aceptación, integración, regresión y compatibilidad de dispositivos.
---
# Replica Test

1. Derivar pruebas de cada requisito en features.csv y recon-map.md.
2. Cubrir éxito, error, carga, sin datos, dato antiguo, offline, permisos denegados y recuperación.
3. Mapas: capas, leyendas, fechas, zoom, GPS y respuestas WMS inválidas.
4. Reportes: adjuntos, permisos, privacidad, RLS, abuso, moderación y reintentos.
5. SOS: apertura ACTION_DIAL con confirmación y comportamiento informativo en TV.
6. Ejecutar unitarias, integración, UI y Automator cuando esté disponible.
7. Separar evidencia de emulador, Samsung físico, Android TV y TV Box ARMv7.
8. Caso omitido = BLOCKED, nunca PASS.