---
name: replica-recon
description: Realiza ingeniería inversa funcional de aplicaciones de referencia mediante observación de interfaces y flujos públicos, sin copiar código ni activos protegidos.
---
# Replica Recon

## Objetivo
Construir un inventario verificable de la aplicación de referencia y de sus flujos.

## Procedimiento
1. Leer `docs/CONTINUAR_AQUI.md`, `docs/replica/recon-amaruapp.md` y el plan maestro.
2. Inspeccionar únicamente interfaces públicas, documentación y comportamiento accesible. No eludir autenticación, paywalls, APIs privadas ni controles.
3. Registrar cada pantalla, componente, acción, navegación, estados vacíos/error/carga/offline, permisos, entradas y salidas.
4. Para cada función, anotar evidencia, fuente, fecha de observación, incertidumbre y cobertura geográfica.
5. Crear/actualizar `docs/replica/features.csv` y `docs/replica/recon-map.md`.
6. Comparar con ALERTA EC y clasificar brechas P0-P3, sin asumir que lo no observado no existe.

## Entregable
Matriz con ID, pantalla, objetivo, acción, datos, estados, accesibilidad, dependencia, evidencia, brecha ALERTA EC, prioridad y criterio de aceptación.

## Límites
No copiar código, textos extensos, iconos, marca, diseño pixel a pixel ni datos privados. Adaptar patrones con identidad propia.