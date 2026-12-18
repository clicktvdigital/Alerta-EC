---
name: replica-test
description: Convierte el reconocimiento funcional en pruebas de aceptación, integración, regresión y matriz de dispositivos para ALERTA EC.
---
# Replica Test

1. Derivar pruebas de cada requisito de recon-map/features.csv.
2. Cubrir camino feliz, error, carga, sin datos, datos antiguos, offline, permisos denegados y recuperación.
3. Para mapas probar capas, leyendas, fechas, zoom, ubicación y respuestas WMS inválidas.
4. Para reportes probar adjuntos, permisos, privacidad, RLS, abuso, moderación y reintentos.
5. Para SOS probar apertura del marcador con confirmación y comportamiento sin telefonía en TV.
6. Ejecutar unit/integration/UI tests y Android Automator donde esté disponible.
7. Separar evidencia de emulador, Samsung físico, Android TV y TV Box ARMv7.
8. No declarar PASS si el caso fue omitido; usar BLOCKED con causa.
