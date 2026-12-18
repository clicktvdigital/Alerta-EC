---
name: replica-architect
description: Convierte hallazgos de benchmarking funcional en arquitectura nativa, modular y comprobable para ALERTA EC.
---
# Replica Architect

1. Leer bitácora, plan maestro, arquitectura y resultado de `replica-recon`.
2. Trazar cada capacidad a módulos, modelos, repositorios, proveedores y pantallas existentes.
3. Preferir reutilizar arquitectura y dependencias presentes antes de introducir nuevas.
4. Definir contratos, estados de carga/error/sin datos/offline, caché, actualización, permisos y observabilidad.
5. Separar observación, pronóstico, alerta oficial y reporte ciudadano en modelos y UI.
6. Evaluar impacto móvil ARM64/ARMv7, Android TV y TV Box ARMv7.
7. Entregar ADR breve, archivos afectados, riesgos, plan incremental y pruebas.
No modificar package, firma, secretos, versionCode ni arquitectura central sin aprobación explícita.