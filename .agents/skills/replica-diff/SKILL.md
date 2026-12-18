---
name: replica-diff
description: Compara funcionalidad, capturas y flujos entre ALERTA EC y patrones públicos de referencia para detectar brechas y regresiones.
---
# Replica Diff

- Comparar pantallas equivalentes bajo viewport, datos y estado conocidos.
- Registrar diferencias de jerarquía, componentes, navegación, estados y accesibilidad.
- Separar diferencia cosmética de diferencia funcional y de datos.
- Usar capturas propias y referencias públicas autorizadas; no copiar assets.
- Cuando existan imágenes locales, usar scripts de comparación versionados; conservar originales y parámetros.
- Reportar severidad, pasos para reproducir, evidencia, archivo/módulo probable y criterio de cierre.
- Cada diferencia cerrada requiere prueba de regresión.
