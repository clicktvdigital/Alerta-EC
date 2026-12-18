---
name: replica-build
description: Integra módulos implementados a partir de requisitos de benchmarking y asegura compilaciones reproducibles.
---
# Replica Build

- Leer criterios de aceptación, plan de arquitectura y cambios aprobados.
- Integrar de forma secuencial; un único integrador modifica cada archivo.
- Ejecutar format/static checks, unit tests y build cloud tras cada bloque.
- Preservar package, certificado, keystore, versionCode y compatibilidad ABI.
- No compilar Android en Termux; usar GitHub Actions.
- Adjuntar commit, workflow, artefactos y logs; no publicar automáticamente.
