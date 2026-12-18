---
name: replica-recon
description: Investiga de forma ordenada las funciones, pantallas y flujos públicos de aplicaciones de referencia para detectar oportunidades de mejora en ALERTA EC.
---
# Replica Recon

## Objetivo
Crear un inventario verificable de una aplicación de referencia, empezando por Amaru.

## Procedimiento
1. Leer docs/CONTINUAR_AQUI.md, docs/replica/recon-amaruapp.md y docs/replica/REPLICA_SKILLS.md.
2. Revisar únicamente pantallas, documentación, tiendas y comportamiento accesible públicamente y de forma autorizada.
3. Registrar pantallas, navegación, acciones, datos, permisos, estados de carga, vacío, error, offline y recuperación.
4. Para cada hallazgo anotar fuente, fecha, evidencia, incertidumbre y cobertura.
5. Actualizar docs/replica/features.csv y docs/replica/recon-map.md.
6. No inferir que una función no existe solo porque no fue observada.

## Entregable
Matriz con ID, pantalla, objetivo, acción, entrada/salida, estados, accesibilidad, dependencia, evidencia, brecha en ALERTA EC, prioridad y criterio de aceptación.

## Límites
No copiar código, marca, textos extensos, iconos, activos, datos privados, APIs privadas ni diseño pixel a pixel. Adaptar ideas funcionales con identidad propia.