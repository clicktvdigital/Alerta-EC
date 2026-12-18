---
name: replica-build
description: Integra mejoras derivadas del benchmark con cambios controlados y compilaciones reproducibles.
---
# Replica Build

- Leer criterios de aceptación, plan de arquitectura y cambios aprobados.
- Integrar de forma secuencial; un único integrador modifica cada archivo.
- Ejecutar validaciones estáticas, pruebas unitarias y build cloud por bloque.
- Preservar applicationId, certificado, keystore, versionCode y compatibilidad ABI.
- Compilar Android mediante GitHub Actions; no depender de builds Android en Termux.
- Adjuntar commit, workflow, artefactos y logs.
- No publicar Release ni instalar en dispositivos sin autorización.